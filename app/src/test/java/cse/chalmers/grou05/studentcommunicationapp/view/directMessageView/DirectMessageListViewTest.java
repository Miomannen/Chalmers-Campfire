package cse.chalmers.grou05.studentcommunicationapp.view.directMessageView;

import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DirectMessageListViewTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final DirectMessageListView view = new DirectMessageListView();
    private final List<String> opened = new ArrayList<>();
    private final DirectMessageRow alice = new DirectMessageRow("2", "Alice");
    private final DirectMessageRow bob = new DirectMessageRow("3", "Bob");

    public DirectMessageListViewTest() {
        new Scene(view);
        view.setOnOpenDirectMessage(opened::add);
    }

    private ListView<?> list() {
        return (ListView<?>) view.lookup(".direct-message-list");
    }

    @Test
    public void peopleAreShownAndTheOpenOneIsSelectedWithoutBeingReported() {
        view.showDirectMessages(List.of(alice, bob), "3");

        assertEquals(List.of(alice, bob), list().getItems());
        assertEquals(bob, list().getSelectionModel().getSelectedItem());
        assertTrue(opened.isEmpty());
    }

    @Test
    public void choosingSomeoneReportsTheirId() {
        view.showDirectMessages(List.of(alice, bob), null);

        list().getSelectionModel().select(0);

        assertEquals(List.of("2"), opened);
    }

    @Test
    public void nobodyOpenMeansNobodySelected() {
        view.showDirectMessages(List.of(alice), "2");

        view.showDirectMessages(List.of(alice), null);

        assertNull(list().getSelectionModel().getSelectedItem());
    }

    // Alt+Up/Down in the direct messages.
    @Test
    public void steppingChoosesTheNextPersonAndStartsOverAtTheEnd() {
        view.showDirectMessages(List.of(alice, bob), null);

        view.selectRelative(1);
        view.selectRelative(1);
        view.selectRelative(1);

        assertEquals(List.of("2", "3", "2"), opened);
    }

    @Test
    public void steppingUpWithNobodyChosenChoosesTheLast() {
        view.showDirectMessages(List.of(alice, bob), null);

        view.selectRelative(-1);

        assertEquals(List.of("3"), opened);
    }
}
