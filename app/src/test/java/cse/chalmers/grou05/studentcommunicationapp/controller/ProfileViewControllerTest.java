package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ProfileOpenDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.profileView.ProfileDisplay;
import org.junit.jupiter.api.Test;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

public class ProfileViewControllerTest {
    private final Account account = new MainAccount("1", "Account");
    private final Account other = new MainAccount("2", "Other");
    private final Workspace workspace = new Workspace("w", "Workspace");
    private final FakeChat chat = new FakeChat();
    private final FakeProfileDisplay display = new FakeProfileDisplay();
    private final ProfileViewController controller;

    public ProfileViewControllerTest() {
        account.addWorkspace(workspace);
        other.addWorkspace(workspace);
        controller = new ProfileViewController(new Model(account), chat, display);
    }

    @Test
    public void clickingSomeoneShowsTheirProfile() {
        Profile theirs = other.getProfile(workspace);

        chat.onOpen.accept(theirs);

        assertSame(theirs, display.shown);
        assertFalse(display.isOwn);
    }

    @Test
    public void clickingYourselfShowsYourOwnProfile() {
        Profile mine = account.getProfile(workspace);

        chat.onOpen.accept(mine);

        assertSame(mine, display.shown);
        assertTrue(display.isOwn);
    }

    @Test
    public void changingWorkspaceClosesTheProfile() {
        chat.onOpen.accept(other.getProfile(workspace));

        controller.updateWorkspaceChoice(new Workspace("x", "Other workspace"));

        assertNull(display.shown);
    }

    private static class FakeChat implements ProfileOpenDisplay {
        Consumer<Profile> onOpen;

        @Override
        public void setOnOpenProfile(Consumer<Profile> handler) {
            onOpen = handler;
        }
    }

    private static class FakeProfileDisplay implements ProfileDisplay {
        Profile shown;
        boolean isOwn;
        boolean canMessage;

        @Override
        public void showProfile(Profile profile, boolean isOwnProfile, boolean canMessage) {
            shown = profile;
            isOwn = isOwnProfile;
            this.canMessage = canMessage;
        }

        @Override
        public void closeProfile() {
            shown = null;
        }
    }
}
