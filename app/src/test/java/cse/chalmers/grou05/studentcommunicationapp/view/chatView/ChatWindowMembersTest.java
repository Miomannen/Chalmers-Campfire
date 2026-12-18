package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import javafx.scene.Node;
import javafx.scene.Scene;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// The member list only makes sense in a channel: a direct message is only you and one more.
public class ChatWindowMembersTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final ChatWindow chat = new ChatWindow(url -> {}, attachment -> {});

    public ChatWindowMembersTest() {
        new Scene(chat);
    }

    private Node membersButton() {
        return chat.lookup(".members-button");
    }

    @Test
    public void inAChannelTheMembersButtonIsShown() {
        chat.showConversation("general", false, new ChatLog());

        assertTrue(chat.membersAvailableProperty().get());
        assertTrue(membersButton().isVisible());
    }

    @Test
    public void inADirectMessageTheMembersButtonIsHidden() {
        chat.showConversation("general", false, new ChatLog());

        chat.showDirectMessage("Alice", new ChatLog(), List.of(), "w1");

        assertFalse(chat.membersAvailableProperty().get());
        assertFalse(membersButton().isVisible());
        assertFalse(membersButton().isManaged());
    }

    @Test
    public void withNothingOpenTheMembersButtonIsHidden() {
        chat.showConversation("general", false, new ChatLog());

        chat.showNoConversation();

        assertFalse(membersButton().isVisible());
    }
}
