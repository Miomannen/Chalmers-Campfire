package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsForm;
import cse.chalmers.grou05.studentcommunicationapp.view.sidebarView.WorkspaceSummaryDisplay;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

// The rules for what is valid are tested in ModelTest, ProfileTest and MainAccountTest.
// These tests check that the controller passes the form on and updates the view correctly.
public class ProfileSettingsControllerTest {
    private final Account account = new MainAccount("Account");
    private final Workspace first = new Workspace("A");
    private final Workspace second = new Workspace("B");
    private final FakeSettings settings = new FakeSettings();
    // The profile shown in the sidebar, which has to follow saved changes.
    private Profile sidebarProfile;
    private final WorkspaceSummaryDisplay summary = (workspaceName, profile) -> sidebarProfile = profile;
    private final Model model;
    private final Profile firstProfile;
    private final Profile secondProfile;

    public ProfileSettingsControllerTest() {
        account.addWorkspace(first);
        account.addWorkspace(second);
        firstProfile = account.getProfile(first);
        secondProfile = account.getProfile(second);
        model = new Model(account);
        model.selectWorkspace(first);
        new ProfileSettingsController(model, settings, summary);
    }

    @Test
    public void saveAppliesAllFields() {
        firstProfile.addTitle("Student");

        save("New name", "a@example.com", List.of("Student", "Teacher"));

        assertEquals("New name", firstProfile.getName());
        assertEquals("a@example.com", account.getEmail());
        assertEquals(List.of("Student", "Teacher"), firstProfile.getTitles());
        assertNull(settings.error);
        assertTrue(settings.saved);
        assertSame(firstProfile, settings.profile);
        assertSame(account, settings.account);
        assertSame(firstProfile, sidebarProfile);
    }

    @Test
    public void invalidEmailSavesNothing() {
        firstProfile.addTitle("Student");

        save("New name", "not an email", List.of("Teacher"));

        assertNotNull(settings.error);
        assertFalse(settings.saved);
        assertNull(sidebarProfile);
        assertEquals("", account.getEmail());
        assertEquals("Account", firstProfile.getName());
        assertEquals(List.of("Student"), firstProfile.getTitles());
        // The view isn't refreshed, so the user's edits stay in the fields.
        assertNull(settings.profile);
        assertNull(settings.account);
    }

    @Test
    public void titlesOnlyChangeWhenSaved() {
        firstProfile.addTitle("Student");

        // Removing "Student" and adding "Teacher" in the view only changes the form, not the profile.
        // A rejected save (empty display name) must not apply the title changes either.
        save(" ", "", List.of("Teacher"));
        assertEquals(List.of("Student"), firstProfile.getTitles());

        save("Account", "", List.of("Teacher"));
        assertEquals(List.of("Teacher"), firstProfile.getTitles());
    }

    @Test
    public void onlyTheActiveWorkspaceProfileChanges() {
        firstProfile.addTitle("Student");
        secondProfile.addTitle("Student");
        model.selectWorkspace(second);

        save("New name", "", List.of("Teacher"));

        assertEquals("New name", secondProfile.getName());
        assertEquals(List.of("Teacher"), secondProfile.getTitles());
        assertEquals("Account", firstProfile.getName());
        assertEquals(List.of("Student"), firstProfile.getTitles());
        assertSame(secondProfile, settings.profile);
    }

    @Test
    public void emailIsTheSameInEveryWorkspace() {
        save("Account", "a@example.com", List.of());
        model.selectWorkspace(second);

        assertEquals("a@example.com", model.getActiveAccount().getEmail());
    }

    @Test
    public void openingShowsTheSavedSettingsWithoutOldMessages() {
        save("New name", "not an email", List.of());
        model.selectWorkspace(second);

        settings.onOpen.run();

        assertNull(settings.error);
        assertSame(secondProfile, settings.profile);
        assertSame(account, settings.account);
    }

    private void save(String displayName, String email, List<String> titles) {
        settings.onSave.accept(new ProfileSettingsForm(displayName, email, titles));
    }

    // --- in a direct message, which can be in another workspace than the active one ---

    @Test
    public void inADirectMessageTheSettingsShowAndSaveYourProfileInItsWorkspace() {
        Account other = new MainAccount("Other");
        other.addWorkspace(second);
        model.openDirectMessage(other, second);

        settings.onOpen.run();
        assertSame(secondProfile, settings.profile);

        save("Name in B", "", List.of());
        assertEquals("Name in B", secondProfile.getName());
        assertNotEquals("Name in B", firstProfile.getName());
    }

    private static class FakeSettings implements ProfileSettingsDisplay {
        Profile profile;
        Account account;
        String error;
        boolean saved;
        Consumer<ProfileSettingsForm> onSave;
        Runnable onOpen;

        @Override
        public void showProfile(Profile profile) { this.profile = profile; }

        @Override
        public void showAccount(Account account) { this.account = account; }

        @Override
        public void showError(String message) { this.error = message; }

        @Override
        public void showSaved() { this.saved = true; }

        @Override
        public void clearStatus() { this.error = null; }

        @Override
        public void setOnSave(Consumer<ProfileSettingsForm> handler) { this.onSave = handler; }

        @Override
        public void setOnOpen(Runnable handler) { this.onOpen = handler; }
    }
}
