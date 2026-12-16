package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLog;
import javafx.event.Event;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.skin.VirtualFlow;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

// In a scene of a fixed size but never shown: the scene gives the list the skin that scrolls it.
public class ChatLogWindowTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final ChatLogWindow window = new ChatLogWindow(address -> {}, attachment -> {}, profile -> {});
    private final ChatLog chatLog = new ChatLog();
    private final Profile alice = new Profile("a", "Alice");
    private final Profile bob = new Profile("b", "Bob");

    public ChatLogWindowTest() {
        new Scene(window, 400, 300);
    }
    
    

    @Test
    public void aChangedNameShowsUpInTheSendersMessages() {
        chatLog.addMessage(new Message("Hi", alice));
        window.showConversation("general", false, chatLog);
        window.applyCss();
        window.layout();

        alice.setName("Alice A");
        window.layout();

        assertEquals("Alice A", ((Label) window.lookup(".message-sender")).getText());
    }

    @Test
    public void eachSenderIsFollowedOnceAndNoLongerWhenAnotherConversationIsShown() {
        chatLog.addMessage(new Message("Hi", alice));
        chatLog.addMessage(new Message("Again", alice));
        chatLog.addMessage(new Message("Yes", bob));
        window.showConversation("general", false, chatLog);
        assertEquals(Set.of(alice, bob), window.followedSenders());

        window.showConversation("random", false, new ChatLog());

        assertTrue(window.followedSenders().isEmpty());
    }

    @Test
    public void messagesInARowFromTheSameSenderAreOneGroup() {
        chatLog.addMessage(new Message("Hi", alice));
        chatLog.addMessage(new Message("Are you there?", alice));
        chatLog.addMessage(new Message("Yes", bob));

        window.showConversation("general", false, chatLog);

        assertEquals(List.of(true, false, true), groupStarts());
    }

    @Test
    public void newMessagesContinueTheLastGroup() {
        window.showConversation("general", false, chatLog);

        chatLog.addMessage(new Message("Hi", alice));
        chatLog.addMessage(new Message("Again", alice));

        assertEquals(List.of(true, false), groupStarts());
    }

    @Test
    public void anotherConversationStartsANewGroup() {
        ChatLog other = new ChatLog();
        chatLog.addMessage(new Message("Hi", alice));
        other.addMessage(new Message("Hello", alice));
        window.showConversation("general", false, chatLog);

        window.showConversation("random", false, other);

        assertEquals(List.of(true), groupStarts());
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
        String name = "Alice";

        assertTrue(ChatLogWindow.startsGroup("Alice", first, "Bob", first));
    }

    @Test
    public void aChannelStartsWithItsIntro() {
        window.showConversation("general", true, chatLog);

        assertEquals(new ChatEntry.Intro("general", true), window.entries().getFirst());
    }

    @Test
    public void stopsListeningToTheOldConversation() {
        window.showConversation("general", false, chatLog);
        window.showConversation("random", false, new ChatLog());

        chatLog.addMessage(new Message("Hi", alice));

        assertTrue(groupStarts().isEmpty());
    }

    @Test
    public void noConversationShowsNothing() {
        window.showConversation("general", false, chatLog);

        window.showConversation(null, false, null);

        assertTrue(window.entries().isEmpty());
    }

    @Test
    public void onlyTheVisibleMessagesGetViews() {
        for (int i = 0; i < 500; i++) {
            chatLog.addMessage(new Message("Message " + i, i % 2 == 0 ? alice : bob));
        }
        window.showConversation("general", false, chatLog);
        layout();

        assertTrue(window.lookupAll(".message").size() < 30);
    }

    @Test
    public void aChannelOpensAtItsNewestMessage() {
        showLongConversation();

        assertEquals(lastIndex(), flow().getLastVisibleCell().getIndex());
        assertTrue(window.isNearBottom());
    }

    @Test
    public void atTheBottomNewMessagesScrollIntoView() {
        showLongConversation();

        chatLog.addMessage(new Message("New", bob));
        layout();

        assertEquals(lastIndex(), flow().getLastVisibleCell().getIndex());
        assertFalse(window.isNewMessagesButtonShown());
    }

    @Test
    public void seeingPartOfTheNewestMessageStillFollows() {
        showLongConversation();
        flow().scrollPixels(-20);
        layout();

        chatLog.addMessage(new Message("New", bob));
        layout();

        assertEquals(lastIndex(), flow().getLastVisibleCell().getIndex());
        assertFalse(window.isNewMessagesButtonShown());
    }

    @Test
    public void readingFurtherUpStaysAtTheSamePlace() {
        showLongConversation();
        list().scrollTo(0);
        layout();
        int firstShown = flow().getFirstVisibleCell().getIndex();

        chatLog.addMessage(new Message("New", bob));
        layout();

        assertEquals(firstShown, flow().getFirstVisibleCell().getIndex());
        assertTrue(window.isNewMessagesButtonShown());
    }

    @Test
    public void theButtonJumpsToTheNewestMessage() {
        showLongConversation();
        list().scrollTo(0);
        layout();
        chatLog.addMessage(new Message("New", bob));
        layout();

        newMessagesButton().fire();
        layout();

        assertEquals(lastIndex(), flow().getLastVisibleCell().getIndex());
        assertFalse(window.isNewMessagesButtonShown());
    }

    @Test
    public void scrollingDownYourselfHidesTheButton() {
        showLongConversation();
        list().scrollTo(0);
        layout();
        chatLog.addMessage(new Message("New", bob));
        layout();

        list().scrollTo(lastIndex());
        layout();

        assertFalse(window.isNewMessagesButtonShown());
    }

    @Test
    public void anotherChannelOpensAtItsNewestMessageAndHidesTheButton() {
        showLongConversation();
        list().scrollTo(0);
        layout();
        chatLog.addMessage(new Message("New", bob));
        ChatLog other = new ChatLog();
        for (int i = 0; i < 30; i++) {
            other.addMessage(new Message("Other " + i, i % 2 == 0 ? alice : bob));
        }

        window.showConversation("random", false, other);
        layout();

        assertEquals(lastIndex(), flow().getLastVisibleCell().getIndex());
        assertFalse(window.isNewMessagesButtonShown());
    }

    // Pressing the mouse used to select the message, and the list then rebuilt it. The link under the
    // mouse was replaced before the button was released, so the first click on a link was lost.
    @Test
    public void pressingALinkKeepsTheSameLinkUnderTheMouse() {
        chatLog.addMessage(new Message("See [the docs](https://example.com)", alice));
        window.showConversation("general", false, chatLog);
        layout();
        Node link = window.lookup(".md-link");
        Point2D center = link.localToScene(link.getBoundsInLocal().getCenterX(), link.getBoundsInLocal().getCenterY());

        Event.fireEvent(link, new MouseEvent(MouseEvent.MOUSE_PRESSED, center.getX(), center.getY(), 0, 0,
                MouseButton.PRIMARY, 1, false, false, false, false, true, false, false, false, false, true, null));
        layout();

        assertSame(link, window.lookup(".md-link"));
    }

    // Alice and Bob in turns, so none are grouped. Much taller than the window.
    private void showLongConversation() {
        for (int i = 0; i < 30; i++) {
            chatLog.addMessage(new Message("Message " + i, i % 2 == 0 ? alice : bob));
        }
        window.showConversation("general", false, chatLog);
        layout();
    }

    // A couple of passes, since the list sizes its rows after they have been laid out.
    private void layout() {
        for (int i = 0; i < 3; i++) {
            window.applyCss();
            window.layout();
        }
    }

    private List<Boolean> groupStarts() {
        return window.entries().stream()
                .filter(entry -> entry instanceof ChatEntry.Text)
                .map(entry -> ((ChatEntry.Text) entry).startsGroup())
                .toList();
    }

    private int lastIndex() {
        return window.entries().size() - 1;
    }

    private ListView<?> list() {
        return (ListView<?>) window.lookup(".message-list");
    }

    private VirtualFlow<?> flow() {
        return (VirtualFlow<?>) window.lookup(".virtual-flow");
    }

    private Button newMessagesButton() {
        return (Button) window.lookup(".new-messages");
    }
}
