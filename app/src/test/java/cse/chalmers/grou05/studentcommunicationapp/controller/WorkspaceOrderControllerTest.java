package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.TestWorkspace;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceListDisplay;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.*;

public class WorkspaceOrderControllerTest {
    private final Account account = new MainAccount("Account");
    private final TestWorkspace first = new TestWorkspace("A");
    private final TestWorkspace second = new TestWorkspace("B");
    private final FakeWorkspaceList list = new FakeWorkspaceList();
    private final Model model;

    public WorkspaceOrderControllerTest() {
        account.addWorkspace(first);
        account.addWorkspace(second);
        model = new Model(account);
        new WorkspaceOrderController(model, list);
    }

    @Test
    public void firstJoinedWorkspaceIsActiveAtStart() {
        assertSame(first, model.getActiveWorkspace());
    }

    @Test
    public void movingUpdatesModelAndList() {
        list.onMove.accept(second, 0);

        assertEquals(List.of(second, first), model.getWorkspaces());
        assertEquals(List.of(second, first), list.workspaces);
    }

    @Test
    public void newWorkspaceIsShownLast() {
        Workspace added = new Workspace("C");
        model.addWorkspaceToWorkspaces(added);
        model.addWorkspace(added);

        assertEquals(List.of(first, second, added), list.workspaces);
    }

    @Test
    public void movingKeepsActiveWorkspaceAndChannel() {
        Channel channel = new Channel("Channel", true);
        first.addChannel(channel);
        first.joinChannel(account.getProfile(first), channel);
        model.selectChannel(channel);

        list.onMove.accept(first, 1);

        assertSame(first, model.getActiveWorkspace());
        assertSame(channel, model.getActiveChannel());
    }

    // The rail's list leaves out the pinned workspace, so its index 0 is the model's index 1.
    @Test
    public void withAPinnedWorkspaceTheListsIndexIsCountedAfterIt() {
        TestWorkspace third = new TestWorkspace("C");
        account.addWorkspace(third);
        model.setPinnedWorkspace(first);

        list.onMove.accept(third, 0);

        assertEquals(List.of(first, third, second), model.getWorkspaces());
    }

    private static class FakeWorkspaceList implements WorkspaceListDisplay {
        List<Workspace> workspaces;
        BiConsumer<Workspace, Integer> onMove;

        @Override
        public void showWorkspaces(List<Workspace> workspaces) {
            this.workspaces = workspaces;
        }

        @Override
        public void setOnMoveWorkspace(BiConsumer<Workspace, Integer> handler) {
            this.onMove = handler;
        }
    }
}
