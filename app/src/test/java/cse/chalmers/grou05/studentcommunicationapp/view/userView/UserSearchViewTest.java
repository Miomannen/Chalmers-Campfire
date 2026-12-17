package cse.chalmers.grou05.studentcommunicationapp.view.userView;

import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// In a scene but never shown: the scene gives the list the skin that shows its placeholder.
public class UserSearchViewTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private boolean closed;
    private final UserSearchView view = new UserSearchView(() -> closed = true);
    private final List<String> searches = new ArrayList<>();

    public UserSearchViewTest() {
        new Scene(view);
        view.setOnSearch(searches::add);
    }

    private TextField field() {
        return (TextField) view.lookup(".user-search-field");
    }

    private ListView<?> results() {
        return (ListView<?>) view.lookup(".user-search-results");
    }

    @Test
    public void typingIsReported() {
        field().setText("ali");

        assertEquals(List.of("ali"), searches);
    }

    @Test
    public void openingStartsWithAnEmptySearch() {
        field().setText("ali");
        searches.clear();

        view.aboutToOpen();

        assertEquals("", field().getText());
        assertEquals("", searches.getLast());
    }

    @Test
    public void resultsAreShownAndTheHintClearsThem() {
        view.showResults(List.of(new UserSearchResult("2", "Alice Andersson", List.of("Chalmers"))));
        assertEquals(1, results().getItems().size());

        view.showHint();
        assertTrue(results().getItems().isEmpty());
        assertNotEquals("No one found", ((Label) results().getPlaceholder()).getText());
    }

    @Test
    public void noResultsSaysThatNoOneWasFound() {
        view.showResults(List.of());

        assertEquals("No one found", ((Label) results().getPlaceholder()).getText());
    }

    @Test
    public void closeClosesTheCard() {
        view.close();

        assertTrue(closed);
    }
}
