package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageTab;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ToggleButton;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// The tabs above a direct message, one per workspace you share with the person.
public class ChatWindowTabsTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final ChatWindow chat = new ChatWindow(url -> {}, attachment -> {});
    private final List<String> switched = new ArrayList<>();
    private final List<DirectMessageTab> tabs =
            List.of(new DirectMessageTab("w1", "TDA367"), new DirectMessageTab("w2", "IT-sektionen"));

    public ChatWindowTabsTest() {
        new Scene(chat);
        chat.setOnSwitchDirectMessageTab(switched::add);
    }

    private Node tabBar() {
        return chat.lookup(".direct-message-tabs");
    }

    private List<ToggleButton> tabButtons() {
        return chat.lookupAll(".direct-message-tab").stream().map(ToggleButton.class::cast).toList();
    }

    @Test
    public void aDirectMessageShowsOneTabPerWorkspaceWithTheOpenOneSelected() {
        chat.showDirectMessage("Alice", new ChatLog(), tabs, "w2");

        assertTrue(tabBar().isVisible());
        assertEquals(List.of("TDA367", "IT-sektionen"), tabButtons().stream().map(ToggleButton::getText).toList());
        assertFalse(tabButtons().get(0).isSelected());
        assertTrue(tabButtons().get(1).isSelected());
        assertTrue(switched.isEmpty());
    }

    @Test
    public void clickingAnotherTabReportsItsWorkspace() {
        chat.showDirectMessage("Alice", new ChatLog(), tabs, "w2");

        tabButtons().get(0).fire();

        assertEquals(List.of("w1"), switched);
    }

    @Test
    public void channelsAndNothingOpenHaveNoTabs() {
        chat.showDirectMessage("Alice", new ChatLog(), tabs, "w1");

        chat.showConversation("general", false, new ChatLog());
        assertFalse(tabBar().isVisible());

        chat.showDirectMessage("Alice", new ChatLog(), tabs, "w1");
        chat.showNoConversation();
        assertFalse(tabBar().isVisible());
    }

    // E.g. a direct message opened under a workspace's channels.
    @Test
    public void aDirectMessageWithoutTabsShowsNoTabBar() {
        chat.showDirectMessage("Alice", new ChatLog(), List.of(), "w1");

        assertFalse(tabBar().isVisible());
    }

    // Ctrl+Tab and Ctrl+Shift+Tab in the direct messages.
    @Test
    public void steppingOpensTheNextTabAndGoesAroundAtTheEnds() {
        chat.showDirectMessage("Alice", new ChatLog(), tabs, "w1");

        chat.selectRelativeDirectMessageTab(1);
        // The controller shows the direct message again with the new tab selected.
        chat.showDirectMessage("Alice", new ChatLog(), tabs, "w2");
        chat.selectRelativeDirectMessageTab(1);

        assertEquals(List.of("w2", "w1"), switched);
    }

    @Test
    public void steppingBackFromTheFirstTabOpensTheLast() {
        chat.showDirectMessage("Alice", new ChatLog(), tabs, "w1");

        chat.selectRelativeDirectMessageTab(-1);

        assertEquals(List.of("w2"), switched);
    }

    @Test
    public void steppingDoesNothingWithoutTabs() {
        chat.showDirectMessage("Alice", new ChatLog(), List.of(new DirectMessageTab("w1", "TDA367")), "w1");
        chat.selectRelativeDirectMessageTab(1);

        chat.showConversation("general", false, new ChatLog());
        chat.selectRelativeDirectMessageTab(1);

        assertTrue(switched.isEmpty());
    }
}
