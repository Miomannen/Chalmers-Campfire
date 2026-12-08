package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLog;
import javafx.application.Platform;
import javafx.scene.Scene;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

// The view is placed in a scene but never shown. The scene is needed for the ScrollPane to put the
// messages in the scene graph, so they can be found and counted through their style classes.
// The 5 minute limit is tested through startsGroup, since a Message always gets the current time.
public class ChatLogWindowTest {
    @BeforeAll
    static void startJavaFx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException alreadyStarted) {
            // Another test class has already started it, that's fine.
        }
    }

    private final ChatLogWindow window = new ChatLogWindow();
    private final ChatLog chatLog = new ChatLog();

    public ChatLogWindowTest() {
        new Scene(window);
    }

    @Test
    public void messagesInARowFromTheSameSenderAreOneGroup() {
        chatLog.addMessage(new Message("Hi", "Alice"));
        chatLog.addMessage(new Message("Are you there?", "Alice"));
        chatLog.addMessage(new Message("Yes", "Bob"));

        window.showConversation("general", chatLog);

        assertEquals(3, messageCount());
        assertEquals(2, groupCount());
    }

    @Test
    public void newMessagesContinueTheLastGroup() {
        window.showConversation("general", chatLog);

        chatLog.addMessage(new Message("Hi", "Alice"));
        chatLog.addMessage(new Message("Again", "Alice"));

        assertEquals(2, messageCount());
        assertEquals(1, groupCount());
    }

    @Test
    public void anotherConversationStartsANewGroup() {
        ChatLog other = new ChatLog();
        chatLog.addMessage(new Message("Hi", "Alice"));
        other.addMessage(new Message("Hello", "Alice"));
        window.showConversation("general", chatLog);

        window.showConversation("random", other);

        assertEquals(1, messageCount());
        assertEquals(1, groupCount());
    }

    @Test
    public void stopsListeningToTheOldConversation() {
        ChatLog other = new ChatLog();
        window.showConversation("general", chatLog);
        window.showConversation("random", other);

        chatLog.addMessage(new Message("Hi", "Alice"));

        assertEquals(0, messageCount());
    }

    @Test
    public void noConversationShowsNothing() {
        window.showConversation("general", chatLog);

        window.showConversation(null, null);

        window.applyCss();
        assertNull(window.lookup(".channel-intro"));
        assertEquals(0, messageCount());
    }

    @Test
    public void theSameSenderWithinFiveMinutesContinuesTheGroup() {
        LocalDateTime first = LocalDateTime.of(2026, 12, 8, 12, 0);

        assertFalse(ChatLogWindow.startsGroup("Alice", first, "Alice", first.plusMinutes(4)));
        assertFalse(ChatLogWindow.startsGroup("Alice", first, "Alice", first.plusMinutes(5)));
    }

    @Test
    public void moreThanFiveMinutesStartsANewGroup() {
        LocalDateTime first = LocalDateTime.of(2026, 12, 8, 12, 0);

        assertTrue(ChatLogWindow.startsGroup("Alice", first, "Alice", first.plusMinutes(5).plusSeconds(1)));
    }

    @Test
    public void anotherSenderStartsANewGroupRightAway() {
        LocalDateTime first = LocalDateTime.of(2026, 12, 8, 12, 0);

        assertTrue(ChatLogWindow.startsGroup("Alice", first, "Bob", first));
    }

    private int messageCount() {
        window.applyCss();
        return window.lookupAll(".message").size();
    }

    private int groupCount() {
        window.applyCss();
        return window.lookupAll(".message.first-in-group").size();
    }
}
