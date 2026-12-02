// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Testar NetworkChatService mot en riktig ChatServer på localhost, inklusive felfall.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.network.client;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatObserver;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.network.server.ChatServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.ServerSocket;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetworkChatServiceTest {

    // Stands in for Platform::runLater: one thread that runs callbacks in order.
    private final ExecutorService fakeUiThread = Executors.newSingleThreadExecutor();
    private ChatServer server;
    private String address;
    private final List<NetworkChatService> services = new ArrayList<>();

    @BeforeEach
    void startServer() throws InterruptedException {
        server = new ChatServer(0);
        server.start();
        assertTrue(server.awaitStart(5, TimeUnit.SECONDS));
        address = "ws://localhost:" + server.getPort();
    }

    @AfterEach
    void stopEverything() throws InterruptedException {
        services.forEach(NetworkChatService::leave);
        if (server != null) {
            server.stop(1000);
        }
        fakeUiThread.shutdownNow();
    }

    @Test
    void twoUsersChatThroughTheServer() throws Exception {
        RecordingObserver anna = new RecordingObserver();
        RecordingObserver bertil = new RecordingObserver();
        NetworkChatService annaService = service(address);
        NetworkChatService bertilService = service(address);

        annaService.join("Anna", anna);
        assertEquals(List.of("Anna"), anna.nextUsers());
        bertilService.join("Bertil", bertil);
        assertEquals(List.of("Anna", "Bertil"), bertil.nextUsers());
        assertEquals(List.of("Anna", "Bertil"), anna.nextUsers());

        annaService.send("00", "Hej Bertil!");
        Message toAnna = anna.nextMessage();
        Message toBertil = bertil.nextMessage();
        assertEquals("Hej Bertil!", toAnna.getText());
        assertEquals("Anna", toAnna.getSender());
        assertEquals("Hej Bertil!", toBertil.getText());
        assertEquals("Anna", toBertil.getSender());

        bertilService.leave();
        assertEquals(List.of("Anna"), anna.nextUsers());
        assertNull(bertil.events.poll(300, TimeUnit.MILLISECONDS), "no callbacks after leave");
    }

    @Test
    void messagesKeepTheirChannel() throws Exception {
        RecordingObserver anna = new RecordingObserver();
        RecordingObserver bertil = new RecordingObserver();
        NetworkChatService annaService = service(address);
        annaService.join("Anna", anna);
        anna.nextUsers();
        service(address).join("Bertil", bertil);
        bertil.nextUsers();

        annaService.send("21", "in channel 21");
        assertEquals("in channel 21", bertil.nextMessage().getText());
        assertEquals("21", bertil.lastChannelId);
        annaService.send("03", "in channel 03");
        assertEquals("in channel 03", bertil.nextMessage().getText());
        assertEquals("03", bertil.lastChannelId);
    }

    @Test
    void profileChangesReachTheOthers() throws Exception {
        RecordingObserver anna = new RecordingObserver();
        RecordingObserver bertil = new RecordingObserver();
        NetworkChatService annaService = service(address);
        annaService.join("Anna", anna);
        anna.nextUsers();
        service(address).join("Bertil", bertil);
        bertil.nextUsers();
        anna.nextUsers();

        annaService.updateProfile("Anna B", List.of("TA"));
        assertEquals(List.of("Anna B", "Bertil"), bertil.nextUsers());
        annaService.send("00", "hej");
        Message message = bertil.nextMessage();
        assertEquals("Anna B", message.getSender());
        assertEquals(List.of("TA"), message.getSenderTitles());
    }

    @Test
    void refusedRenameGivesOnErrorAndKeepsTheConnection() throws Exception {
        RecordingObserver anna = new RecordingObserver();
        RecordingObserver bertil = new RecordingObserver();
        service(address).join("Anna", anna);
        anna.nextUsers();
        NetworkChatService bertilService = service(address);
        bertilService.join("Bertil", bertil);
        bertil.nextUsers();

        bertilService.updateProfile("Anna", List.of());
        assertTrue(bertil.nextError().contains("taken"));
        bertilService.send("00", "still here");
        assertEquals("Bertil", bertil.nextMessage().getSender());
    }

    @Test
    void updateProfileBeforeJoinThrowsIllegalState() {
        NetworkChatService service = service(address);
        assertThrows(IllegalStateException.class, () -> service.updateProfile("Anna", List.of()));
    }

    @Test
    void callbacksRunOnTheGivenExecutor() throws Exception {
        RecordingObserver anna = new RecordingObserver();
        service(address).join("Anna", anna);
        anna.nextUsers();
        assertTrue(anna.threadName.startsWith("pool-"), "ran on " + anna.threadName);
    }

    @Test
    void messagesSentRightAfterJoinAreNotLost() throws Exception {
        RecordingObserver anna = new RecordingObserver();
        NetworkChatService service = service(address);
        service.join("Anna", anna);
        service.send("00", "first");
        service.send("00", "second");
        assertEquals(List.of("Anna"), anna.nextUsers());
        assertEquals("first", anna.nextMessage().getText());
        assertEquals("second", anna.nextMessage().getText());
    }

    @Test
    void longMessagesArriveWhole() throws Exception {
        RecordingObserver anna = new RecordingObserver();
        NetworkChatService service = service(address);
        service.join("Anna", anna);
        anna.nextUsers();
        String longText = "x".repeat(9_000) + "åäö";
        service.send("00", longText);
        assertEquals(longText, anna.nextMessage().getText());
    }

    @Test
    void takenNameGivesOnDisconnected() throws Exception {
        RecordingObserver first = new RecordingObserver();
        service(address).join("Anna", first);
        first.nextUsers();

        RecordingObserver second = new RecordingObserver();
        NetworkChatService secondService = service(address);
        secondService.join("Anna", second);
        assertTrue(second.nextDisconnect().contains("taken"));
        // The service can be used again with another name.
        secondService.join("Anna2", second);
        assertEquals(List.of("Anna", "Anna2"), second.nextUsers());
    }

    @Test
    void unreachableServerGivesOnDisconnectedAndNoException() throws Exception {
        int unusedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            unusedPort = socket.getLocalPort();
        }
        RecordingObserver observer = new RecordingObserver();
        NetworkChatService service = service("ws://localhost:" + unusedPort);
        assertDoesNotThrow(() -> {
            service.join("Anna", observer);
            service.send("00", "nobody hears this");
        });
        assertNotNull(observer.nextDisconnect());
        assertDoesNotThrow(() -> service.send("00", "still no exception"));
    }

    @Test
    void invalidAddressGivesOnDisconnected() throws Exception {
        RecordingObserver observer = new RecordingObserver();
        service("ftp://localhost").join("Anna", observer);
        assertTrue(observer.nextDisconnect().contains("Invalid server address"));
    }

    @Test
    void serverShuttingDownGivesOnDisconnected() throws Exception {
        RecordingObserver anna = new RecordingObserver();
        service(address).join("Anna", anna);
        anna.nextUsers();
        server.stop(1000);
        server = null;
        assertNotNull(anna.nextDisconnect());
        assertNull(anna.events.poll(300, TimeUnit.MILLISECONDS), "onDisconnected only once");
    }

    @Test
    void sendBeforeJoinThrowsIllegalState() {
        NetworkChatService service = service(address);
        assertThrows(IllegalStateException.class, () -> service.send("00", "hej"));
    }

    @Test
    void joiningTwiceThrowsIllegalState() throws Exception {
        RecordingObserver anna = new RecordingObserver();
        NetworkChatService service = service(address);
        service.join("Anna", anna);
        assertThrows(IllegalStateException.class, () -> service.join("Anna", anna));
    }

    @Test
    void addressesAreCompleted() {
        assertEquals(URI.create("ws://192.168.1.5:8887"), NetworkChatService.toUri("192.168.1.5"));
        assertEquals(URI.create("ws://192.168.1.5:9000"), NetworkChatService.toUri(" 192.168.1.5:9000 "));
        assertEquals(URI.create("ws://localhost:8887"), NetworkChatService.toUri("ws://localhost"));
        assertEquals(URI.create("wss://pi.tail1234.ts.net"), NetworkChatService.toUri("wss://pi.tail1234.ts.net"));
        // The link that "tailscale funnel" prints, pasted as it is.
        assertEquals(URI.create("wss://pi.tail1234.ts.net/"), NetworkChatService.toUri("https://pi.tail1234.ts.net/"));
        // A bare Tailscale name means Funnel, which only answers on https/443.
        assertEquals(URI.create("wss://pi.tail1234.ts.net"), NetworkChatService.toUri("pi.tail1234.ts.net"));
        assertEquals(URI.create("ws://localhost:8887"), NetworkChatService.toUri("http://localhost"));
        assertThrows(IllegalArgumentException.class, () -> NetworkChatService.toUri("ftp://localhost"));
        assertThrows(IllegalArgumentException.class, () -> NetworkChatService.toUri("ws://"));
    }

    // ---- helpers ----

    private NetworkChatService service(String address) {
        Executor executor = fakeUiThread;
        NetworkChatService service = new NetworkChatService(address, executor);
        services.add(service);
        return service;
    }

    private static final class RecordingObserver implements ChatObserver {
        final BlockingQueue<Object> events = new LinkedBlockingQueue<>();
        volatile String threadName = "";
        volatile String lastChannelId;

        record Users(List<String> users) {}
        record Disconnected(String reason) {}
        record Error(String message) {}

        @Override
        public void onError(String message) {
            events.add(new Error(message));
        }

        String nextError() throws InterruptedException {
            return assertInstanceOf(Error.class, next()).message();
        }

        @Override
        public void onMessage(String channelId, Message message) {
            threadName = Thread.currentThread().getName();
            lastChannelId = channelId;
            events.add(message);
        }

        @Override
        public void onUsersChanged(List<String> allUsers) {
            threadName = Thread.currentThread().getName();
            events.add(new Users(allUsers));
        }

        @Override
        public void onDisconnected(String reasonForDisconnect) {
            threadName = Thread.currentThread().getName();
            events.add(new Disconnected(reasonForDisconnect));
        }

        private Object next() throws InterruptedException {
            Object event = events.poll(5, TimeUnit.SECONDS);
            assertNotNull(event, "timed out waiting for a callback");
            return event;
        }

        List<String> nextUsers() throws InterruptedException {
            return assertInstanceOf(Users.class, next()).users();
        }

        Message nextMessage() throws InterruptedException {
            return assertInstanceOf(Message.class, next());
        }

        String nextDisconnect() throws InterruptedException {
            return assertInstanceOf(Disconnected.class, next()).reason();
        }
    }
}
