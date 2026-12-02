// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: ChatService som pratar med ChatServer över WebSocket (java.net.http), utan att gruppens kod märker det.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.network.client;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatObserver;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatService;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.network.protocol.Packet;
import cse.chalmers.grou05.studentcommunicationapp.network.protocol.PacketCodec;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * A {@link ChatService} that talks to a {@code ChatServer} over WebSocket.
 *
 * <p>Usage (in Main): {@code new NetworkChatService("ws://192.168.1.5:8887", Platform::runLater)}.
 * The address can also be {@code wss://pi.example.ts.net}, or just {@code 192.168.1.5}
 * (then {@code ws://} and port {@value #DEFAULT_PORT} are added).
 *
 * <p>Threads: network events arrive on the HTTP client's own threads. Every call to the
 * {@link ChatObserver} goes through the {@link Executor} given to the constructor, so with
 * {@code Platform::runLater} all callbacks run on the JavaFX thread, without this class
 * knowing about JavaFX.
 *
 * <p>Errors: network problems (can't connect, the server disappears, the name is taken) never throw
 * exceptions to the caller. They are reported once through {@link ChatObserver#onDisconnected}.
 * After that the service is idle and {@link #join} can be called again.
 * Calling {@link #send} without having called {@link #join} is a programming error and throws
 * {@link IllegalStateException}, as the ChatService contract says.
 */
public class NetworkChatService implements ChatService {

    public static final int DEFAULT_PORT = 8887;
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final long CLOSE_TIMEOUT_SECONDS = 2;

    private final String address;
    private final Executor callbackExecutor;
    private final HttpClient httpClient;

    // The current connection, or null if join hasn't been called (or leave has).
    // Guarded by "this". A new Session is created for each join, so late events from an
    // old connection can never reach a new observer.
    private Session current;

    /**
     * @param address          the server address, for example {@code ws://192.168.1.5:8887}
     * @param callbackExecutor runs all ChatObserver calls; use {@code Platform::runLater} in the app
     */
    public NetworkChatService(String address, Executor callbackExecutor) {
        this.address = Objects.requireNonNull(address, "address");
        this.callbackExecutor = Objects.requireNonNull(callbackExecutor, "callbackExecutor");
        this.httpClient = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build();
    }

    /**
     * Connects to the server and joins with {@code userName}. Returns right away; the result comes
     * through the observer: {@code onUsersChanged} when the join worked, {@code onDisconnected}
     * if it didn't (server can't be reached, name taken, ...).
     *
     * @throws IllegalStateException if already joined (call {@link #leave()} first)
     */
    @Override
    public synchronized void join(String userName, ChatObserver observer) {
        Objects.requireNonNull(userName, "userName");
        Objects.requireNonNull(observer, "observer");
        if (current != null && !current.ended.get()) {
            throw new IllegalStateException("Already joined, call leave() first");
        }
        current = new Session(userName.strip(), observer);
        current.connect();
    }

    /**
     * Sends a message. It is shown to everyone, including the sender, when the server
     * echoes it back through {@code onMessage}. Messages sent right after {@link #join}
     * are queued until the connection is open.
     * If the connection has been lost (and {@code onDisconnected} called), the text is dropped.
     *
     * @throws IllegalStateException if {@link #join} hasn't been called
     */
    @Override
    public synchronized void send(String channelId, String text) {
        Objects.requireNonNull(channelId, "channelId");
        Objects.requireNonNull(text, "text");
        if (current == null) {
            throw new IllegalStateException("Not in the chat, call join() first");
        }
        current.enqueue(Packet.chat(channelId, text));
    }

    /**
     * Sends a new name and titles to the server. A new name comes back as a USERS list
     * ({@code onUsersChanged}); a refused name comes back as {@code onError}, and then the
     * server keeps the old name and titles. Like {@link #send}, it's queued until connected,
     * and dropped if the connection has been lost.
     *
     * @throws IllegalStateException if {@link #join} hasn't been called
     */
    @Override
    public synchronized void updateProfile(String userName, List<String> titles) {
        Objects.requireNonNull(userName, "userName");
        Objects.requireNonNull(titles, "titles");
        if (current == null) {
            throw new IllegalStateException("Not in the chat, call join() first");
        }
        current.enqueue(Packet.profile(userName, titles));
    }

    /** Leaves the chat. After this the observer gets no more calls, not even onDisconnected. */
    @Override
    public synchronized void leave() {
        Session session = current;
        current = null;
        if (session != null) {
            session.leave();
        }
    }

    /**
     * Turns what the user typed into a WebSocket address.
     * <ul>
     *   <li>"192.168.1.5" → "ws://192.168.1.5:8887", "ws://host" → "ws://host:8887"</li>
     *   <li>"https://pi.xxx.ts.net/" (the link {@code tailscale funnel} prints) → "wss://pi.xxx.ts.net/"</li>
     *   <li>"pi.xxx.ts.net" without a scheme → "wss://pi.xxx.ts.net", because Funnel only answers
     *       on https (port 443)</li>
     *   <li>"http://host" → "ws://host:8887"</li>
     * </ul>
     * http/https are accepted because a WebSocket connection starts as an ordinary HTTP request
     * to the same server; only the scheme name differs.
     *
     * @throws IllegalArgumentException if it isn't a usable address
     */
    static URI toUri(String address) {
        String text = address.strip();
        if (!text.contains("://")) {
            text = (isTailscaleName(text) ? "wss://" : "ws://") + text;
        }
        try {
            URI uri = new URI(text);
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
            scheme = switch (scheme) {
                case "https" -> "wss";
                case "http" -> "ws";
                default -> scheme;
            };
            if (!scheme.equals("ws") && !scheme.equals("wss")) {
                throw new IllegalArgumentException("The address must start with ws://, wss://, http:// or https://");
            }
            if (uri.getHost() == null) {
                throw new IllegalArgumentException("The address has no host name");
            }
            int port = uri.getPort();
            if (scheme.equals("ws") && port == -1) {
                port = DEFAULT_PORT;
            }
            return new URI(scheme, null, uri.getHost(), port, uri.getPath(), null, null);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid address: " + address, e);
        }
    }

    private static boolean isTailscaleName(String text) {
        String host = text.split("[:/]", 2)[0].toLowerCase();
        return host.endsWith(".ts.net");
    }

    /** One connection, from join until leave or disconnect. */
    private final class Session implements WebSocket.Listener {
        private final String userName;
        private final ChatObserver observer;

        // Set once when the connection ends, so onDisconnected is called at most once.
        private final AtomicBoolean ended = new AtomicBoolean();
        // Set by leave(). Checked again just before each callback runs, so nothing
        // reaches the observer after leave(), even if it was already queued.
        private volatile boolean left;
        // Becomes true when the first USERS list containing our name arrives.
        private volatile boolean joinConfirmed;
        private volatile WebSocket socket;

        // java.net.http.WebSocket allows only one send at a time, so every send is chained after
        // the previous one. It starts as "connecting", so sends wait for the connection to open.
        // Guarded by NetworkChatService.this.
        private CompletableFuture<WebSocket> sendChain;

        // Only used from the listener methods, which java.net.http calls one at a time.
        private final StringBuilder incoming = new StringBuilder();

        Session(String userName, ChatObserver observer) {
            this.userName = userName;
            this.observer = observer;
        }

        void connect() {
            try {
                URI uri = toUri(address);
                sendChain = httpClient.newWebSocketBuilder()
                        .connectTimeout(CONNECT_TIMEOUT)
                        .buildAsync(uri, this);
                sendChain.whenComplete((ws, error) -> {
                    if (error != null) {
                        fail("Could not connect to " + uri + " (" + describe(error) + ")");
                    }
                });
            } catch (IllegalArgumentException e) {
                sendChain = CompletableFuture.failedFuture(e);
                fail("Invalid server address \"" + address + "\": " + e.getMessage());
                return;
            }
            enqueue(Packet.join(userName));
        }

        /** Must be called while holding NetworkChatService.this. */
        void enqueue(Packet packet) {
            if (ended.get()) {
                return;
            }
            String json = PacketCodec.toJson(packet);
            sendChain = sendChain.thenCompose(ws -> ws.sendText(json, true));
            sendChain.whenComplete((ws, error) -> {
                if (error != null) {
                    fail("Could not send to the server (" + describe(error) + ")");
                }
            });
        }

        void leave() {
            left = true;
            ended.set(true);
            // Closes nicely after anything still being sent. If that doesn't work in time, cut it.
            sendChain.thenCompose(ws -> ws.sendClose(WebSocket.NORMAL_CLOSURE, "leave"))
                    .orTimeout(CLOSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .whenComplete((ws, error) -> {
                        WebSocket s = socket;
                        if (error != null && s != null) {
                            s.abort();
                        }
                    });
        }

        /** Ends the connection because of an error and tells the observer, once. */
        private void fail(String reason) {
            if (!ended.compareAndSet(false, true)) {
                return;
            }
            WebSocket s = socket;
            if (s != null) {
                s.abort();
            }
            log(reason);
            dispatch(() -> observer.onDisconnected(reason));
        }

        private void dispatch(Runnable callback) {
            try {
                callbackExecutor.execute(() -> {
                    if (!left) {
                        callback.run();
                    }
                });
            } catch (RuntimeException e) {
                // For example if the JavaFX platform has already shut down.
                log("Could not deliver event: " + e);
            }
        }

        // ---- WebSocket.Listener: called by java.net.http on its own threads ----

        @Override
        public void onOpen(WebSocket webSocket) {
            socket = webSocket;
            webSocket.request(1);
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            // A long message can arrive in several parts; collect them until last == true.
            incoming.append(data);
            if (last) {
                String json = incoming.toString();
                incoming.setLength(0);
                handle(json);
            }
            webSocket.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onBinary(WebSocket webSocket, ByteBuffer data, boolean last) {
            webSocket.request(1); // not part of the protocol, ignore
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            fail(reason == null || reason.isBlank()
                    ? "The server closed the connection"
                    : "The server closed the connection: " + reason);
            return null;
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            fail("The connection was lost (" + describe(error) + ")");
        }

        private void handle(String json) {
            if (ended.get()) {
                return;
            }
            Packet packet;
            try {
                packet = PacketCodec.fromJson(json);
            } catch (IllegalArgumentException e) {
                log("Ignoring invalid packet from server: " + json);
                return;
            }
            switch (packet.type()) {
                case MSG -> {
                    if (packet.name() != null) {
                        Message message = toMessage(packet);
                        String channelId = packet.channel();
                        dispatch(() -> observer.onMessage(channelId, message));
                    }
                }
                case USERS -> {
                    List<String> users = packet.users();
                    if (users.contains(userName)) {
                        joinConfirmed = true;
                    }
                    dispatch(() -> observer.onUsersChanged(users));
                }
                case ERROR -> {
                    if (!joinConfirmed) {
                        // For example "name already taken". The contract says this ends with onDisconnected.
                        fail(packet.text());
                    } else {
                        // For example a name change that was refused. The connection stays open.
                        String text = packet.text();
                        dispatch(() -> observer.onError(text));
                    }
                }
                case JOIN, PROFILE -> { /* never sent by the server */ }
            }
        }
    }

    /** Wire format → model. The time and id are set locally when the message arrives. */
    private static Message toMessage(Packet packet) {
        return new Message(packet.text(), packet.name(), packet.titles());
    }

    private static String describe(Throwable error) {
        Throwable cause = error;
        while ((cause instanceof CompletionException || cause instanceof ExecutionException)
                && cause.getCause() != null) {
            cause = cause.getCause();
        }
        String message = cause.getMessage();
        return message == null || message.isBlank() ? cause.getClass().getSimpleName() : message;
    }

    private static void log(String text) {
        System.err.println("[network] " + text);
    }
}
