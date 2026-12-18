package cse.chalmers.grou05.studentcommunicationapp.model.model;

import cse.chalmers.grou05.studentcommunicationapp.TestWorkspace;
import cse.chalmers.grou05.studentcommunicationapp.model.ChannelMembersListener;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessage;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessageLocation;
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

    // --- direct messages ---

    // Alice is in workspace 0 and 1 with you, Bob only in workspace 2, and Carl in no workspace of yours.
    // Every account is known to this model.
    private Account alice;
    private Account bob;
    private Account carl;

    private Model modelWithAliceAndBob(){
        alice = new MainAccount("2", "Alice");
        alice.addWorkspace(workspaces.get(0));
        alice.addWorkspace(workspaces.get(1));
        bob = new MainAccount("3", "Bob");
        bob.addWorkspace(workspaces.get(2));
        carl = new MainAccount("4", "Carl");
        carl.addWorkspace(new Workspace("Carl's own"));
        AccountDirectory directory = new AccountDirectory();
        directory.addAccount(account);
        directory.addAccount(alice);
        directory.addAccount(bob);
        directory.addAccount(carl);
        return new Model(account, directory);
    }

    @Test
    public void youCanMessageSomeoneElseInTheActiveWorkspaceOnly(){
        Model model = modelWithAliceAndBob();

        assertTrue(model.canMessage(alice.getProfile(workspaces.get(0))));
        assertFalse(model.canMessage(model.getActiveProfile()));
        assertFalse(model.canMessage(bob.getProfile(workspaces.get(2))));
        assertFalse(model.canMessage(null));
    }

    @Test
    public void theTabsAreTheWorkspacesYouShare(){
        Model model = modelWithAliceAndBob();

        assertEquals(List.of(DirectMessageLocation.in(workspaces.get(0)), DirectMessageLocation.in(workspaces.get(1))),
                model.getDirectMessageLocations(alice));
        assertEquals(List.of(DirectMessageLocation.in(workspaces.get(2))), model.getDirectMessageLocations(bob));
        assertEquals(List.of(DirectMessageLocation.outsideWorkspaces()), model.getDirectMessageLocations(carl));
    }

    @Test
    public void openingADirectMessageStartsItAndClosesTheChannel(){
        Model model = modelWithAliceAndBob();
        Channel channel = model.getActiveWorkspace().getAllChannels().getFirst();
        model.joinChannel(channel);
        model.selectChannel(channel);

        DirectMessage directMessage = model.openDirectMessage(alice, workspaces.get(1));

        assertEquals(Optional.of(directMessage), model.getActiveDirectMessage());
        assertEquals(Optional.of(DirectMessageLocation.in(workspaces.get(1))), model.getOpenDirectMessageLocation());
        assertNull(model.getActiveChannel());
        assertSame(workspaces.get(0), model.getActiveWorkspace());
        assertSame(directMessage, model.openDirectMessage(alice, workspaces.get(1)));
        assertTrue(model.hasOpenConversation());
    }

    @Test
    public void everyWorkspaceHasItsOwnDirectMessageWithThePerson(){
        Model model = modelWithAliceAndBob();

        DirectMessage first = model.openDirectMessage(alice, workspaces.get(0));
        DirectMessage second = model.openDirectMessage(alice, workspaces.get(1));

        assertNotSame(first, second);
    }

    @Test
    public void youCanOnlyOpenDirectMessagesInAWorkspaceYouShare(){
        Model model = modelWithAliceAndBob();

        assertThrows(IllegalArgumentException.class, () -> model.openDirectMessage(alice, workspaces.get(2)));
        assertThrows(IllegalArgumentException.class, () -> model.openDirectMessage(account, workspaces.get(0)));
        assertThrows(IllegalArgumentException.class, () -> model.openDirectMessage(null, workspaces.get(0)));
    }

    @Test
    public void everyoneYouHaveDirectMessagesWithIsListedOnceNewestFirst(){
        Model model = modelWithAliceAndBob();
        model.openDirectMessage(alice, workspaces.get(0));
        model.sendMessage("hej", List.of());
        model.openDirectMessage(alice, workspaces.get(1));
        model.openDirectMessage(bob, workspaces.get(2));
        model.sendMessage("hallå", List.of());

        assertEquals(List.of(bob, alice), model.getDirectMessageContacts());
    }

    @Test
    public void onlyTheActiveWorkspacesDirectMessagesAreListedForIt(){
        Model model = modelWithAliceAndBob();
        model.openDirectMessage(alice, workspaces.get(1));
        assertEquals(List.of(), model.getDirectMessageContactsIn(model.getActiveWorkspace()));

        model.openDirectMessage(alice, workspaces.get(0));

        assertEquals(List.of(alice), model.getDirectMessageContactsIn(model.getActiveWorkspace()));
    }

    @Test
    public void theLatestWorkspaceIsTheOneWithTheNewestMessage(){
        Model model = modelWithAliceAndBob();
        assertEquals(DirectMessageLocation.in(workspaces.get(0)), model.getNewestDirectMessageLocation(alice));

        model.openDirectMessage(alice, workspaces.get(1));
        model.sendMessage("hej", List.of());

        assertEquals(DirectMessageLocation.in(workspaces.get(1)), model.getNewestDirectMessageLocation(alice));
    }

    @Test
    public void messagesAreSentFromYourProfileInTheDirectMessagesWorkspace(){
        Model model = modelWithAliceAndBob();
        DirectMessage directMessage = model.openDirectMessage(alice, workspaces.get(1));

        model.sendMessage("hej", List.of());

        assertEquals("hej", directMessage.getChatlog().getMessages().getFirst().getText());
        assertEquals(account.getProfile(workspaces.get(1)), directMessage.getChatlog().getMessages().getFirst().getSender());
    }

    @Test
    public void openingAChannelOrChoosingAWorkspaceClosesTheDirectMessage(){
        Model model = modelWithAliceAndBob();
        Channel channel = model.getActiveWorkspace().getAllChannels().getFirst();
        model.joinChannel(channel);

        model.openDirectMessage(alice, workspaces.get(1));
        model.selectChannel(channel);
        assertTrue(model.getActiveDirectMessage().isEmpty());

        // The active workspace chosen again, e.g. after the direct messages.
        model.openDirectMessage(alice, workspaces.get(1));
        model.selectWorkspace(model.getActiveWorkspace());
        assertTrue(model.getActiveDirectMessage().isEmpty());
    }

    @Test
    public void closingTheOpenConversationLeavesNothingOpen(){
        Model model = modelWithAliceAndBob();
        model.openDirectMessage(alice, workspaces.get(0));

        model.closeOpenConversation();

        assertFalse(model.hasOpenConversation());
    }

    @Test
    public void sendingWithNothingOpenThrows(){
        assertFalse(model.hasOpenConversation());
        assertThrows(IllegalStateException.class, () -> model.sendMessage("hej", List.of()));
    }

    @Test
    public void aDirectMessageHasNoMemberList(){
        Model model = modelWithAliceAndBob();

        model.openDirectMessage(alice, workspaces.get(1));

        // Only you and one more, so the member list isn't shown for it.
        assertEquals(List.of(), model.getActiveChannelMembers());
    }

    @Test
    public void theCurrentProfileIsTheOneInTheOpenDirectMessagesWorkspace(){
        Model model = modelWithAliceAndBob();
        assertSame(model.getActiveProfile(), model.getCurrentProfile());

        model.openDirectMessage(alice, workspaces.get(1));
        assertSame(account.getProfile(workspaces.get(1)), model.getCurrentProfile());

        model.saveProfileSettings("In workspace 1", "", List.of());
        assertEquals("In workspace 1", account.getProfile(workspaces.get(1)).getName());
        assertNotEquals("In workspace 1", model.getActiveProfile().getName());
    }

    // --- outside the workspaces: with someone you share no workspace with ---

    @Test
    public void someoneYouShareNoWorkspaceWithIsMessagedOutsideTheWorkspaces(){
        Model model = modelWithAliceAndBob();

        assertTrue(model.hasAppDirectMessageTab(carl));
        assertFalse(model.hasAppDirectMessageTab(alice));
        assertEquals(DirectMessageLocation.outsideWorkspaces(), model.getNewestDirectMessageLocation(carl));

        DirectMessage directMessage = model.openAppDirectMessage(carl);

        assertEquals(Optional.of(directMessage), model.getActiveDirectMessage());
        assertEquals(Optional.of(DirectMessageLocation.outsideWorkspaces()), model.getOpenDirectMessageLocation());
        assertTrue(model.isAppDirectMessageOpen());
        assertSame(directMessage, model.openAppDirectMessage(carl));
    }

    // E.g. from the people search in the direct messages.
    @Test
    public void someoneYouShareAWorkspaceWithCanAlsoBeMessagedOutsideTheWorkspaces(){
        Model model = modelWithAliceAndBob();
        assertFalse(model.hasAppDirectMessageTab(alice));

        model.openAppDirectMessage(alice);

        assertTrue(model.hasAppDirectMessageTab(alice));
        assertThrows(IllegalArgumentException.class, () -> model.openAppDirectMessage(account));
        assertThrows(IllegalArgumentException.class, () -> model.openAppDirectMessage(null));
    }

    @Test
    public void theNewestDirectMessageDecidesIfOutsideTheWorkspacesIsOpenedFirst(){
        Model model = modelWithAliceAndBob();
        assertInstanceOf(DirectMessageLocation.InWorkspace.class, model.getNewestDirectMessageLocation(alice));

        model.openDirectMessage(alice, workspaces.get(0));
        model.sendMessage("in a workspace", List.of());
        model.openAppDirectMessage(alice);
        model.sendMessage("outside", List.of());
        assertInstanceOf(DirectMessageLocation.OutsideWorkspaces.class, model.getNewestDirectMessageLocation(alice));

        model.openDirectMessage(alice, workspaces.get(1));
        model.sendMessage("in a workspace again", List.of());
        assertInstanceOf(DirectMessageLocation.InWorkspace.class, model.getNewestDirectMessageLocation(alice));
    }

    @Test
    public void outsideTheWorkspacesYouWriteAsYourAccountsOwnName(){
        Model model = modelWithAliceAndBob();
        model.getActiveProfile().setName("Nickname");
        DirectMessage directMessage = model.openAppDirectMessage(carl);

        model.sendMessage("hej", List.of());

        assertEquals("Account 1", directMessage.getChatlog().getMessages().getFirst().getSender().getName());
        assertEquals("Account 1", model.getCurrentProfile().getName());
        assertThrows(IllegalStateException.class, () -> model.saveProfileSettings("New", "", List.of()));
    }

    @Test
    public void directMessagesOutsideTheWorkspacesAreAmongTheGatheredOnesButNotInAnyWorkspace(){
        Model model = modelWithAliceAndBob();
        model.openAppDirectMessage(carl);
        model.sendMessage("hej", List.of());

        assertEquals(List.of(carl), model.getDirectMessageContacts());
        assertEquals(List.of(), model.getDirectMessageContactsIn(model.getActiveWorkspace()));
    }

    @Test
    public void theTabOutsideTheWorkspacesStaysAfterYouStartSharingAWorkspace(){
        Model model = modelWithAliceAndBob();
        model.openAppDirectMessage(carl);

        carl.addWorkspace(workspaces.get(0));

        assertTrue(model.hasAppDirectMessageTab(carl));
        assertDoesNotThrow(() -> model.openAppDirectMessage(carl));
    }

    // --- the direct messages instead of a workspace, and the people search ---

    @Test
    public void showingTheDirectMessagesClosesEverythingUntilAWorkspaceIsChosen(){
        Model model = modelWithAliceAndBob();
        model.openDirectMessage(alice, workspaces.get(0));

        model.showDirectMessages();
        assertTrue(model.isShowingDirectMessages());
        assertFalse(model.hasOpenConversation());

        model.selectWorkspace(model.getActiveWorkspace());
        assertFalse(model.isShowingDirectMessages());
    }

    @Test
    public void theWorkspaceSearchOnlyFindsTheActiveWorkspacesMembers(){
        Model model = modelWithAliceAndBob();

        // Not Bob, who is in another of your workspaces, or Carl, who is in none.
        assertEquals(List.of(alice), model.searchPeopleInActiveWorkspace(""));
    }

    @Test
    public void searchingEveryonePutsThoseYouShareAWorkspaceWithFirst(){
        modelWithAliceAndBob();
        // Carl comes before Alice in this directory, but shares no workspace with you.
        AccountDirectory directory = new AccountDirectory();
        directory.addAccount(account);
        directory.addAccount(carl);
        directory.addAccount(alice);
        Model model = new Model(account, directory);

        assertEquals(List.of(alice, carl), model.searchAllPeople(""));
    }

    @Test
    public void theAccountOfAProfileIsFound(){
        Model model = modelWithAliceAndBob();

        assertEquals(Optional.of(alice), model.accountOf(alice.getProfile(workspaces.get(1))));
        assertTrue(model.accountOf(new Profile("x", "Nobody")).isEmpty());
        assertTrue(model.accountOf(null).isEmpty());
    }

    // --- the pinned workspace ---

    @Test
    public void nothingIsPinnedAtFirst(){
        assertTrue(model.getPinnedWorkspace().isEmpty());
    }

    @Test
    public void thePinnedWorkspaceIsMovedFirstAndToldToTheListeners(){
        List<List<Workspace>> told = new ArrayList<>();
        model.addWorkspacesListener(told::add);

        model.setPinnedWorkspace(workspaces.get(2));

        assertEquals(Optional.of(workspaces.get(2)), model.getPinnedWorkspace());
        assertEquals(List.of(workspaces.get(2), workspaces.get(0), workspaces.get(1)), model.getWorkspaces());
        assertEquals(List.of(model.getWorkspaces()), told);
    }

    @Test
    public void thePinnedWorkspaceCanNotBeMovedOrHaveAnythingAboveIt(){
        model.setPinnedWorkspace(workspaces.get(2));

        assertThrows(IllegalArgumentException.class, () -> model.moveWorkspace(workspaces.get(2), 1));
        model.moveWorkspace(workspaces.get(1), 0);

        assertEquals(List.of(workspaces.get(2), workspaces.get(1), workspaces.get(0)), model.getWorkspaces());
    }

    @Test
    public void onlyAWorkspaceYouAreInCanBePinned(){
        assertThrows(IllegalArgumentException.class, () -> model.setPinnedWorkspace(new Workspace("Other")));
    }

    @Test
    public void leavingThePinnedWorkspaceUnpinsIt(){
        model.setPinnedWorkspace(workspaces.get(2));

        model.leaveWorkspace(workspaces.get(2));

        assertTrue(model.getPinnedWorkspace().isEmpty());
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
