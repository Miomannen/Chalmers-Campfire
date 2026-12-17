package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// In a scene but never shown: the scene gives the list the skin that makes its cells.
public class WorkspaceSearchViewTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final List<String> searches = new ArrayList<>();
    private final List<String> joins = new ArrayList<>();
    private boolean closed;
    private final WorkspaceSearchView view = new WorkspaceSearchView(() -> closed = true);

    public WorkspaceSearchViewTest() {
        new Scene(view, 520, 500);
        view.setOnSearch(searches::add);
        view.setOnJoin(joins::add);
    }

    private TextField field() {
        return (TextField) view.lookup(".workspace-search-field");
    }

    private ListView<?> results() {
        return (ListView<?>) view.lookup(".workspace-search-results");
    }

    @Test
    public void typingIsReported() {
        field().setText("tda");

        assertEquals(List.of("tda"), searches);
    }

    // The empty search shows every workspace, so it is reported even if the field was empty.
    @Test
    public void openingReportsAnEmptySearch() {
        view.aboutToOpen();

        assertEquals("", searches.getLast());
    }

    @Test
    public void onlyWorkspacesYouAreNotInHaveAJoinButton() {
        view.showResults(List.of(
                new WorkspaceSearchResult("w1", "Chalmers", true),
                new WorkspaceSearchResult("w2", "CHARM", false)));
        view.applyCss();
        view.layout();

        List<Button> joinButtons = view.lookupAll(".workspace-join-button").stream()
                .filter(node -> node.getParent() != null && node.getScene() != null)
                .map(Button.class::cast)
                .toList();
        assertEquals(1, joinButtons.size());

        joinButtons.getFirst().fire();
        assertEquals(List.of("w2"), joins);
    }

    // Only the name is shortened, "Join" and "Joined" are always shown in full.
    @Test
    public void joinAndJoinedAreNeverShortenedByALongName() {
        String longName = "A very long workspace name ".repeat(10);
        view.showResults(List.of(
                new WorkspaceSearchResult("w1", longName, true),
                new WorkspaceSearchResult("w2", longName, false)));
        view.applyCss();
        view.layout();

        for (String styleClass : List.of(".workspace-join-button", ".workspace-search-joined")) {
            Region shown = view.lookupAll(styleClass).stream()
                    .filter(node -> node.getParent() != null)
                    .map(Region.class::cast)
                    .findFirst().orElseThrow();
            assertTrue(shown.getWidth() >= shown.prefWidth(-1), styleClass + " is shortened");
        }
    }

    @Test
    public void resultsAreShown() {
        view.showResults(List.of(new WorkspaceSearchResult("w1", "Chalmers", false)));

        assertEquals(1, results().getItems().size());
    }

    @Test
    public void closeClosesTheCard() {
        view.close();

        assertTrue(closed);
    }
}
