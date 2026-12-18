package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.AccountDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.userView.UserSearchDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.userView.UserSearchResult;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

public class UserSearchControllerTest {
    private final Workspace chalmers = new Workspace("c", "Chalmers");
    private final Workspace course = new Workspace("t", "TDA367");
    private final Account john = new MainAccount("1", "John Doe");
    private final Account alice = new MainAccount("2", "Alice Andersson", "alice@example.com");
    private final Account erik = new MainAccount("3", "Erik Berg");
    // Bob is only in TDA367, not in Chalmers, which is John's active workspace (the first he joined).
    private final Account bob = new MainAccount("4", "Bob Berg");
    private final FakeDisplay display = new FakeDisplay();
    private final List<Profile> opened = new ArrayList<>();
    private final List<Account> messaged = new ArrayList<>();
    private final Model model;

    // Alice is in both workspaces with John, Bob only in TDA367, and Erik in none of John's.
    public UserSearchControllerTest() {
        john.addWorkspace(chalmers);
        john.addWorkspace(course);
        alice.addWorkspace(course);
        alice.addWorkspace(chalmers);
        bob.addWorkspace(course);
        AccountDirectory directory = new AccountDirectory();
        for (Account account : List.of(john, erik, bob, alice)) {
            directory.addAccount(account);
        }
        model = new Model(john, directory);
        new UserSearchController(model, display, opened::add, messaged::add);
    }

    private List<String> names() {
        return display.results.stream().map(UserSearchResult::name).toList();
    }

    // --- in a workspace ---

    @Test
    public void aMatchShowsTheNameAndTheSharedWorkspaces() {
        display.onSearch.accept("alice");

        assertEquals(List.of(new UserSearchResult("2", "Alice Andersson", List.of("Chalmers", "TDA367"))),
                display.results);
    }

    @Test
    public void inAWorkspaceOnlyItsMembersAreFound() {
        display.onSearch.accept("e");

        // Not Erik (no shared workspace) or Bob (only in TDA367).
        assertEquals(List.of("Alice Andersson"), names());
    }

    @Test
    public void noMatchShowsNoResults() {
        display.onSearch.accept("nobody");

        assertEquals(List.of(), display.results);
        assertFalse(display.showsHint);
    }

    @Test
    public void youAreNeverInYourOwnResults() {
        display.onSearch.accept("john");

        assertEquals(List.of(), display.results);
    }

    @Test
    public void anEmptyQueryShowsTheHintAndNotEveryone() {
        display.onSearch.accept("alice");

        display.onSearch.accept("  ");

        assertTrue(display.showsHint);
        assertNull(display.results);
    }

    @Test
    public void inAWorkspaceClickingSomeoneOpensTheirProfileThereAndClosesTheSearch() {
        display.onSearch.accept("alice");

        display.onOpen.accept("2");

        assertEquals(List.of(alice.getProfile(chalmers)), opened);
        assertTrue(messaged.isEmpty());
        assertTrue(display.closed);
    }

    // --- in the direct messages ---

    @Test
    public void inTheDirectMessagesEveryoneIsFoundThoseYouShareAWorkspaceWithFirst() {
        model.showDirectMessages();

        display.onSearch.accept("e");

        // The directory's order is Erik, Bob, Alice. Erik shares no workspace, so he comes last.
        assertEquals(List.of("Bob Berg", "Alice Andersson", "Erik Berg"), names());
        assertEquals(List.of(), display.results.getLast().sharedWorkspaces());
    }

    @Test
    public void inTheDirectMessagesClickingSomeoneOpensYourDirectMessagesWithThem() {
        model.showDirectMessages();
        display.onSearch.accept("erik");

        display.onOpen.accept("3");

        assertEquals(List.of(erik), messaged);
        assertTrue(opened.isEmpty());
        assertTrue(display.closed);
    }

    private static class FakeDisplay implements UserSearchDisplay {
        List<UserSearchResult> results;
        boolean showsHint;
        Consumer<String> onSearch;
        Consumer<String> onOpen;
        boolean closed;

        @Override
        public void showResults(List<UserSearchResult> results) {
            this.results = results;
            showsHint = false;
        }

        @Override
        public void showHint() {
            results = null;
            showsHint = true;
        }

        @Override
        public void setOnSearch(Consumer<String> handler) {
            onSearch = handler;
        }

        @Override
        public void setOnOpenPerson(Consumer<String> handler) {
            onOpen = handler;
        }

        @Override
        public void close() {
            closed = true;
        }
    }
}
