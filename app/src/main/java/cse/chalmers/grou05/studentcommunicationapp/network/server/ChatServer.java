// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: WebSocket-servern för chatten: håller koll på användare och skickar ut meddelanden till alla.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.network.server;

import cse.chalmers.grou05.studentcommunicationapp.network.protocol.Packet;
import cse.chalmers.grou05.studentcommunicationapp.network.protocol.PacketCodec;
import org.java_websocket.WebSocket;
import org.java_websocket.exceptions.WebsocketNotConnectedException;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * A chat server with a single room.
 *
 * <p>Protocol (see {@link cse.chalmers.grou05.studentcommunicationapp.network.protocol.PacketType}):
 * <ul>
 *   <li>JOIN: registers the name. If it's taken (or empty) the client gets an ERROR. Otherwise all
 *       joined clients get a new USERS list.</li>
 *   <li>MSG: sent to all joined clients, including the sender. The sender's name is taken from the
 *       server's own records, not from the packet, so nobody can write in someone else's name.</li>
 *   <li>PROFILE: changes the user's name and/or titles (name checked like in JOIN). A new name
 *       gives everyone a new USERS list; the titles are put on the user's future messages.</li>
 *   <li>When a connection closes, the user is removed and everyone gets a new USERS list.</li>
 * </ul>
 *
 * <p>Threads: Java-WebSocket calls onMessage/onClose from several worker threads at the same time.
 * Everything that changes who is joined, or sends something to everyone, runs while holding
 * {@code lock}. That way two joins can't take the same name, and all clients get the messages in
 * the same order.
 */
public class ChatServer extends WebSocketServer {

    public static final int DEFAULT_PORT = 8887;
    static final int MAX_NAME_LENGTH = 32;
    static final int MAX_TEXT_LENGTH = 10_000;
    static final int MAX_CHANNEL_LENGTH = 64;
    static final int MAX_TITLES = 10;
    static final int MAX_TITLE_LENGTH = 32;

    /** What the server knows about one joined user. Replaced (not changed) on a profile update. */
    private record ClientInfo(String name, List<String> titles) {
    }

    // Name → connection for everyone who has joined. Each connection's ClientInfo is also stored
    // in conn.setAttachment(...), so we can find the name and titles quickly.
    private final Map<String, WebSocket> clientsByName = new ConcurrentHashMap<>();
    private final Object lock = new Object();

    private final CountDownLatch startedOrFailed = new CountDownLatch(1);
    private volatile Exception startupError;
    private volatile Consumer<List<String>> userListListener = users -> { };

    public ChatServer(int port) {
        super(new InetSocketAddress(port));
        // Lets the server restart right away on the same port (otherwise the OS may block it for a while).
        setReuseAddr(true);
    }

    /**
     * Waits until the server is listening.
     *
     * @return true if it started, false if it failed (for example port already in use) or timed out
     */
    public boolean awaitStart(long timeout, TimeUnit unit) throws InterruptedException {
        return startedOrFailed.await(timeout, unit) && startupError == null;
    }

    /** Why the server couldn't start, or null. */
    public Exception getStartupError() {
        return startupError;
    }

    /**
     * Called with the new user list every time someone joins or leaves. Runs on a server
     * thread, so a GUI must move it to its own thread (e.g. with Platform.runLater).
     */
    public void setUserListListener(Consumer<List<String>> listener) {
        this.userListListener = Objects.requireNonNull(listener);
    }

    /** The names of everyone who is joined, sorted. */
    public List<String> getUserNames() {
        List<String> names = new ArrayList<>(clientsByName.keySet());
        Collections.sort(names);
        return names;
    }

    @Override
    public void onStart() {
        log("Chat server listening on port " + getPort());
        startedOrFailed.countDown();
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        log("Connected: " + conn.getRemoteSocketAddress());
    }

    @Override
    public void onMessage(WebSocket conn, String json) {
        Packet packet;
        try {
            packet = PacketCodec.fromJson(json);
        } catch (IllegalArgumentException e) {
            sendTo(conn, Packet.error("Invalid packet"));
            return;
        }
        switch (packet.type()) {
            case JOIN -> handleJoin(conn, packet.name());
            case MSG -> handleMessage(conn, packet.channel(), packet.text());
            case PROFILE -> handleProfile(conn, packet.name(), packet.titles());
            default -> sendTo(conn, Packet.error("Clients can't send " + packet.type()));
        }
    }

    private void handleJoin(WebSocket conn, String requestedName) {
        String name = requestedName.strip();
        synchronized (lock) {
            if (conn.getAttachment() != null) {
                sendTo(conn, Packet.error("You have already joined"));
                return;
            }
            String error = checkName(name);
            if (error != null) {
                sendTo(conn, Packet.error(error));
                return;
            }
            // putIfAbsent is check and insert in one step, so the same name can't be taken twice.
            if (clientsByName.putIfAbsent(name, conn) != null) {
                sendTo(conn, Packet.error("The name \"" + name + "\" is already taken"));
                return;
            }
            conn.setAttachment(new ClientInfo(name, List.of()));
            log("Joined: " + name);
            broadcastUsers();
        }
    }

    private void handleMessage(WebSocket conn, String channel, String text) {
        if (text.length() > MAX_TEXT_LENGTH) {
            sendTo(conn, Packet.error("The message is too long"));
            return;
        }
        if (channel.isBlank() || channel.length() > MAX_CHANNEL_LENGTH) {
            sendTo(conn, Packet.error("Invalid channel"));
            return;
        }
        synchronized (lock) {
            ClientInfo client = conn.getAttachment();
            if (client == null) {
                sendTo(conn, Packet.error("Send JOIN before sending messages"));
                return;
            }
            // Name and titles come from the server's records, not from the client.
            // The channel is only passed on; each client puts the message in that channel.
            broadcast(PacketCodec.toJson(Packet.message(client.name(), channel, text, client.titles())),
                    clientsByName.values());
        }
    }

    /**
     * A new name and/or titles from the profile settings. All or nothing: if the name is not
     * allowed, nothing is changed and the client gets an ERROR.
     */
    private void handleProfile(WebSocket conn, String requestedName, List<String> requestedTitles) {
        String newName = requestedName.strip();
        List<String> titles = cleanTitles(requestedTitles);
        if (titles == null) {
            sendTo(conn, Packet.error("At most " + MAX_TITLES + " titles of at most "
                    + MAX_TITLE_LENGTH + " characters each"));
            return;
        }
        synchronized (lock) {
            ClientInfo client = conn.getAttachment();
            if (client == null) {
                sendTo(conn, Packet.error("Send JOIN before changing your profile"));
                return;
            }
            boolean renamed = !newName.equals(client.name());
            if (renamed) {
                String error = checkName(newName);
                if (error != null) {
                    sendTo(conn, Packet.error("Could not change name: " + error));
                    return;
                }
                if (clientsByName.putIfAbsent(newName, conn) != null) {
                    sendTo(conn, Packet.error("Could not change name: \"" + newName + "\" is already taken"));
                    return;
                }
                clientsByName.remove(client.name(), conn);
                log("Renamed: " + client.name() + " -> " + newName);
            }
            conn.setAttachment(new ClientInfo(newName, titles));
            if (renamed) {
                broadcastUsers();
            }
        }
    }

    /** @return why the name isn't allowed, or null if it's fine (doesn't check if it's taken) */
    private static String checkName(String name) {
        if (name.isEmpty()) {
            return "The name can't be empty";
        }
        if (name.length() > MAX_NAME_LENGTH) {
            return "The name can be at most " + MAX_NAME_LENGTH + " characters";
        }
        return null;
    }

    /** Strips titles and drops empty ones and duplicates. Returns null if there are too many or too long. */
    private static List<String> cleanTitles(List<String> titles) {
        List<String> result = new ArrayList<>();
        for (String title : titles) {
            String t = title == null ? "" : title.strip();
            if (t.length() > MAX_TITLE_LENGTH) {
                return null;
            }
            if (!t.isEmpty() && !result.contains(t)) {
                result.add(t);
            }
        }
        return result.size() > MAX_TITLES ? null : List.copyOf(result);
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        synchronized (lock) {
            ClientInfo client = conn.getAttachment();
            // remove(name, conn) only removes it if the name still belongs to this connection.
            if (client != null && clientsByName.remove(client.name(), conn)) {
                log("Left: " + client.name());
                broadcastUsers();
            }
        }
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        if (conn == null) {
            // Error in the server itself, for example the port is already in use. The server stops.
            startupError = ex;
            startedOrFailed.countDown();
            log("Server error: " + ex);
        } else {
            // Error for one connection. Java-WebSocket closes it, and then onClose runs.
            log("Error for " + conn.getAttachment() + ": " + ex);
        }
    }

    /** Must be called while holding lock. */
    private void broadcastUsers() {
        List<String> users = getUserNames();
        broadcast(PacketCodec.toJson(Packet.users(users)), clientsByName.values());
        try {
            userListListener.accept(users);
        } catch (RuntimeException e) {
            log("User list listener failed: " + e);
        }
    }

    private static void sendTo(WebSocket conn, Packet packet) {
        try {
            conn.send(PacketCodec.toJson(packet));
        } catch (WebsocketNotConnectedException e) {
            // The client has already disconnected; onClose takes care of it.
        }
    }

    private static void log(String text) {
        System.out.println("[chat-server] " + text);
    }
}
