// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Testar att flera klienter kan prata via ChatServer på localhost (med råa WebSocket-klienter).
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.network.server;

import cse.chalmers.grou05.studentcommunicationapp.network.protocol.Packet;
import cse.chalmers.grou05.studentcommunicationapp.network.protocol.PacketCodec;
import cse.chalmers.grou05.studentcommunicationapp.network.protocol.PacketType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatServerTest {

    private ChatServer server;
    private final List<RawClient> clients = new ArrayList<>();

    @BeforeEach
    void startServer() throws InterruptedException {
        server = new ChatServer(0); // 0 = any free port
        server.start();
        assertTrue(server.awaitStart(5, TimeUnit.SECONDS), "server did not start");
    }

    @AfterEach
    void stopServer() throws InterruptedException {
        for (RawClient client : clients) {
            client.socket.abort();
        }
        server.stop(1000);
    }

    @Test
    void twoClientsCanTalkThroughTheServer() throws Exception {
        RawClient anna = connect();
        anna.send(Packet.join("Anna"));
        assertEquals(Packet.users(List.of("Anna")), anna.next());

        RawClient bertil = connect();
        bertil.send(Packet.join("Bertil"));
        assertEquals(Packet.users(List.of("Anna", "Bertil")), bertil.next());
        assertEquals(Packet.users(List.of("Anna", "Bertil")), anna.next());

        anna.send(Packet.chat("00", "Hej Bertil!"));
        // Both get it, including the sender, and the server fills in the sender's name.
        assertEquals(Packet.message("Anna", "00", "Hej Bertil!", List.of()), anna.next());
        assertEquals(Packet.message("Anna", "00", "Hej Bertil!", List.of()), bertil.next());
    }

    @Test
    void senderCannotFakeTheirName() throws Exception {
        RawClient anna = connect();
        anna.send(Packet.join("Anna"));
        anna.next();
        anna.send(new Packet(PacketType.MSG, "Någon annan", "00", "hej", null, null));
        assertEquals(Packet.message("Anna", "00", "hej", List.of()), anna.next());
    }

    @Test
    void takenNameIsRejected() throws Exception {
        RawClient first = connect();
        first.send(Packet.join("Anna"));
        first.next();

        RawClient second = connect();
        second.send(Packet.join(" Anna ")); // spaces are stripped, so this is the same name
        Packet reply = second.next();
        assertEquals(PacketType.ERROR, reply.type());
        assertEquals(List.of("Anna"), server.getUserNames());
    }

    @Test
    void channelIsPassedOnAndBlankChannelIsRejected() throws Exception {
        RawClient anna = connect();
        anna.send(Packet.join("Anna"));
        anna.next();
        anna.send(Packet.chat("13", "hej"));
        assertEquals(Packet.message("Anna", "13", "hej", List.of()), anna.next());
        anna.send(Packet.chat(" ", "hej"));
        assertEquals(PacketType.ERROR, anna.next().type());
    }

    @Test
    void messageBeforeJoinIsRejected() throws Exception {
        RawClient client = connect();
        client.send(Packet.chat("00", "hej"));
        assertEquals(PacketType.ERROR, client.next().type());
    }

    @Test
    void garbageIsRejectedWithoutClosingTheConnection() throws Exception {
        RawClient client = connect();
        client.sendRaw("inte json");
        assertEquals(PacketType.ERROR, client.next().type());
        client.send(Packet.join("Anna"));
        assertEquals(Packet.users(List.of("Anna")), client.next());
    }

    @Test
    void leavingSendsNewUserListToTheOthers() throws Exception {
        RawClient anna = connect();
        anna.send(Packet.join("Anna"));
        anna.next();
        RawClient bertil = connect();
        bertil.send(Packet.join("Bertil"));
        bertil.next();
        anna.next();

        bertil.socket.sendClose(WebSocket.NORMAL_CLOSURE, "bye").get(2, TimeUnit.SECONDS);
        assertEquals(Packet.users(List.of("Anna")), anna.next());
        // The name is free again.
        RawClient bertil2 = connect();
        bertil2.send(Packet.join("Bertil"));
        assertEquals(Packet.users(List.of("Anna", "Bertil")), bertil2.next());
    }

    @Test
    void profileUpdateChangesNameAndTitlesOnLaterMessages() throws Exception {
        RawClient anna = connect();
        anna.send(Packet.join("Anna"));
        anna.next();
        RawClient bertil = connect();
        bertil.send(Packet.join("Bertil"));
        bertil.next();
        anna.next();

        anna.send(Packet.profile(" Anna B ", List.of("TA", " ", "TA", "Admin")));
        assertEquals(Packet.users(List.of("Anna B", "Bertil")), anna.next());
        assertEquals(Packet.users(List.of("Anna B", "Bertil")), bertil.next());

        anna.send(Packet.chat("00", "hej"));
        // Blank and duplicate titles are dropped by the server.
        assertEquals(Packet.message("Anna B", "00", "hej", List.of("TA", "Admin")), bertil.next());

        // The old name is free again.
        RawClient anna2 = connect();
        anna2.send(Packet.join("Anna"));
        assertEquals(Packet.users(List.of("Anna", "Anna B", "Bertil")), anna2.next());
    }

    @Test
    void titleOnlyChangeSendsNoNewUserList() throws Exception {
        RawClient anna = connect();
        anna.send(Packet.join("Anna"));
        anna.next();
        anna.send(Packet.profile("Anna", List.of("TA")));
        anna.send(Packet.chat("00", "hej"));
        assertEquals(Packet.message("Anna", "00", "hej", List.of("TA")), anna.next());
    }

    @Test
    void renameToTakenNameChangesNothing() throws Exception {
        RawClient anna = connect();
        anna.send(Packet.join("Anna"));
        anna.next();
        RawClient bertil = connect();
        bertil.send(Packet.join("Bertil"));
        bertil.next();
        anna.next();

        bertil.send(Packet.profile("Anna", List.of("TA")));
        assertEquals(PacketType.ERROR, bertil.next().type());
        bertil.send(Packet.chat("00", "hej"));
        // Neither the name nor the titles were changed.
        assertEquals(Packet.message("Bertil", "00", "hej", List.of()), bertil.next());
        assertEquals(List.of("Anna", "Bertil"), server.getUserNames());
    }

    @Test
    void profileBeforeJoinIsRejected() throws Exception {
        RawClient client = connect();
        client.send(Packet.profile("Anna", List.of()));
        assertEquals(PacketType.ERROR, client.next().type());
    }

    @Test
    void userListListenerHearsJoinsAndLeaves() throws Exception {
        BlockingQueue<List<String>> lists = new LinkedBlockingQueue<>();
        server.setUserListListener(lists::add);
        RawClient anna = connect();
        anna.send(Packet.join("Anna"));
        assertEquals(List.of("Anna"), lists.poll(5, TimeUnit.SECONDS));
        anna.socket.sendClose(WebSocket.NORMAL_CLOSURE, "bye").get(2, TimeUnit.SECONDS);
        assertEquals(List.of(), lists.poll(5, TimeUnit.SECONDS));
    }

    @Test
    void manyClientsSeeMessagesInTheSameOrder() throws Exception {
        int clientCount = 5;
        int messagesEach = 20;
        List<RawClient> all = new ArrayList<>();
        for (int i = 0; i < clientCount; i++) {
            RawClient client = connect();
            client.send(Packet.join("user" + i));
            all.add(client);
        }
        // Wait until everyone has seen the full user list, then drop the USERS packets.
        for (RawClient client : all) {
            Packet p;
            do {
                p = client.next();
            } while (p.users().size() < clientCount);
        }
        // Everyone sends at the same time.
        for (int m = 0; m < messagesEach; m++) {
            for (RawClient client : all) {
                client.send(Packet.chat("00", "msg" + m));
            }
        }
        List<Packet> firstClientOrder = null;
        for (RawClient client : all) {
            List<Packet> received = new ArrayList<>();
            for (int i = 0; i < clientCount * messagesEach; i++) {
                received.add(client.next());
            }
            if (firstClientOrder == null) {
                firstClientOrder = received;
            } else {
                assertEquals(firstClientOrder, received);
            }
        }
    }

    // ---- helpers ----

    private RawClient connect() throws Exception {
        RawClient client = new RawClient();
        client.socket = HttpClient.newHttpClient().newWebSocketBuilder()
                .buildAsync(URI.create("ws://localhost:" + server.getPort()), client)
                .get(5, TimeUnit.SECONDS);
        clients.add(client);
        return client;
    }

    /** A minimal WebSocket client that puts every received packet in a queue. */
    private static final class RawClient implements WebSocket.Listener {
        WebSocket socket;
        private final StringBuilder buffer = new StringBuilder();
        private final BlockingQueue<Packet> received = new LinkedBlockingQueue<>();

        // java.net.http.WebSocket allows only one send at a time, so wait for each one.
        void send(Packet packet) throws Exception {
            sendRaw(PacketCodec.toJson(packet));
        }

        synchronized void sendRaw(String text) throws Exception {
            socket.sendText(text, true).get(2, TimeUnit.SECONDS);
        }

        Packet next() throws InterruptedException {
            Packet packet = received.poll(5, TimeUnit.SECONDS);
            assertNotNull(packet, "timed out waiting for a packet");
            return packet;
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                received.add(PacketCodec.fromJson(buffer.toString()));
                buffer.setLength(0);
            }
            webSocket.request(1);
            return null;
        }
    }
}
