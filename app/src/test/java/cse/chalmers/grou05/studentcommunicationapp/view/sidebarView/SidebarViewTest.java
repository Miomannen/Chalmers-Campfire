package cse.chalmers.grou05.studentcommunicationapp.view.sidebarView;

import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Also tests ProfileCard, which is only used inside the sidebar.
public class SidebarViewTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private int editPressed = 0;
    private final SidebarView sidebar = new SidebarView(new Pane(), () -> editPressed++, "⌘,");
    private final Profile profile = new Profile("p", "John Doe");

    public SidebarViewTest() {
        new Scene(sidebar);
        sidebar.applyCss();
    }

    @Test
    public void showsTheWorkspaceAndYourNameInIt() {
        sidebar.showWorkspace("Chalmers", profile);

        assertEquals("Chalmers", label(".sidebar-header").getText());
        assertEquals("John Doe", label(".profile-card-name").getText());
        assertEquals("JD", label(".avatar").getText());
    }

    @Test
    public void withoutTitlesThereIsNoSubtitle() {
        sidebar.showWorkspace("Chalmers", profile);

        assertFalse(label(".profile-card-subtitle").isVisible());
        assertFalse(label(".profile-card-subtitle").isManaged());
    }

    @Test
    public void theFirstTitleIsTheSubtitle() {
        profile.addTitle("Treasurer");
        profile.addTitle("TA");

        sidebar.showWorkspace("Chalmers", profile);

        assertEquals("Treasurer", label(".profile-card-subtitle").getText());
        assertTrue(label(".profile-card-subtitle").isVisible());
    }

    @Test
    public void anotherProfileReplacesTheOldOne() {
        profile.addTitle("Treasurer");
        sidebar.showWorkspace("Chalmers", profile);

        sidebar.showWorkspace("sexIT", new Profile("q", "Jane Roe"));

        assertEquals("sexIT", label(".sidebar-header").getText());
        assertEquals("Jane Roe", label(".profile-card-name").getText());
        assertFalse(label(".profile-card-subtitle").isVisible());
    }

    @Test
    public void pressingTheCardOpensTheProfileSettings() {
        ((Button) sidebar.lookup(".profile-card")).fire();

        assertEquals(1, editPressed);
    }

    private Label label(String selector) {
        return (Label) sidebar.lookup(selector);
    }
}
