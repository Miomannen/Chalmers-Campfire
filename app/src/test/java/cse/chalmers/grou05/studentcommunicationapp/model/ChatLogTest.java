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
import org.junit.jupiter.api.Test;

class ChatLogTest {

    @Test
    void addMessageStoresTheMessage() {
        ChatLog log = new ChatLog();
        Message message = new Message("hej", "Alice");

        log.addMessage(message);

        assertEquals(List.of(message), log.getMessages());
    }

    @Test
    void listenerIsNotifiedWhenMessageIsAdded() {
        ChatLog log = new ChatLog();
        List<Message> received = new ArrayList<>();
        log.addListener(received::add);

        Message message = new Message("hej", "Alice");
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

        log.addMessage(new Message("hej", "Alice"));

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

        log.addMessage(new Message("hej", "Alice"));

        assertTrue(received.isEmpty());
    }

    @Test
    void listenerCanRemoveItselfWhileBeingNotified() {
        ChatLog log = new ChatLog();
        List<Message> received = new ArrayList<>();
        ChatLogListener[] holder = new ChatLogListener[1];
        holder[0] = message -> {
            received.add(message);
            log.removeListener(holder[0]);
        };
        log.addListener(holder[0]);

        log.addMessage(new Message("ett", "Alice"));
        log.addMessage(new Message("två", "Alice"));

        assertEquals(1, received.size());
    }

    @Test
    void containsMessageIsTrueForAddedMessage() {
        ChatLog log = new ChatLog();
        Message message = new Message("hej", "Alice");
        log.addMessage(message);

        assertTrue(log.containsMessage(message.getId()));
    }

    @Test
    void containsMessageIsFalseForUnknownId() {
        ChatLog log = new ChatLog();
        log.addMessage(new Message("hej", "Alice"));

        assertFalse(log.containsMessage("missing"));
    }

    @Test
    void containsMessageIsFalseForEmptyLog() {
        assertFalse(new ChatLog().containsMessage("missing"));
    }

    @Test
    void getMessageReturnsMessageWithId() {
        ChatLog log = new ChatLog();
        Message first = new Message("hej", "Alice");
        Message second = new Message("hej", "Bob");
        log.addMessage(first);
        log.addMessage(second);

        assertSame(second, log.getMessage(second.getId()));
    }

    @Test
    void getMessageThrowsForMissingId() {
        ChatLog log = new ChatLog();
        log.addMessage(new Message("hej", "Alice"));

        assertThrows(NoSuchElementException.class, () -> log.getMessage("missing"));
    }
}
