package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import java.util.NoSuchElementException;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChannelTest {

    @Test
    void gettersReturnConstructorValues() {
        Channel channel = new Channel("general", true);

        assertEquals("general", channel.getName());
        assertTrue(channel.isPublic());
    }

    @Test
    void privateChannelIsNotPublic() {
        Channel channel = new Channel( "secret", false);

        assertFalse(channel.isPublic());
    }

    @Test
    void setNameChangesName() {
        Channel channel = new Channel( "general", true);

        channel.setName("random");

        assertEquals("random", channel.getName());
    }

    @Test
    void toStringReturnsName() {
        Channel channel = new Channel("general", true);

        assertEquals("general", channel.toString());
    }

    @Test
    void newChannelHasEmptyChatlog() {
        Channel channel = new Channel("general", true);

        assertNotNull(channel.getChatlog());
        assertTrue(channel.getChatlog().getMessages().isEmpty());
    }

    @Test
    void getChatlogReturnsSameLogEveryTime() {
        Channel channel = new Channel( "general", true);

        assertSame(channel.getChatlog(), channel.getChatlog());
    }

    @Test
    void twoChannelsDoNotShareChatlog() {
        Channel first = new Channel( "general", true);
        Channel second = new Channel( "random", true);

        assertNotSame(first.getChatlog(), second.getChatlog());
        first.getChatlog().addMessage(new Message("hej", "Alice"));
        assertTrue(second.getChatlog().getMessages().isEmpty());
    }

    @Test
    void containsMessageIsTrueForAddedMessage() {
        Channel channel = new Channel("general", true);
        Message message = new Message("hej", "Alice");
        channel.getChatlog().addMessage(message);

        assertTrue(channel.containsMessage(message.getId()));
    }

    @Test
    void containsMessageIsFalseForUnknownId() {
        Channel channel = new Channel( "general", true);
        channel.getChatlog().addMessage(new Message("hej", "Alice"));

        assertFalse(channel.containsMessage("missing"));
    }

    @Test
    void getMessageReturnsMessageWithId() {
        Channel channel = new Channel( "general", true);
        Message first = new Message("hej", "Alice");
        Message second = new Message("hej", "Bob");
        channel.getChatlog().addMessage(first);
        channel.getChatlog().addMessage(second);

        assertSame(second, channel.getMessage(second.getId()));
    }

    @Test
    void getMessageThrowsForMissingId() {
        Channel channel = new Channel( "general", true);

        assertThrows(NoSuchElementException.class, () -> channel.getMessage("missing"));
    }

    @Test
    void testHasIdNameInterface(){
        String firstName = "first";
        String secondName = "second";
        Channel primary = new Channel(firstName, true);
        Channel other = new Channel("other", true);

        assertNotNull(primary.getId());
        assertNotEquals(primary.getId(), other.getId());
        assertEquals(firstName, primary.getName());

        primary.setName(secondName);

        assertEquals(secondName, primary.getName());
    }
}
