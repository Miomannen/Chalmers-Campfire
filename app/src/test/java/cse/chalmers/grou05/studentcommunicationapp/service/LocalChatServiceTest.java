// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Testar att LocalChatService (offline-läget) ger tillbaka meddelandena oförändrade, i rätt kanal.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.service;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatObserver;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalChatServiceTest {

    private final List<String> channels = new ArrayList<>();
    private final List<Message> messages = new ArrayList<>();
    private final List<List<String>> userLists = new ArrayList<>();
    private final ChatObserver observer = new ChatObserver() {
        @Override
        public void onMessage(String channelId, Message message) {
            channels.add(channelId);
            messages.add(message);
        }

        @Override
        public void onUsersChanged(List<String> allUsers) {
            userLists.add(allUsers);
        }

        @Override
        public void onDisconnected(String reasonForDisconnect) {
            throw new AssertionError("offline never disconnects");
        }
    };

    @Test
    void messagesComeBackUnchangedInTheirChannel() {
        LocalChatService service = new LocalChatService();
        service.join("Anna", observer);
        assertEquals(List.of(List.of("Anna")), userLists);

        Message message = new Message("hej", "Anna B", List.of("TA"));
        service.send("21", message);

        assertEquals(List.of("21"), channels);
        assertSame(message, messages.getFirst());
    }

    @Test
    void sendBeforeJoinOrAfterLeaveThrows() {
        LocalChatService service = new LocalChatService();
        Message message = new Message("hej", "Anna");
        assertThrows(IllegalStateException.class, () -> service.send("00", message));
        service.join("Anna", observer);
        service.leave();
        assertThrows(IllegalStateException.class, () -> service.send("00", message));
        assertTrue(messages.isEmpty());
    }
}
