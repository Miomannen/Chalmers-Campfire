package cse.chalmers.grou05.studentcommunicationapp.controller;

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
    private final Account account = new MainAccount("1", "Account");
    private final Workspace first = new Workspace("a", "A");
    private final Workspace second = new Workspace("b", "B");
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
        Workspace added = new Workspace("c", "C");

        model.addWorkspace(added);

        assertEquals(List.of(first, second, added), list.workspaces);
    }

    @Test
    public void movingKeepsActiveWorkspaceAndChannel() {
        Channel channel = new Channel("c", "Channel", true);
        first.addChannel(channel);
        first.joinChannel(account.getProfile(first), channel);
        model.selectChannel(channel);

        list.onMove.accept(first, 1);

        assertSame(first, model.getActiveWorkspace());
        assertSame(channel, model.getActiveChannel());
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
