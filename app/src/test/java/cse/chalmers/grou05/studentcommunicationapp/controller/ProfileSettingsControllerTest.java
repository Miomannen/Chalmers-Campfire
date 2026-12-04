package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileSettingsDisplay;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

public class ProfileSettingsControllerTest {
    private final Account account = new MainAccount("1", "Account");
    private final Workspace first = new Workspace("a", "A");
    private final Workspace second = new Workspace("b", "B");
    private final FakeSettings settings = new FakeSettings();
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
        new ProfileSettingsController(model, settings);
    }

    @Test
    public void displayNameOnlyChangesInTheActiveWorkspace() {
        model.selectWorkspace(second);

        settings.onSaveDisplayName.accept("New name");

        assertEquals("New name", secondProfile.getName());
        assertEquals("Account", firstProfile.getName());
        assertSame(secondProfile, settings.profile);
    }

    @Test
    public void titlesOnlyChangeInTheActiveWorkspace() {
        firstProfile.addTitle("Student");
        secondProfile.addTitle("Student");
        model.selectWorkspace(second);

        settings.onAddTitle.accept("Teacher");
        settings.onRemoveTitle.accept("Student");

        assertEquals(List.of("Teacher"), secondProfile.getTitles());
        assertEquals(List.of("Student"), firstProfile.getTitles());
    }

    @Test
    public void emailIsTheSameInEveryWorkspace() {
        settings.onSaveEmail.accept("a@example.com");
        model.selectWorkspace(second);

        assertEquals("a@example.com", model.getActiveAccount().getEmail());
    }

    @Test
    public void invalidEmailShowsError() {
        settings.onSaveEmail.accept("not an email");

        assertNotNull(settings.error);
        assertEquals("", account.getEmail());
    }

    private static class FakeSettings implements ProfileSettingsDisplay {
        Profile profile;
        String error;
        Consumer<String> onSaveDisplayName;
        Consumer<String> onSaveEmail;
        Consumer<String> onAddTitle;
        Consumer<String> onRemoveTitle;

        @Override
        public void showProfile(Profile profile) { this.profile = profile; }

        @Override
        public void showAccount(Account account) { }

        @Override
        public void showError(String message) { this.error = message; }

        @Override
        public void setOnSaveDisplayName(Consumer<String> handler) { this.onSaveDisplayName = handler; }

        @Override
        public void setOnSaveEmail(Consumer<String> handler) { this.onSaveEmail = handler; }

        @Override
        public void setOnAddTitle(Consumer<String> handler) { this.onAddTitle = handler; }

        @Override
        public void setOnRemoveTitle(Consumer<String> handler) { this.onRemoveTitle = handler; }
    }
}
