package cse.chalmers.grou05.studentcommunicationapp.view.profileView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// The view is never shown, so no window is opened. The buttons are pressed with fire().
// JavaFX still has to be started once, otherwise the controls can't be created.
public class ProfileSettingsViewTest {
    @BeforeAll
    static void startJavaFx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException alreadyStarted) {
            // Another test class has already started it, that's fine.
        }
    }

    private final ProfileSettingsView view = new ProfileSettingsView();
    private final Profile profile = new Profile("p", "Alice");
    private final MainAccount account = new MainAccount("1", "Alice");
    private ProfileSettingsForm sent;

    public ProfileSettingsViewTest() {
        profile.addTitle("Student");
        view.showProfile(profile);
        view.showAccount(account);
        view.setOnSave(form -> sent = form);
    }

    @Test
    public void addingAndRemovingTitlesDoesNotChangeTheProfile() {
        titleField().setText("Teacher");
        button("Add").fire();
        titleList().getSelectionModel().select("Student");
        button("Remove selected").fire();

        assertEquals(List.of("Teacher"), titleList().getItems());
        assertEquals(List.of("Student"), profile.getTitles());
        assertNull(sent);
    }

    @Test
    public void saveSendsAllValuesInOneForm() {
        textField(0).setText("Bob");
        textField(1).setText("bob@example.com");
        titleField().setText("Teacher");
        button("Add").fire();

        button("Save").fire();

        assertEquals(new ProfileSettingsForm("Bob", "bob@example.com", List.of("Student", "Teacher")), sent);
    }

    @Test
    public void showProfileThrowsAwayUnsavedEdits() {
        textField(0).setText("Bob");
        titleField().setText("Half written");
        titleList().getItems().clear();

        view.showProfile(profile);

        assertEquals("Alice", textField(0).getText());
        assertEquals(List.of("Student"), titleList().getItems());
        assertEquals("", titleField().getText());
    }

    @Test
    public void emptyTitleIsNotAdded() {
        titleField().setText("   ");
        button("Add").fire();

        assertEquals(List.of("Student"), titleList().getItems());
    }

    // The text fields in the order they are shown: display name, email, new title.
    private TextField textField(int index) {
        return (TextField) view.lookupAll(".text-field").toArray(new Node[0])[index];
    }

    private TextField titleField() {
        return textField(2);
    }

    @SuppressWarnings("unchecked")
    private ListView<String> titleList() {
        return (ListView<String>) view.lookup(".list-view");
    }

    private Button button(String text) {
        for (Node node : view.lookupAll(".button")) {
            if (((Button) node).getText().equals(text)) {
                return (Button) node;
            }
        }
        throw new AssertionError("No button " + text);
    }
}
