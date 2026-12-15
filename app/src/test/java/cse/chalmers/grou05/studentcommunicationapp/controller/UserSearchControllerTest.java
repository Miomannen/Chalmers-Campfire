package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.AccountDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.view.userView.UserSearchDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.userView.UserSearchResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

public class UserSearchControllerTest {
    private final Workspace chalmers = new Workspace("c", "Chalmers");
    private final Workspace course = new Workspace("t", "TDA367");
    private final Account john = new MainAccount("1", "John Doe");
    private final Account alice = new MainAccount("2", "Alice Andersson", "alice@example.com");
    private final Account erik = new MainAccount("3", "Erik Berg");
    private final FakeDisplay display = new FakeDisplay();

    public UserSearchControllerTest() {
        john.addWorkspace(chalmers);
        john.addWorkspace(course);
        alice.addWorkspace(course);
        alice.addWorkspace(chalmers);
        AccountDirectory directory = new AccountDirectory();
        directory.addAccount(john);
        directory.addAccount(alice);
        directory.addAccount(erik);
        new UserSearchController(new Model(john, directory), display);
    }

    @Test
    public void aMatchShowsTheNameAndTheSharedWorkspaces() {
        display.onSearch.accept("alice");

        assertEquals(List.of(new UserSearchResult("Alice Andersson", List.of("Chalmers", "TDA367"))),
                display.results);
    }

    @Test
    public void someoneYouShareNothingWithHasNoSharedWorkspaces() {
        display.onSearch.accept("erik");

        assertEquals(List.of(new UserSearchResult("Erik Berg", List.of())), display.results);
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

    private static class FakeDisplay implements UserSearchDisplay {
        List<UserSearchResult> results;
        boolean showsHint;
        Consumer<String> onSearch;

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
    }
}
