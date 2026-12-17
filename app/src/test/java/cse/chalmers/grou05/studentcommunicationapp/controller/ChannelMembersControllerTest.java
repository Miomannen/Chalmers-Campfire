package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.WorkspaceWithAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.memberView.ChannelMemberRow;
import cse.chalmers.grou05.studentcommunicationapp.view.memberView.ChannelMembersDisplay;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

public class ChannelMembersControllerTest {
    private final ChannelAccess access = new ChannelAccess();
    private final Workspace workspace = WorkspaceWithAccess.create("w1", "Chalmers", access);
    private final Workspace other = new Workspace("w2", "CHARM");
    private final Account me = new MainAccount("1", "Mio");
    private final Account bertil = new MainAccount("2", "Bertil");
    private final Account anna = new MainAccount("3", "Anna");
    private final Channel general = new Channel("c1", "general", true);
    private final Channel games = new Channel("c2", "games", true);
    private final FakeMembers display = new FakeMembers();
    private final List<Profile> opened = new ArrayList<>();
    private final Model model;

    // Everyone is in general, where Bertil is admin. Only you are in games.
    public ChannelMembersControllerTest() {
        workspace.addChannel(general);
        workspace.addChannel(games);
        other.addChannel(new Channel("c3", "info", true));
        for (Account account : List.of(me, bertil, anna)) {
            account.addWorkspace(workspace);
            workspace.joinChannel(profile(account), general);
        }
        me.addWorkspace(other);
        workspace.joinChannel(profile(me), games);
        access.addFirstAdmin(profile(bertil), general);
        profile(anna).setTitles(List.of("TA"));

        model = new Model(me);
        new ChannelMembersController(model, display, opened::add);
    }

    private Profile profile(Account account) {
        return account.getProfile(workspace);
    }

    @Test
    public void noOpenChannelShowsNoMembers() {
        assertEquals(List.of(), display.members);
    }

    @Test
    public void openingAChannelShowsItsMembersAdminsFirstThenByName() {
        model.selectChannel(general);

        assertEquals(List.of(
                row(bertil, true), row(anna, false), row(me, false)), display.members);
        assertEquals(List.of("TA"), display.members.get(1).titles());
    }

    @Test
    public void switchingChannelShowsTheNewMembers() {
        model.selectChannel(general);

        model.selectChannel(games);

        assertEquals(List.of(row(me, false)), display.members);
    }

    @Test
    public void switchingWorkspaceShowsNoMembersUntilAChannelIsOpened() {
        model.selectChannel(general);

        model.selectWorkspace(other);

        assertEquals(List.of(), display.members);
    }

    @Test
    public void leavingTheOpenChannelShowsNoMembers() {
        model.selectChannel(games);

        model.leaveChannel(games);

        assertEquals(List.of(), display.members);
    }

    @Test
    public void changingYourNameAndTitlesUpdatesTheList() {
        model.selectChannel(games);

        model.saveProfileSettings("Mio F", "", List.of("Student"));

        assertEquals(List.of(new ChannelMemberRow(profile(me).getId(), "Mio F", List.of("Student"), false)), display.members);
    }

    @Test
    public void clickingAMemberOpensTheirProfile() {
        model.selectChannel(general);

        display.onOpen.accept(profile(anna).getId());

        assertEquals(List.of(profile(anna)), opened);
    }

    // E.g. a click on a row from a channel that is no longer open.
    @Test
    public void clickingSomeoneNotShownDoesNothing() {
        model.selectChannel(games);

        display.onOpen.accept(profile(anna).getId());

        assertTrue(opened.isEmpty());
    }

    private ChannelMemberRow row(Account account, boolean admin) {
        Profile profile = profile(account);
        return new ChannelMemberRow(profile.getId(), profile.getName(), profile.getTitles(), admin);
    }

    private static class FakeMembers implements ChannelMembersDisplay {
        List<ChannelMemberRow> members;
        Consumer<String> onOpen;

        @Override
        public void showMembers(List<ChannelMemberRow> members) {
            this.members = members;
        }

        @Override
        public void setOnOpenMember(Consumer<String> handler) {
            onOpen = handler;
        }
    }
}
