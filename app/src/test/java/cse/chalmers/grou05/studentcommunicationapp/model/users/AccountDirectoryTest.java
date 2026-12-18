package cse.chalmers.grou05.studentcommunicationapp.model.users;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AccountDirectoryTest {
    private HandlesAccounts directory;
    private Account john;
    private Account alice;
    private Account omar;

    @BeforeEach
    void setUp() {
        directory = new AccountDirectory();
        john = new MainAccount("1", "John Doe", "john.doe@student.chalmers.se");
        alice = new MainAccount("2", "Alice Andersson", "alice.andersson@student.chalmers.se");
        omar = new MainAccount("3", "Omar Lindqvist", "omar@example.com");
        directory.addAccount(john);
        directory.addAccount(alice);
        directory.addAccount(omar);
    }

    // --- storing ---

    @Test
    void accountIsFoundById() {
        assertTrue(directory.containsAccount("2"));
        assertSame(alice, directory.getAccount("2"));
        assertFalse(directory.containsAccount("unknown"));
    }

    @Test
    void accountsAreListedInTheOrderTheyWereAdded() {
        assertEquals(List.of(john, alice, omar), directory.getAccounts());
    }

    @Test
    void theListCanNotBeChanged() {
        assertThrows(UnsupportedOperationException.class, () -> directory.getAccounts().add(alice));
    }

    @Test
    void unknownIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> directory.getAccount("unknown"));
    }

    @Test
    void anIdCanOnlyBeUsedOnce() {
        Account sameId = new MainAccount("2", "Someone Else");

        assertThrows(IllegalArgumentException.class, () -> directory.addAccount(sameId));
        assertSame(alice, directory.getAccount("2"));
    }

    @Test
    void nullAccountThrows() {
        assertThrows(NullPointerException.class, () -> directory.addAccount(null));
    }

    // --- searching ---

    @Test
    void searchFindsPartOfTheNameIgnoringCaseAndSpaces() {
        assertEquals(List.of(alice), directory.searchAccounts("  ANDERS ", john));
        assertEquals(List.of(omar), directory.searchAccounts("lindq", john));
        assertTrue(directory.searchAccounts("nobody", john).isEmpty());
    }

    @Test
    void searchFindsPartOfTheEmail() {
        assertEquals(List.of(omar), directory.searchAccounts("example.com", john));
        assertEquals(List.of(alice), directory.searchAccounts("@student.chalmers", john));
    }

    @Test
    void theSearcherIsNeverInTheirOwnResults() {
        assertEquals(List.of(alice), directory.searchAccounts("chalmers", john));
        assertEquals(List.of(john), directory.searchAccounts("john", alice));
        assertTrue(directory.searchAccounts("john", john).isEmpty());
    }

    // The searcher is compared by id, so another object for the same account is left out too.
    @Test
    void aCopyOfTheSearcherIsLeftOutToo() {
        Account copyOfJohn = new MainAccount("1", "John Doe");

        assertTrue(directory.searchAccounts("john", copyOfJohn).isEmpty());
    }

    @Test
    void emptySearchReturnsEveryoneElse() {
        assertEquals(List.of(alice, omar), directory.searchAccounts("", john));
        assertEquals(List.of(alice, omar), directory.searchAccounts("   ", john));
    }

    @Test
    void withoutASearcherEveryoneCanBeFound() {
        assertEquals(List.of(john, alice, omar), directory.searchAccounts("", null));
    }

    @Test
    void anAccountWithoutEmailIsFoundByName() {
        Account noEmail = new MainAccount("4", "Erik Berg");
        directory.addAccount(noEmail);

        assertEquals(List.of(noEmail), directory.searchAccounts("erik", john));
        assertTrue(directory.searchAccounts("@", john).stream().noneMatch(a -> a == noEmail));
    }

    @Test
    void searchUsesTheCurrentEmail() {
        omar.setEmail("omar.lindqvist@student.chalmers.se");

        assertTrue(directory.searchAccounts("example.com", john).isEmpty());
        assertEquals(List.of(omar), directory.searchAccounts("omar.lindqvist@", john));
    }

    @Test
    void searchWithNullQueryThrows() {
        assertThrows(NullPointerException.class, () -> directory.searchAccounts(null, john));
    }

    @Test
    public void theAccountOfAProfileIsFound() {
        AccountDirectory directory = new AccountDirectory();
        Account mio = new MainAccount("9", "Mio");
        Workspace workspace = new Workspace("w", "W");
        mio.addWorkspace(workspace);
        directory.addAccount(mio);

        assertEquals(Optional.of(mio), directory.getAccountOf(mio.getProfile(workspace)));
        assertEquals(Optional.of(mio), directory.getAccountOf(mio.getAccountProfile()));
        assertTrue(directory.getAccountOf(new Profile("x", "Someone")).isEmpty());
    }
}
