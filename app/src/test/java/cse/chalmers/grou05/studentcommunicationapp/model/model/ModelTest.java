package cse.chalmers.grou05.studentcommunicationapp.model.model;

import cse.chalmers.grou05.studentcommunicationapp.TestWorkspace;
import cse.chalmers.grou05.studentcommunicationapp.model.ChannelMembersListener;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.AccountDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ModelTest {
    Model model;
    Account account;
    List<TestWorkspace> workspaces = new ArrayList<>();
    TestWorkspace activeWorkspace;

    public ModelTest(){
        generateTestWorkspaces(3);
        createAccount();
        model = new Model(account);
    }



    @Test
    public void getActiveAccountReturnsAccount(){
        Account activeAccount = model.getActiveAccount();

        assertEquals(activeAccount.getId(), account.getId());
    }

    @Test
    public void selectingUnauthorizedWorkspaceThrowsError (){
        Workspace unauthorized = new Workspace("Un Authorized");

        assertThrows(IllegalArgumentException.class, () -> {
            model.selectWorkspace(unauthorized);
        });
    }

    @Test
    public void selectingUnauthorizedChannelThrowsError (){
        Account inviter = new MainAccount("Inviter");
        inviter.addWorkspace(model.getActiveWorkspace());
        Channel c = model.getActiveWorkspace().createChannel(
                inviter.getProfile(model.getActiveWorkspace()), "test", false);

        assertThrows(IllegalArgumentException.class, () -> {
            model.selectChannel(c);
        });
    }

    @Test
    public void selectingNewWorkspaceChangesActiveChannelToNull() throws IllegalArgumentException {
        try {
            model.selectWorkspace((new ArrayList<Workspace>(account.getAllWorkspaces().keySet())).get(0));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(e);
        }
        model.getActiveWorkspace().joinChannel(account.getProfile(model.getActiveWorkspace()),model.getChannels().getFirst());
        model.selectChannel(model.getChannels().getFirst());
        try {
            model.selectWorkspace((new ArrayList<Workspace>(account.getAllWorkspaces().keySet())).get(1));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(e);
        }

        assertNull(model.getActiveChannel());
    }

    @Test
    public void canSelectJoinedChannel(){
        Channel c =model.getActiveWorkspace().createChannel(
                account.getProfile(model.getActiveWorkspace()), "test", true);

        model.joinChannel(c);
        model.selectChannel(c);

        assertNotNull(model.getActiveChannel());
    }

    @Test
    public void canSelectPrivateChannelIfHasAccess(){
        Account inviter = new MainAccount("Inviter");
        inviter.addWorkspace(model.getActiveWorkspace());
        Channel c = model.getActiveWorkspace().createChannel(
                inviter.getProfile(model.getActiveWorkspace()), "test", false);


        model.getActiveWorkspace().inviteToChannel(inviter.getProfile(
                model.getActiveWorkspace()),
                account.getProfile(model.getActiveWorkspace()),
                c
        );
        model.selectChannel(c);

        assertNotNull(model.getActiveChannel());
    }

    @Test
    public void canNotSelectPublicChannelNotJoined(){
        Account inviter = new MainAccount("Inviter");
        inviter.addWorkspace(model.getActiveWorkspace());
        Channel c = model.getActiveWorkspace().createChannel(
                inviter.getProfile(model.getActiveWorkspace()), "test", true);

        assertThrows(IllegalArgumentException.class, () -> {
            model.selectChannel(c);;
        });



    }



    @Test
    public void accessibleChannelsAreOnlyTheJoinedOnes(){
        Workspace workspace = model.getActiveWorkspace();
        Account other = new MainAccount("other");
        other.addWorkspace(workspace);

        Channel joined = model.createChannel("joined", true, List.of());
        Channel notJoined = workspace.createChannel(other.getProfile(workspace), "not joined", true);
        Channel privateChannel = workspace.createChannel(other.getProfile(workspace), "private", false);

        workspace.joinChannel(account.getProfile(workspace), joined);

        assertEquals(List.of(joined), model.getAccessibleChannels());
    }

    @Test
    public void accessibleChannelsFollowTheActiveWorkspace(){
        Workspace first = model.getActiveWorkspace();
        first.joinChannel(account.getProfile(first), first.getAllChannels().getFirst());
        Workspace other = model.getWorkspaces().get(1);
        Channel otherChannel = other.getAllChannels().getFirst();
        other.joinChannel(account.getProfile(other), otherChannel);

        model.selectWorkspace(other);

        assertEquals(List.of(otherChannel), model.getAccessibleChannels());
    }

    @Test
    public void searchChannelsFindsVisibleChannelsInTheActiveWorkspace(){
        Workspace workspace = model.getActiveWorkspace();
        Account other = new MainAccount("other");
        other.addWorkspace(workspace);

        Channel notJoined = workspace.createChannel(other.getProfile(workspace), "Study group", true);
        Channel privateChannel = workspace.createChannel(other.getProfile(workspace), "study secrets", false);

        assertEquals(List.of(notJoined), model.searchChannels(" STUDY "));

        model.getActiveWorkspace().inviteToChannel(other.getProfile(workspace), model.getActiveProfile(), privateChannel);

        assertEquals(List.of(notJoined, privateChannel), model.searchChannels("study"));
    }

    @Test
    public void searchChannelsFollowsTheActiveWorkspace(){
        Workspace other = model.getWorkspaces().get(1);

        model.selectWorkspace(other);

        assertEquals(other.getAllChannels(), model.searchChannels(""));
    }

    @Test
    public void joinChannelGivesTheActiveProfileAccess(){
        Account other = new MainAccount("other");
        other.addWorkspace(model.getActiveWorkspace());

        Channel channel = model.getActiveWorkspace().createChannel(
                other.getProfile(model.getActiveWorkspace()), "test", true
        );

        model.joinChannel(channel);

        assertTrue(model.getAccessibleChannels().contains(channel));
    }

    @Test
    public void joiningAPrivateChannelThrows(){
        Account inviter = new MainAccount("Inviter");
        inviter.addWorkspace(model.getActiveWorkspace());
        Channel c = model.getActiveWorkspace().createChannel(
                inviter.getProfile(model.getActiveWorkspace()), "test", false);

        assertThrows(IllegalArgumentException.class, () -> model.joinChannel(c));
        assertFalse(model.getAccessibleChannels().contains(c));
    }

    @Test
    public void saveProfileSettingsSavesEverything(){
        model.saveProfileSettings(" New name ", "a@example.com", List.of("TA", "Student"));

        assertEquals("New name", model.getActiveProfile().getName());
        assertEquals("a@example.com", account.getEmail());
        assertEquals(List.of("TA", "Student"), model.getActiveProfile().getTitles());
    }

    @Test
    public void saveProfileSettingsSavesNothingIfOneValueIsInvalid(){
        Profile profile = model.getActiveProfile();
        profile.addTitle("Student");

        assertThrows(IllegalArgumentException.class,
                () -> model.saveProfileSettings("New name", "not an email", List.of("TA")));
        assertThrows(IllegalArgumentException.class,
                () -> model.saveProfileSettings(" ", "a@example.com", List.of("TA")));
        assertThrows(IllegalArgumentException.class,
                () -> model.saveProfileSettings("New name", "a@example.com", List.of("TA", "TA")));

        assertEquals("Account 1", profile.getName());
        assertEquals("", account.getEmail());
        assertEquals(List.of("Student"), profile.getTitles());
    }

    @Test
    public void saveProfileSettingsWorksWithoutAnEmail(){
        // A new account has no email (""), which isn't a valid email, but it hasn't been changed.
        model.saveProfileSettings("New name", "", List.of());

        assertEquals("New name", model.getActiveProfile().getName());
        assertEquals("", account.getEmail());
    }

    @Test
    public void saveProfileSettingsOnlyChangesTheActiveProfile(){
        Workspace other = model.getWorkspaces().get(1);

        model.saveProfileSettings("New name", "", List.of("TA"));

        assertEquals("Account 1", account.getProfile(other).getName());
        assertTrue(account.getProfile(other).getTitles().isEmpty());
    }

    @Test
    public void searchAccountsFindsOthersButNeverTheActiveAccount(){
        Account alice = new MainAccount("2", "Alice Andersson", "alice@example.com");
        AccountDirectory directory = new AccountDirectory();
        directory.addAccount(account);
        directory.addAccount(alice);
        Model withOthers = new Model(account, directory);

        assertEquals(List.of(alice), withOthers.searchAccounts("a"));
        assertTrue(withOthers.searchAccounts("account 1").isEmpty());
    }

    @Test
    public void withoutADirectoryOnlyTheActiveAccountIsKnown(){
        assertTrue(model.searchAccounts("").isEmpty());
    }

    @Test
    public void sharedWorkspacesAreTheOnesBothAreIn(){
        Account alice = new MainAccount("2", "Alice");
        alice.addWorkspace(workspaces.get(2));
        alice.addWorkspace(workspaces.get(0));
        alice.addWorkspace(new Workspace("other", "Other"));

        // In the active account's order, not Alice's.
        assertEquals(List.of(workspaces.get(0), workspaces.get(2)), model.getSharedWorkspaces(alice));
    }

    @Test
    public void noSharedWorkspacesGivesAnEmptyList(){
        assertTrue(model.getSharedWorkspaces(new MainAccount("2", "Alice")).isEmpty());
    }

    // --- members of the open channel ---

    @Test
    public void noOpenChannelHasNoMembers(){
        assertTrue(model.getActiveChannelMembers().isEmpty());
    }

    @Test
    public void theOpenChannelsMembersAreShown(){
        Channel channel = model.getActiveWorkspace().getAllChannels().getFirst();
        model.joinChannel(channel);
        model.selectChannel(channel);

        assertEquals(List.of(model.getActiveProfile()),
                model.getActiveChannelMembers().stream().map(member -> member.profile()).toList());
    }

    @Test
    public void channelMembersListenersAreToldWhenTheOpenChannelOrItsMembersChange(){
        Channel channel = model.getActiveWorkspace().getAllChannels().getFirst();
        List<Integer> told = new ArrayList<>();
        model.addChannelMembersListener(members -> told.add(members.size()));

        model.joinChannel(channel);
        model.selectChannel(channel);
        model.saveProfileSettings("New name", "", List.of());
        model.leaveChannel(channel);
        model.selectWorkspace(workspaces.get(1));

        // join (no channel open), open, renamed, left, other workspace.
        assertEquals(List.of(0, 1, 1, 0, 0), told);
    }

    @Test
    public void aRemovedChannelMembersListenerIsNotTold(){
        List<Integer> told = new ArrayList<>();
        ChannelMembersListener listener = members -> told.add(members.size());
        model.addChannelMembersListener(listener);
        model.removeChannelMembersListener(listener);

        model.selectWorkspace(workspaces.get(1));

        assertTrue(told.isEmpty());
    }

    // --- which profile of someone else is shown ---

    @Test
    public void someoneInTheActiveWorkspaceIsShownWithThatProfile(){
        Account alice = new MainAccount("2", "Alice");
        alice.addWorkspace(workspaces.get(2));
        alice.addWorkspace(model.getActiveWorkspace());

        assertEquals(Optional.of(alice.getProfile(model.getActiveWorkspace())), model.getProfileToShow(alice));
    }

    @Test
    public void otherwiseTheFirstSharedWorkspacesProfileIsShown(){
        Account alice = new MainAccount("2", "Alice");
        Workspace notShared = new Workspace("Not shared");
        alice.addWorkspace(notShared);
        alice.addWorkspace(workspaces.get(2));
        alice.addWorkspace(workspaces.get(1));

        // Your order is workspace 0, 1, 2, so 1 is the first shared one.
        assertEquals(Optional.of(alice.getProfile(workspaces.get(1))), model.getProfileToShow(alice));
    }

    @Test
    public void someoneYouShareNothingWithIsShownWithTheirFirstProfile(){
        Account alice = new MainAccount("2", "Alice");
        Workspace hers = new Workspace("Hers");
        alice.addWorkspace(hers);

        assertEquals(Optional.of(alice.getProfile(hers)), model.getProfileToShow(alice));
    }

    @Test
    public void someoneInNoWorkspaceHasNoProfileToShow(){
        assertTrue(model.getProfileToShow(new MainAccount("2", "Alice")).isEmpty());
    }

    // --- leaving workspaces ---

    @Test
    public void leavingAWorkspaceRemovesItAndTellsTheListeners(){
        List<List<Workspace>> told = new ArrayList<>();
        model.addWorkspacesListener(told::add);
        Profile profile = account.getProfile(workspaces.get(1));

        model.leaveWorkspace(workspaces.get(1));

        assertEquals(List.of(workspaces.get(0), workspaces.get(2)), model.getWorkspaces());
        assertEquals(List.of(model.getWorkspaces()), told);
        assertFalse(workspaces.get(1).containsProfile(profile.getId()));
    }

    @Test
    public void leavingAnotherWorkspaceKeepsTheActiveOne(){
        Workspace active = model.getActiveWorkspace();

        model.leaveWorkspace(workspaces.get(2));

        assertSame(active, model.getActiveWorkspace());
    }

    @Test
    public void leavingTheActiveWorkspaceSelectsTheFirstRemaining(){
        model.selectWorkspace(workspaces.get(0));
        model.joinChannel(workspaces.get(0).getAllChannels().getFirst());
        model.selectChannel(workspaces.get(0).getAllChannels().getFirst());

        model.leaveWorkspace(workspaces.get(0));

        assertSame(workspaces.get(1), model.getActiveWorkspace());
        assertNull(model.getActiveChannel());
    }

    @Test
    public void theLastWorkspaceCanNotBeLeft(){
        model.leaveWorkspace(workspaces.get(0));
        model.leaveWorkspace(workspaces.get(1));

        assertFalse(model.canLeaveWorkspace());
        assertThrows(IllegalStateException.class, () -> model.leaveWorkspace(workspaces.get(2)));
        assertEquals(List.of(workspaces.get(2)), model.getWorkspaces());
        assertSame(workspaces.get(2), model.getActiveWorkspace());
    }

    @Test
    public void aWorkspaceCanBeLeftWhileThereAreOthers(){
        assertTrue(model.canLeaveWorkspace());
    }

    @Test
    public void leavingAWorkspaceYouAreNotInThrows(){
        assertThrows(IllegalArgumentException.class, () -> model.leaveWorkspace(new Workspace("Other")));
        assertThrows(IllegalArgumentException.class, () -> model.leaveWorkspace(null));
        assertEquals(workspaces, model.getWorkspaces());
    }

    ////////////////////////////////////////////

    private void createAccount(){
        account = new MainAccount("Account 1");
        for(Workspace w : workspaces){
            account.addWorkspace(w);
        }
    }

    public void generateTestWorkspaces(int amount){
        for (int i = 0; i < amount; i++) {
            workspaces.add(generateTestWorkspace("workspace " + i, 5- i));
        }
    }

    public TestWorkspace generateTestWorkspace(String name, int channelAmount){
        TestWorkspace workspace = new TestWorkspace(name);
        for (int i = 0; i < channelAmount; i++) {
            Channel channel = new Channel(workspace.getId() + ": Channel " + i, true);
            workspace.addChannel(channel);
        }
        return workspace;
    }
}
