package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import java.util.NoSuchElementException;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChannelTest {
    Profile alice = new Profile("a", "Alice");
    Profile bob = new Profile("b", "Bob");

    @Test
    void gettersReturnConstructorValues() {
        Channel channel = new Channel("c1", "general", true);

        assertEquals("c1", channel.getId());
        assertEquals("general", channel.getName());
        assertTrue(channel.isPublic());
    }

    @Test
    void privateChannelIsNotPublic() {
        Channel channel = new Channel("c1", "secret", false);

        assertFalse(channel.isPublic());
    }

    @Test
    void setNameChangesName() {
        Channel channel = new Channel("c1", "general", true);

        channel.setName("random");

        assertEquals("random", channel.getName());
    }

    @Test
    void toStringReturnsName() {
        Channel channel = new Channel("c1", "general", true);

        assertEquals("general", channel.toString());
    }

    @Test
    void newChannelHasEmptyChatlog() {
        Channel channel = new Channel("c1", "general", true);

        assertNotNull(channel.getChatlog());
        assertTrue(channel.getChatlog().getMessages().isEmpty());
    }

    @Test
    void getChatlogReturnsSameLogEveryTime() {
        Channel channel = new Channel("c1", "general", true);

        assertSame(channel.getChatlog(), channel.getChatlog());
    }

    @Test
    void twoChannelsDoNotShareChatlog() {
        Channel first = new Channel("c1", "general", true);
        Channel second = new Channel("c2", "random", true);

        assertNotSame(first.getChatlog(), second.getChatlog());
        first.getChatlog().addMessage(new Message("hej", alice));
        assertTrue(second.getChatlog().getMessages().isEmpty());
    }

    @Test
    void containsMessageIsTrueForAddedMessage() {
        Channel channel = new Channel("c1", "general", true);
        Message message = new Message("hej", alice);
        channel.getChatlog().addMessage(message);

        assertTrue(channel.containsMessage(message.getId()));
    }

    @Test
    void containsMessageIsFalseForUnknownId() {
        Channel channel = new Channel("c1", "general", true);
        channel.getChatlog().addMessage(new Message("hej", alice));

        assertFalse(channel.containsMessage("missing"));
    }

    @Test
    void getMessageReturnsMessageWithId() {
        Channel channel = new Channel("c1", "general", true);
        Message first = new Message("hej", alice);
        Message second = new Message("hej", bob);
        channel.getChatlog().addMessage(first);
        channel.getChatlog().addMessage(second);

        assertSame(second, channel.getMessage(second.getId()));
    }

    @Test
    void getMessageThrowsForMissingId() {
        Channel channel = new Channel("c1", "general", true);

        assertThrows(NoSuchElementException.class, () -> channel.getMessage("missing"));
    }
}
