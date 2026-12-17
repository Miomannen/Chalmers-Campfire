package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceLeaveDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceSelectDisplay;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

public class LeaveWorkspaceControllerTest {
    private final Account account = new MainAccount("1", "Account");
    private final Workspace chalmers = new Workspace("w1", "Chalmers");
    private final Workspace charm = new Workspace("w2", "CHARM");
    private final FakeLeave display = new FakeLeave();
    private final FakeRail rail = new FakeRail();
    private final Model model;

    // You are in Chalmers and CHARM, and Chalmers is active.
    public LeaveWorkspaceControllerTest() {
        account.addWorkspace(chalmers);
        account.addWorkspace(charm);
        model = new Model(account);
        new LeaveWorkspaceController(model, display, rail);
    }

    @Test
    public void leavingIsAskedFirstAndNamesTheWorkspace() {
        display.onLeave.accept(charm);

        assertEquals("CHARM", display.askedAbout);
        assertEquals(List.of(chalmers, charm), model.getWorkspaces());
    }

    @Test
    public void cancellingChangesNothing() {
        display.onLeave.accept(charm);

        // The view never runs onConfirm when the user cancels.
        assertEquals(List.of(chalmers, charm), model.getWorkspaces());
        assertNull(rail.selected);
    }

    @Test
    public void confirmingLeavesAndKeepsTheActiveWorkspace() {
        display.onLeave.accept(charm);

        display.onConfirm.run();

        assertEquals(List.of(chalmers), model.getWorkspaces());
        assertSame(chalmers, rail.selected);
    }

    @Test
    public void leavingTheActiveWorkspaceSelectsTheNextOne() {
        display.onLeave.accept(chalmers);

        display.onConfirm.run();

        assertSame(charm, model.getActiveWorkspace());
        assertSame(charm, rail.selected);
    }

    @Test
    public void leaveIsOnlyEnabledWhileThereIsMoreThanOneWorkspace() {
        assertTrue(display.leaveEnabled);

        display.onLeave.accept(charm);
        display.onConfirm.run();

        assertFalse(display.leaveEnabled);
    }

    @Test
    public void theLastWorkspaceIsNotAskedAbout() {
        display.onLeave.accept(charm);
        display.onConfirm.run();
        display.askedAbout = null;

        display.onLeave.accept(chalmers);

        assertNull(display.askedAbout);
        assertEquals(List.of(chalmers), model.getWorkspaces());
    }

    private static class FakeLeave implements WorkspaceLeaveDisplay {
        Consumer<Workspace> onLeave;
        boolean leaveEnabled;
        String askedAbout;
        Runnable onConfirm;

        @Override
        public void setOnLeave(Consumer<Workspace> handler) {
            onLeave = handler;
        }

        @Override
        public void setLeaveEnabled(boolean enabled) {
            leaveEnabled = enabled;
        }

        @Override
        public void confirmLeave(String workspaceName, Runnable onConfirm) {
            askedAbout = workspaceName;
            this.onConfirm = onConfirm;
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
