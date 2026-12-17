package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.TestWorkspace;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.sidebarView.WorkspaceSummaryDisplay;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WorkspaceControllerTest {
    private final Account account = new MainAccount("Account");
    private final Workspace first;
    private final Workspace second;
    private final FakeChannelList channelList = new FakeChannelList();
    private final FakeSummary summary = new FakeSummary();
    private final Model model;
    private final WorkspaceController controller;

    public WorkspaceControllerTest() {
        first = joinedWorkspace("a");
        second = joinedWorkspace("b");
        model = new Model(account);
        model.selectWorkspace(first);
        controller = new WorkspaceController(model, channelList, summary);
    }

    @Test
    public void choosingWorkspaceSelectsItAndShowsItsChannels() {
        controller.updateWorkspaceChoice(second);

        assertSame(second, model.getActiveWorkspace());
        assertEquals(second.getAllChannels(), channelList.channels);
        assertNull(channelList.selected);
    }

    @Test
    public void choosingWorkspaceShowsItsNameAndYourProfileInIt() {
        controller.updateWorkspaceChoice(second);

        assertEquals(second.getName(), summary.workspaceName);
        assertSame(account.getProfile(second), summary.profile);
    }

    @Test
    public void switchingBackSelectsTheLastChannel() {
        Channel last = first.getAllChannels().get(1);
        model.selectChannel(last);

        controller.updateWorkspaceChoice(second);
        controller.updateWorkspaceChoice(first);

        assertSame(last, channelList.selected);
    }

    @Test
    public void lastChannelIsForgottenWhenAccessIsGone() {
        Channel last = first.getAllChannels().get(1);
        model.selectChannel(last);
        controller.updateWorkspaceChoice(second);
        first.revokeAccess(account.getProfile(first), last);

        controller.updateWorkspaceChoice(first);

        assertNull(channelList.selected);
        assertFalse(channelList.channels.contains(last));
    }

    @Test
    public void noChoiceChangesNothing() {
        controller.updateWorkspaceChoice(null);

        assertSame(first, model.getActiveWorkspace());
        assertNull(channelList.channels);
        assertNull(summary.workspaceName);
    }

    private Workspace joinedWorkspace(String id) {
        TestWorkspace workspace = new TestWorkspace("Workspace " + id);
        account.addWorkspace(workspace);
        for (int i = 0; i < 2; i++) {
            Channel channel = new Channel("Channel " + i, true);
            workspace.addChannel(channel);
            workspace.joinChannel(account.getProfile(workspace), channel);
        }
        return workspace;
    }

    private static class FakeChannelList implements ChannelListDisplay {
        List<Channel> channels;
        Channel selected;

        @Override
        public void showChannels(List<Channel> channels, Channel selected) {
            this.channels = channels;
            this.selected = selected;
        }
    }

    private static class FakeSummary implements WorkspaceSummaryDisplay {
        String workspaceName;
        Profile profile;

        @Override
        public void showWorkspace(String workspaceName, Profile profile) {
            this.workspaceName = workspaceName;
            this.profile = profile;
        }
    }
}
