package cse.chalmers.grou05.studentcommunicationapp.model.users;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import java.util.List;
import java.util.NoSuchElementException;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MainAccountTest {

    @Test
    void emailIsEmptyByDefault() {
        MainAccount account = new MainAccount("Alice");

        assertEquals("", account.getEmail());
    }

    @Test
    void setEmailChangesEmail() {
        MainAccount account = new MainAccount("1", "Alice", "alice@student.chalmers.se");

        account.setEmail("alice@example.com");

        assertEquals("alice@example.com", account.getEmail());
    }

    @Test
    void emailIsStripped() {
        MainAccount account = new MainAccount("Alice");

        account.setEmail(" alice@example.com ");

        assertEquals("alice@example.com", account.getEmail());
    }

    @Test
    void checkEmailDoesNotChangeTheEmail() {
        MainAccount account = new MainAccount("1", "Alice", "alice@example.com");

        assertEquals("bob@example.com", account.checkEmail(" bob@example.com"));
        assertThrows(IllegalArgumentException.class, () -> account.checkEmail("not an email"));
        assertEquals("alice@example.com", account.getEmail());
    }

    @Test
    void invalidEmailThrowsAndKeepsOldEmail() {
        MainAccount account = new MainAccount("1", "Alice", "alice@example.com");

        assertThrows(IllegalArgumentException.class, () -> account.setEmail("not an email"));
        assertThrows(IllegalArgumentException.class, () -> account.setEmail("alice@nodot"));
        assertEquals("alice@example.com", account.getEmail());
    }

    private final Workspace a = new Workspace("A");
    private final Workspace b = new Workspace("B");
    private final Workspace c = new Workspace("C");

    private MainAccount accountInThreeWorkspaces() {
        MainAccount account = new MainAccount("Alice");
        account.addWorkspace(a);
        account.addWorkspace(b);
        account.addWorkspace(c);
        return account;
    }

    private void assertOrder(MainAccount account, Workspace... expected) {
        assertEquals(List.of(expected), List.copyOf(account.getAllWorkspaces().keySet()));
    }

    @Test
    void workspacesAreInJoinOrder() {
        MainAccount account = new MainAccount("Alice");
        Workspace[] joined = new Workspace[20];
        for (int i = 0; i < joined.length; i++) {
            joined[i] = new Workspace("Workspace " + i);
            account.addWorkspace(joined[i]);
        }

        assertOrder(account, joined);
    }

    @Test
    void workspaceCanBeMovedUpAndDown() {
        MainAccount account = accountInThreeWorkspaces();

        account.moveWorkspace(c, 0);
        assertOrder(account, c, a, b);

        account.moveWorkspace(c, 2);
        assertOrder(account, a, b, c);

        account.moveWorkspace(a, 1);
        assertOrder(account, b, a, c);
    }

    @Test
    void movingKeepsTheProfile() {
        MainAccount account = accountInThreeWorkspaces();
        Profile profile = account.getProfile(c);

        account.moveWorkspace(c, 0);

        assertSame(profile, account.getProfile(c));
    }

    @Test
    void newWorkspaceIsLastAfterMove() {
        MainAccount account = accountInThreeWorkspaces();
        Workspace d = new Workspace("D");

        account.moveWorkspace(c, 0);
        account.addWorkspace(d);

        assertOrder(account, c, a, b, d);
    }

    @Test
    void invalidMoveThrowsAndKeepsOrder() {
        MainAccount account = accountInThreeWorkspaces();

        assertThrows(IllegalArgumentException.class, () -> account.moveWorkspace(new Workspace("X"), 0));
        assertThrows(IndexOutOfBoundsException.class, () -> account.moveWorkspace(a, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> account.moveWorkspace(a, 3));
        assertOrder(account, a, b, c);
    }

    @Test
    void workspacesCanNotBeChangedFromOutside() {
        MainAccount account = accountInThreeWorkspaces();

        assertThrows(UnsupportedOperationException.class, () -> account.getAllWorkspaces().clear());
    }

    @Test
    void movingToTheSameIndexKeepsOrder() {
        MainAccount account = accountInThreeWorkspaces();

        account.moveWorkspace(a, 0);
        account.moveWorkspace(b, 1);
        account.moveWorkspace(c, 2);

        assertOrder(account, a, b, c);
    }

    @Test
    void addingWorkspaceAddsTheProfileToBoth() {
        MainAccount account = new MainAccount("Alice");

        account.addWorkspace(a);

        assertOrder(account, a);
        assertTrue(a.containsProfile(account.getProfile(a).getId()));
    }

    @Test
    void removingWorkspaceRemovesTheProfileFromBoth() {
        MainAccount account = accountInThreeWorkspaces();
        Profile profile = account.getProfile(b);

        account.removeWorkspace(b);

        assertOrder(account, a, c);
        assertFalse(b.containsProfile(profile.getId()));
    }

    @Test
    void addingTwiceThrowsAndKeepsState() {
        MainAccount account = accountInThreeWorkspaces();
        Profile profile = account.getProfile(a);

        assertThrows(IllegalArgumentException.class, () -> account.addWorkspace(a));

        assertOrder(account, a, b, c);
        assertSame(profile, account.getProfile(a));
        assertTrue(a.containsProfile(profile.getId()));
    }

    @Test
    void removingTwiceThrowsAndKeepsState() {
        MainAccount account = accountInThreeWorkspaces();
        account.removeWorkspace(b);

        assertThrows(IllegalArgumentException.class, () -> account.removeWorkspace(b));

        assertOrder(account, a, c);
    }

    @Test
    void hasWorkspaceChecksTheId() {
        MainAccount account = accountInThreeWorkspaces();

        assertTrue(account.hasWorkspace(a.getId()));
        assertFalse(account.hasWorkspace("x"));
    }

    @Test
    void getProfileThrowsWhenNotMember() {
        MainAccount account = accountInThreeWorkspaces();

        assertThrows(NoSuchElementException.class, () -> account.getProfile(new Workspace("X")));
    }


    // --- the account profile, outside the workspaces ---

    @Test
    public void theAccountProfileHasTheAccountsNameAndIsAlwaysTheSame() {
        Account account = new MainAccount("9", "Mio Falk");

        assertEquals("Mio Falk", account.getAccountProfile().getName());
        assertSame(account.getAccountProfile(), account.getAccountProfile());
    }

    @Test
    public void anAccountOwnsItsWorkspaceProfilesAndItsAccountProfile() {
        Account account = new MainAccount("9", "Mio");
        Workspace workspace = new Workspace("w", "W");
        account.addWorkspace(workspace);

        assertTrue(account.ownsProfile(account.getProfile(workspace)));
        assertTrue(account.ownsProfile(account.getAccountProfile()));
        assertFalse(account.ownsProfile(new Profile("x", "Someone")));
        assertFalse(account.ownsProfile(null));
    }
}
