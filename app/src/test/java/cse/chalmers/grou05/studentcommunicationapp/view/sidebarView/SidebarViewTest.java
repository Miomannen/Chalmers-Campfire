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
    private final SidebarView sidebar = new SidebarView(new Pane(), new Pane(), () -> editPressed++, "⌘,");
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

    @Test
    public void theProfileCanOnlyBeEditedWhenAProfileIsShown() {
        sidebar.showWorkspace("TDA367", profile);
        assertTrue(sidebar.canEditProfile());

        sidebar.showDirectMessageList("John the account");
        assertFalse(sidebar.canEditProfile());

        sidebar.showDirectMessageProfile(new Profile("c", "John in CHARM"));
        assertTrue(sidebar.canEditProfile());

        sidebar.showDirectMessageList("John the account");
        sidebar.showChannelList();
        assertTrue(sidebar.canEditProfile());
    }

    @Test
    public void theProfileCardFollowsTheShownProfile() {
        sidebar.showWorkspace("TDA367", profile);

        profile.setName("John Renamed");

        assertEquals("John Renamed", label(".profile-card-name").getText());
    }

    private Label label(String selector) {
        return (Label) sidebar.lookup(selector);
    }

    // --- channels or direct messages ---

    @Test
    public void theDirectMessagesReplaceTheChannelsAndTheHeader() {
        sidebar.showWorkspace("TDA367", profile);

        sidebar.showDirectMessageList("John Doe the account");
        assertEquals("Direct messages", label(".sidebar-header").getText());

        // A workspace shown meanwhile doesn't take the header back while the direct messages are shown.
        sidebar.showWorkspace("CHARM", profile);
        assertEquals("Direct messages", label(".sidebar-header").getText());

        sidebar.showChannelList();
        assertEquals("CHARM", label(".sidebar-header").getText());
    }

    @Test
    public void theProfileCardShowsTheAccountsNameInTheDirectMessagesUntilOneIsChosen() {
        profile.addTitle("TA");
        sidebar.showWorkspace("TDA367", profile);

        sidebar.showDirectMessageList("John the account");
        assertEquals("John the account", label(".profile-card-name").getText());
        assertFalse(label(".profile-card-subtitle").isVisible());

        Profile inCharm = new Profile("c", "John in CHARM");
        sidebar.showDirectMessageProfile(inCharm);
        assertEquals("John in CHARM", label(".profile-card-name").getText());

        // Back in the workspace, its profile is shown again.
        sidebar.showChannelList();
        assertEquals("John Doe", label(".profile-card-name").getText());
        assertTrue(label(".profile-card-subtitle").isVisible());
    }
}
