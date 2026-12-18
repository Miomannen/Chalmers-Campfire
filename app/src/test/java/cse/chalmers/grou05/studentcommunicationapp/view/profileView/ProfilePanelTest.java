package cse.chalmers.grou05.studentcommunicationapp.view.profileView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ProfilePanelTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private int editsOpened = 0;
    private final ProfilePanel panel = new ProfilePanel(() -> editsOpened++);
    private final Profile alice = new Profile("a", "Alice Andersson");
    private final Profile bob = new Profile("b", "Bob");

    // The scroll pane only puts its content in the panel once it has a skin, so the parts can be looked up.
    public ProfilePanelTest() {
        new Scene(panel);
        panel.applyCss();
    }

    @Test
    public void isClosedAndTakesNoSpaceAtFirst() {
        assertFalse(panel.isOpen());
        assertFalse(panel.isManaged());
    }

    @Test
    public void showsTheNameAvatarAndTitles() {
        alice.addTitle("TA");
        alice.addTitle("Student");

        panel.showProfile(alice, false);

        assertTrue(panel.isOpen());
        assertEquals("Alice Andersson", ((Label) panel.lookup(".profile-panel-name")).getText());
        assertEquals("AA", ((Label) panel.lookup(".profile-panel-avatar")).getText());
        assertEquals(List.of("TA", "Student"), titles());
        assertFalse(isShown(".profile-panel-empty"));
    }

    @Test
    public void saysSoWhenThereAreNoTitles() {
        panel.showProfile(bob, false);

        assertTrue(isShown(".profile-panel-empty"));
        assertFalse(isShown(".profile-panel-titles"));
    }

    @Test
    public void theBannerHasTheSameColorAsTheAvatar() {
        panel.showProfile(alice, false);
        panel.showProfile(bob, false);

        assertEquals(colorClasses(panel.lookup(".profile-panel-avatar")), colorClasses(panel.lookup(".profile-banner")));
        assertEquals(1, colorClasses(panel.lookup(".profile-banner")).size());
    }

    @Test
    public void onlyYourOwnProfileCanBeEdited() {
        panel.showProfile(alice, false);
        assertFalse(isShown(".profile-panel-you"));
        assertFalse(editButton().isVisible());

        panel.showProfile(bob, true);
        assertTrue(isShown(".profile-panel-you"));
        editButton().fire();
        assertEquals(1, editsOpened);
    }

    @Test
    public void followsChangesToTheShownProfile() {
        panel.showProfile(alice, false);

        alice.setName("Alice A");
        alice.addTitle("TA");

        assertEquals("Alice A", ((Label) panel.lookup(".profile-panel-name")).getText());
        assertEquals(List.of("TA"), titles());
    }

    @Test
    public void stopsFollowingTheOldProfileWhenSwitchingOrClosing() {
        panel.showProfile(alice, false);
        panel.showProfile(bob, false);

        alice.setName("Changed");
        assertEquals("Bob", ((Label) panel.lookup(".profile-panel-name")).getText());

        panel.closeProfile();
        bob.setName("Also changed");
        assertNull(panel.shownProfile());
        assertFalse(panel.isOpen());
    }

    @Test
    public void theCloseButtonClosesThePanel() {
        panel.showProfile(alice, false);

        ((Button) panel.lookup(".profile-panel-close")).fire();

        assertFalse(panel.isOpen());
    }

    private List<String> titles() {
        return ((FlowPane) panel.lookup(".profile-panel-titles")).getChildren().stream()
                .map(node -> ((Label) node).getText())
                .toList();
    }

    private boolean isShown(String selector) {
        Node node = panel.lookup(selector);
        return node.isVisible() && node.isManaged();
    }

    private Button editButton() {
        return (Button) panel.lookup(".primary");
    }

    private static List<String> colorClasses(Node node) {
        return node.getStyleClass().stream().filter(c -> c.startsWith("avatar-color-")).toList();
    }

    @Test
    public void messageIsOnlyShownWhenTheyCanBeMessaged() {
        panel.showProfile(alice, false, true);
        assertTrue(panel.lookup(".profile-panel-message").isVisible());

        panel.showProfile(bob, false, false);
        assertFalse(panel.lookup(".profile-panel-message").isVisible());

        panel.showProfile(alice, false);
        assertFalse(panel.lookup(".profile-panel-message").isVisible());
    }

    @Test
    public void messageReportsTheShownProfile() {
        List<Profile> messaged = new ArrayList<>();
        panel.setOnMessage(messaged::add);
        panel.showProfile(bob, false, true);

        ((Button) panel.lookup(".profile-panel-message")).fire();

        assertEquals(List.of(bob), messaged);
    }
}
