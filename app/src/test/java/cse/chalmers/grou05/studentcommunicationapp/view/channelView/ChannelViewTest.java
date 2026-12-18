package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageRow;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// In a scene but never shown: the scene gives the list the skin that handles its keys.
public class ChannelViewTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final Channel first = new Channel("1", "general", true);
    private final Channel second = new Channel("2", "random", true);
    private final ChannelView view = new ChannelView(List.of(first, second), (title, text, confirmText, onConfirm) -> {});
    private Channel chosen;

    public ChannelViewTest() {
        new Scene(view);
        view.applyCss();
        view.addListener(channel -> chosen = channel);
    }

    @Test
    public void nextChannelIsTheOneBelowAndStartsOverAtTheEnd() {
        view.selectRelative(1);
        assertSame(second, chosen);

        view.selectRelative(1);
        assertSame(first, chosen);
    }

    @Test
    public void previousChannelFromTheFirstIsTheLast() {
        view.selectRelative(-1);

        assertSame(second, chosen);
    }

    @Test
    public void arrowKeysDoNotChangeChannel() {
        ListView<?> list = (ListView<?>) view.lookup(".list-view");
        for (KeyCode key : List.of(KeyCode.DOWN, KeyCode.PAGE_DOWN, KeyCode.END)) {
            list.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", key, false, false, false, false));
        }

        assertSame(first, chosen);
    }

    // --- search ---

    private TextField searchField() {
        return (TextField) view.lookup(".channel-search");
    }

    @Test
    public void typingInTheSearchFieldIsReported() {
        List<String> searches = new java.util.ArrayList<>();
        view.setOnSearch(searches::add);

        searchField().setText("gen");

        assertEquals(List.of("gen"), searches);
    }

    @Test
    public void resultsAreShownInPlaceOfTheChannelList() {
        ListView<?> channelList = (ListView<?>) view.lookup(".list-view");

        view.showSearchResults(List.of(new ChannelSearchResult(second, false)));

        assertFalse(channelList.isVisible());

        view.showChannelList();

        assertTrue(channelList.isVisible());
    }

    @Test
    public void showingChannelsEndsTheSearch() {
        searchField().setText("ran");
        view.showSearchResults(List.of(new ChannelSearchResult(second, true)));

        view.showChannels(List.of(first, second), second);

        assertEquals("", searchField().getText());
        assertTrue(view.lookup(".list-view").isVisible());
        assertSame(second, chosen);
    }

    @Test
    public void clickingAResultIsReported() {
        List<Channel> opened = new java.util.ArrayList<>();
        view.setOnOpen(opened::add);
        view.showSearchResults(List.of(new ChannelSearchResult(second, false)));
        ListView<?> results = (ListView<?>) view.lookupAll(".list-view").toArray()[1];

        results.getSelectionModel().select(0);

        assertEquals(List.of(second), opened);
    }

    @Test
    public void escapeClearsTheSearch() {
        searchField().setText("gen");

        searchField().fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false));

        assertEquals("", searchField().getText());
    }

    @Test
    public void rightClickMenuLeavesTheChannelOfTheRow() {
        Channel[] left = new Channel[1];
        view.setOnLeave(channel -> left[0] = channel);
        @SuppressWarnings("unchecked")
        ListView<Channel> list = (ListView<Channel>) view.lookup(".list-view");
        ChannelCell cell = (ChannelCell) list.getCellFactory().call(list);
        cell.updateItem(second, false);

        cell.getContextMenu().getItems().getFirst().fire();

        assertSame(second, left[0]);
    }

    @Test
    public void emptyRowHasNoMenu() {
        ChannelCell cell = new ChannelCell(channel -> {});

        cell.updateItem(null, true);

        assertNull(cell.getContextMenu());
    }

    // --- direct messages under the channels ---

    private ListView<?> directMessageList() {
        return (ListView<?>) view.lookup(".direct-message-list");
    }

    @Test
    public void choosingADirectMessageClearsTheChannelWithoutTellingTheChannelListeners() {
        List<String> opened = new ArrayList<>();
        view.setOnOpenDirectMessage(opened::add);
        view.showDirectMessages(List.of(new DirectMessageRow("2", "Alice")), null);

        directMessageList().getSelectionModel().select(0);

        assertEquals(List.of("2"), opened);
        assertNull(((ListView<?>) view.lookup(".list-view")).getSelectionModel().getSelectedItem());
        // Not told about the cleared channel, which would close the direct message again.
        assertSame(first, chosen);
    }

    @Test
    public void choosingAChannelClearsTheDirectMessage() {
        view.showDirectMessages(List.of(new DirectMessageRow("2", "Alice")), "2");

        view.selectRelative(1);

        assertSame(second, chosen);
        assertNull(directMessageList().getSelectionModel().getSelectedItem());
    }

    @Test
    public void showingAnOpenDirectMessageSelectsOnlyIt() {
        List<String> opened = new ArrayList<>();
        view.setOnOpenDirectMessage(opened::add);

        view.showDirectMessages(List.of(new DirectMessageRow("2", "Alice"), new DirectMessageRow("3", "Bob")), "3");

        assertEquals(new DirectMessageRow("3", "Bob"), directMessageList().getSelectionModel().getSelectedItem());
        assertNull(((ListView<?>) view.lookup(".list-view")).getSelectionModel().getSelectedItem());
        assertTrue(opened.isEmpty());
    }
}
