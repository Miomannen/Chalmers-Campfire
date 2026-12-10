package cse.chalmers.grou05.studentcommunicationapp.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLogListener;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import org.junit.jupiter.api.Test;

class ChatLogTest {

    @Test
    void addMessageStoresTheMessage() {
        ChatLog log = new ChatLog();
        Profile alice = new Profile("a", "Alice");
        Message message = new Message("hej", alice);

        log.addMessage(message);

        assertEquals(List.of(message), log.getMessages());
    }

    @Test
    void listenerIsNotifiedWhenMessageIsAdded() {
        ChatLog log = new ChatLog();
        List<Message> received = new ArrayList<>();
        log.addListener(received::add);
        Profile alice = new Profile("a", "Alice");

        Message message = new Message("hej", alice);
        log.addMessage(message);

        assertEquals(1, received.size());
        assertSame(message, received.get(0));
    }

    @Test
    void allListenersAreNotified() {
        ChatLog log = new ChatLog();
        List<Message> first = new ArrayList<>();
        List<Message> second = new ArrayList<>();
        log.addListener(first::add);
        log.addListener(second::add);
        Profile alice = new Profile("a", "Alice");

        log.addMessage(new Message("hej", alice));

        assertEquals(1, first.size());
        assertEquals(1, second.size());
    }

    @Test
    void removedListenerIsNotNotified() {
        ChatLog log = new ChatLog();
        List<Message> received = new ArrayList<>();
        ChatLogListener listener = received::add;
        log.addListener(listener);
        log.removeListener(listener);
        Profile alice = new Profile("a", "Alice");

        log.addMessage(new Message("hej", alice));

        assertTrue(received.isEmpty());
    }

    @Test
    void listenerCanRemoveItselfWhileBeingNotified() {
        ChatLog log = new ChatLog();
        List<Message> received = new ArrayList<>();
        Profile alice = new Profile("a", "Alice");
        ChatLogListener[] holder = new ChatLogListener[1];
        holder[0] = message -> {
            received.add(message);
            log.removeListener(holder[0]);
        };
        log.addListener(holder[0]);

        log.addMessage(new Message("ett", alice));
        log.addMessage(new Message("två", alice));

        assertEquals(1, received.size());
    }

    @Test
    void containsMessageIsTrueForAddedMessage() {
        ChatLog log = new ChatLog();
        Profile alice = new Profile("a", "Alice");
        Message message = new Message("hej", alice);
        log.addMessage(message);

        assertTrue(log.containsMessage(message.getId()));
    }

    @Test
    void containsMessageIsFalseForUnknownId() {
        ChatLog log = new ChatLog();
        Profile alice = new Profile("a", "Alice");
        log.addMessage(new Message("hej", alice));

        assertFalse(log.containsMessage("missing"));
    }

    @Test
    void containsMessageIsFalseForEmptyLog() {
        assertFalse(new ChatLog().containsMessage("missing"));
    }

    @Test
    void getMessageReturnsMessageWithId() {
        ChatLog log = new ChatLog();
        Profile alice = new Profile("a", "Alice");
        Profile bob = new Profile("b", "bob");
        Message first = new Message("hej", alice);
        Message second = new Message("hej", bob);
        log.addMessage(first);
        log.addMessage(second);

        assertSame(second, log.getMessage(second.getId()));
    }

    @Test
    void getMessageThrowsForMissingId() {
        ChatLog log = new ChatLog();
        Profile alice = new Profile("a", "Alice");
        log.addMessage(new Message("hej", alice));

        assertThrows(NoSuchElementException.class, () -> log.getMessage("missing"));
    }
}
