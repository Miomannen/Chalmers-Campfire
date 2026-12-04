// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Testar att LocalChatService (offline-läget) ekar meddelanden med profilens namn och titlar.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.service;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatObserver;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalChatServiceTest {

    private final List<Message> messages = new ArrayList<>();
    private final List<List<String>> userLists = new ArrayList<>();
    private final ChatObserver observer = new ChatObserver() {
        @Override
        public void onMessage(String channelId, Message message) {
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
    void messagesAreEchoedWithTheProfilesCurrentNameAndTitles() {
        Profile profile = new Profile("1", "Anna");
        profile.addTitle("TA");
        LocalChatService service = new LocalChatService(() -> profile);
        service.join("ignored", observer);
        assertEquals(List.of(List.of("Anna")), userLists);

        service.send("00", "hej");
        profile.setName("Anna B");
        service.send("00", "igen");

        assertEquals("hej", messages.get(0).getText());
        assertEquals("Anna", messages.get(0).getSender());
        assertEquals(List.of("TA"), messages.get(0).getSenderTitles());
        assertEquals("Anna B", messages.get(1).getSender());
    }

    @Test
    void updateProfileReportsTheNewName() {
        Profile profile = new Profile("1", "Anna");
        LocalChatService service = new LocalChatService(() -> profile);
        service.join("Anna", observer);
        profile.setName("Anna B");
        service.updateProfile("Anna B", List.of());
        assertEquals(List.of(List.of("Anna"), List.of("Anna B")), userLists);
    }

    @Test
    void sendBeforeJoinOrAfterLeaveThrows() {
        LocalChatService service = new LocalChatService(() -> new Profile("1", "Anna"));
        assertThrows(IllegalStateException.class, () -> service.send("00", "hej"));
        service.join("Anna", observer);
        service.leave();
        assertThrows(IllegalStateException.class, () -> service.send("00", "hej"));
        assertTrue(messages.isEmpty());
    }
}
