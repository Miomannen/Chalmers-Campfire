package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.TestWorkspace;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelLeaveDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelListDisplay;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

public class LeaveChannelControllerTest {
    private final Account account = new MainAccount("1", "Account");
    private final Account other = new MainAccount("2", "Other");
    private final TestWorkspace workspace = new TestWorkspace("w", "Workspace");
    private final Channel general = new Channel("g", "general", true);
    private final Channel secret = new Channel("s", "secret", false);
    private final FakeLeave display = new FakeLeave();
    private final FakeChannelList channelList = new FakeChannelList();
    private final Model model;

    // You are in both channels. Nobody else is in them unless a test invites the other account.
    public LeaveChannelControllerTest() {
        workspace.addChannel(general);
        workspace.addChannel(secret);
        account.addWorkspace(workspace);
        other.addWorkspace(workspace);
        workspace.joinChannel(me(), general);
        workspace.addProfileAccess(me(), secret);
        model = new Model(account);
        new LeaveChannelController(model, display, channelList);
    }

    @Test
    public void lastMemberOfPrivateChannelIsAskedFirstAndToldItIsDeleted() {
        display.onLeave.accept(secret);

        assertEquals("secret", display.askedAbout);
        assertTrue(display.deletesChannel);
        assertTrue(workspace.hasProfileAccess(me(), secret));
        assertNull(channelList.channels);
    }

    @Test
    public void cancellingKeepsYouInTheChannel() {
        display.onLeave.accept(secret);

        // The view never runs onConfirm when the user cancels.
        assertTrue(workspace.containsChannel(secret.getId()));
        assertTrue(model.getAccessibleChannels().contains(secret));
    }

    @Test
    public void confirmingLeavesAndDeletesTheChannel() {
        display.onLeave.accept(secret);

        display.onConfirm.run();

        assertFalse(workspace.containsChannel(secret.getId()));
        assertEquals(List.of(general), channelList.channels);
    }

    @Test
    public void leavingPublicChannelAsLastMemberIsNotAsked() {
        display.onLeave.accept(general);

        assertNull(display.askedAbout);
        assertFalse(workspace.hasProfileAccess(me(), general));
        assertTrue(workspace.containsChannel(general.getId()));
        assertEquals(List.of(secret), channelList.channels);
    }

    @Test
    public void leavingPrivateChannelWhereOthersRemainIsAskedButNotDeleted() {
        workspace.inviteToChannel(me(), other.getProfile(workspace), secret);

        display.onLeave.accept(secret);

        assertEquals("secret", display.askedAbout);
        assertFalse(display.deletesChannel);
        assertTrue(workspace.hasProfileAccess(me(), secret));
    }

    @Test
    public void confirmingLeavesPrivateChannelWhereOthersRemain() {
        workspace.inviteToChannel(me(), other.getProfile(workspace), secret);
        display.onLeave.accept(secret);

        display.onConfirm.run();

        assertFalse(workspace.hasProfileAccess(me(), secret));
        assertTrue(workspace.containsChannel(secret.getId()));
        assertEquals(List.of(general), channelList.channels);
    }

    @Test
    public void leavingTheOpenChannelClosesIt() {
        model.selectChannel(general);

        display.onLeave.accept(general);

        assertNull(model.getActiveChannel());
        assertNull(channelList.selected);
    }

    @Test
    public void leavingAnotherChannelKeepsTheOpenOne() {
        model.selectChannel(secret);

        display.onLeave.accept(general);

        assertSame(secret, model.getActiveChannel());
        assertSame(secret, channelList.selected);
    }

    private Profile me() {
        return account.getProfile(workspace);
    }

    private static class FakeLeave implements ChannelLeaveDisplay {
        Consumer<Channel> onLeave;
        String askedAbout;
        boolean deletesChannel;
        Runnable onConfirm;

        @Override
        public void setOnLeave(Consumer<Channel> handler) {
            onLeave = handler;
        }

        @Override
        public void confirmLeave(String channelName, boolean deletesChannel, Runnable onConfirm) {
            askedAbout = channelName;
            this.deletesChannel = deletesChannel;
            this.onConfirm = onConfirm;
        }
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

}
