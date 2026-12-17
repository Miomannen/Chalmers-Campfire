package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.WorkspaceDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.AccountDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceSearchDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceSearchResult;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceSelectDisplay;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

public class WorkspaceSearchControllerTest {
    private final Account account = new MainAccount("1", "Account");
    private final Workspace chalmers = new Workspace("w1", "Chalmers");
    private final Workspace tda367 = new Workspace("w2", "TDA367 OOP Project");
    private final Workspace charm = new Workspace("w3", "CHARM");
    private final FakeSearch display = new FakeSearch();
    private final FakeRail rail = new FakeRail();
    private final Model model;

    // You are in Chalmers. TDA367 and CHARM can be joined.
    public WorkspaceSearchControllerTest() {
        WorkspaceDirectory workspaces = new WorkspaceDirectory(List.of(chalmers, tda367, charm));
        workspaces.joinWorkspace(account, chalmers);
        model = new Model(account, new AccountDirectory(), workspaces);
        new WorkspaceSearchController(model, display, rail);
    }

    @Test
    public void emptySearchShowsEveryWorkspaceAndWhichYouAreIn() {
        display.onSearch.accept("");

        assertEquals(List.of(
                new WorkspaceSearchResult("w1", "Chalmers", true),
                new WorkspaceSearchResult("w2", "TDA367 OOP Project", false),
                new WorkspaceSearchResult("w3", "CHARM", false)), display.results);
    }

    @Test
    public void searchShowsOnlyMatchingWorkspaces() {
        display.onSearch.accept("tda");

        assertEquals(List.of(new WorkspaceSearchResult("w2", "TDA367 OOP Project", false)), display.results);
    }

    @Test
    public void noMatchShowsAnEmptyList() {
        display.onSearch.accept("physics");

        assertEquals(List.of(), display.results);
    }

    @Test
    public void joiningAddsTheWorkspaceLastAndSelectsIt() {
        display.onSearch.accept("tda");

        display.onJoin.accept("w2");

        assertEquals(List.of(chalmers, tda367), model.getWorkspaces());
        assertSame(tda367, model.getActiveWorkspace());
        assertSame(tda367, rail.selected);
        assertTrue(display.closed);
    }

    @Test
    public void joiningAWorkspaceYouAreInOnlySelectsIt() {
        display.onSearch.accept("");

        display.onJoin.accept("w1");

        assertEquals(List.of(chalmers), model.getWorkspaces());
        assertSame(chalmers, rail.selected);
    }

    // E.g. a join from results that are no longer shown.
    @Test
    public void joiningAWorkspaceThatIsNotShownDoesNothing() {
        display.onSearch.accept("tda");

        display.onJoin.accept("w3");

        assertEquals(List.of(chalmers), model.getWorkspaces());
        assertNull(rail.selected);
        assertFalse(display.closed);
    }

    private static class FakeSearch implements WorkspaceSearchDisplay {
        List<WorkspaceSearchResult> results;
        Consumer<String> onSearch;
        Consumer<String> onJoin;
        boolean closed;

        @Override
        public void showResults(List<WorkspaceSearchResult> results) {
            this.results = results;
        }

        @Override
        public void setOnSearch(Consumer<String> handler) {
            onSearch = handler;
        }

        @Override
        public void setOnJoin(Consumer<String> handler) {
            onJoin = handler;
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    private static class FakeRail implements WorkspaceSelectDisplay {
        Workspace selected;

        @Override
        public void selectWorkspace(Workspace workspace) {
            selected = workspace;
        }
    }
}
