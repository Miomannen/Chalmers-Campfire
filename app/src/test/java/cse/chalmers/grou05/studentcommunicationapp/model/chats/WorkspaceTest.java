package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelMember;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelRole;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WorkspaceTest {

    private Workspace workspace;
    private Profile alice;
    private Profile bob;
    private Channel publicChannel;
    private Channel privateChannel;
    private ChannelAccess access;

    @BeforeEach
    void setUp() {
        access = new ChannelAccess();
        workspace = new Workspace("w1", "TDA367", access);
        alice = new Profile("p1", "Alice");
        bob = new Profile("p2", "Bob");
        publicChannel = new Channel("c1", "general", true);
        privateChannel = new Channel("c2", "secret", false);
    }

    // --- basic getters/setters ---

    @Test
    void gettersReturnConstructorValues() {
        assertEquals("w1", workspace.getId());
        assertEquals("TDA367", workspace.getName());
    }

    @Test
    void setNameChangesName() {
        workspace.setName("TDA368");

        assertEquals("TDA368", workspace.getName());
    }

    @Test
    void toStringReturnsName() {
        assertEquals("TDA367", workspace.toString());
    }

    // Titles are never added through the public API today, so the list is always empty.
    @Test
    void newWorkspaceHasNoTitles() {
        assertTrue(workspace.getTitles().isEmpty());
        assertFalse(workspace.containsTitle("Teacher"));
    }

    // --- profiles ---

    @Test
    void addedProfileCanBeFoundById() {
        workspace.addProfile(alice);

        assertTrue(workspace.containsProfile("p1"));
        assertSame(alice, workspace.getProfile("p1"));
    }

    @Test
    void containsProfileIsFalseForUnknownId() {
        assertFalse(workspace.containsProfile("p1"));
    }

    @Test
    void addingDuplicateProfileThrows() {
        workspace.addProfile(alice);

        assertThrows(IllegalArgumentException.class, () -> workspace.addProfile(alice));
    }

    @Test
    void addingDifferentProfileWithSameIdThrows() {
        workspace.addProfile(alice);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.addProfile(new Profile("p1", "Other")));
    }

    @Test
    void getProfileThrowsForMissingId() {
        assertThrows(IllegalArgumentException.class, () -> workspace.getProfile("p1"));
    }

    @Test
    void removedProfileIsGone() {
        workspace.addProfile(alice);

        workspace.removeProfile(alice);

        assertFalse(workspace.containsProfile("p1"));
    }

    @Test
    void removingMissingProfileThrows() {
        assertThrows(IllegalArgumentException.class, () -> workspace.removeProfile(alice));
    }

    // --- channels ---

    @Test
    void addedChannelCanBeFoundById() {
        workspace.addChannel(publicChannel);

        assertTrue(workspace.containsChannel("c1"));
        assertSame(publicChannel, workspace.getChannel("c1"));
    }

    @Test
    void containsChannelIsFalseForUnknownId() {
        assertFalse(workspace.containsChannel("c1"));
    }

    @Test
    void getAllChannelsReturnsChannelsInAddedOrder() {
        workspace.addChannel(publicChannel);
        workspace.addChannel(privateChannel);

        assertEquals(List.of(publicChannel, privateChannel), workspace.getAllChannels());
    }

    @Test
    void getAllChannelsCannotBeModified() {
        workspace.addChannel(publicChannel);

        List<Channel> channels = workspace.getAllChannels();

        assertThrows(UnsupportedOperationException.class, () -> channels.add(privateChannel));
    }

    @Test
    void addingDuplicateChannelThrows() {
        workspace.addChannel(publicChannel);

        assertThrows(IllegalArgumentException.class, () -> workspace.addChannel(publicChannel));
    }

    @Test
    void addingDifferentChannelWithSameIdThrows() {
        workspace.addChannel(publicChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.addChannel(new Channel("c1", "other", false)));
    }

    @Test
    void getChannelThrowsForMissingId() {
        assertThrows(IllegalArgumentException.class, () -> workspace.getChannel("c1"));
    }

    @Test
    void removedChannelIsGone() {
        workspace.addChannel(publicChannel);

        workspace.removeChannel(publicChannel);

        assertFalse(workspace.containsChannel("c1"));
        assertTrue(workspace.getAllChannels().isEmpty());
    }

    @Test
    void removingMissingChannelThrows() {
        assertThrows(IllegalArgumentException.class, () -> workspace.removeChannel(publicChannel));
    }

    @Test
    public void canPostGivesTrue() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(alice, publicChannel);

        assertTrue(workspace.canPost(alice, publicChannel));
    }

    @Test
    public void canPostGivesFalseIfChannelRemoved() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(alice, publicChannel);
        workspace.removeChannel(publicChannel);

        assertFalse(workspace.canPost(alice, publicChannel));
    }

    @Test
    public void canPostGivesFalseIfChannelArchived() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(alice, publicChannel);
        workspace.archiveChannel(publicChannel);

        List<Channel> archive = new ArrayList<>();
        archive.add(publicChannel);

        assertFalse(workspace.canPost(alice, publicChannel));
        assertEquals(archive, workspace.getArchivedChannels());
    }

    @Test
    public void canPostGivesFalseIfChannelDoesNotExist() {
        workspace.addProfile(alice);

        assertFalse(workspace.canPost(alice, publicChannel));
    }



    // --- access ---

    @Test
    void newProfileHasNoAccess() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
        assertTrue(workspace.getProfileAccess(alice).isEmpty());
    }

    @Test
    void addProfileAccessGivesAccess() {
        workspace.addProfile(alice);
        workspace.addChannel(privateChannel);

        workspace.addProfileAccess(alice, privateChannel);

        assertTrue(workspace.hasProfileAccess(alice, privateChannel));
        assertEquals(List.of(privateChannel), workspace.getProfileAccess(alice));
    }

    @Test
    void addProfileAccessKeepsEarlierChannels() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addChannel(privateChannel);

        workspace.addProfileAccess(alice, publicChannel);
        workspace.addProfileAccess(alice, privateChannel);

        assertEquals(Set.of(publicChannel, privateChannel),
                new HashSet<>(workspace.getProfileAccess(alice)));
    }

    @Test
    void addProfileAccessTwiceDoesNotDuplicate() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);

        workspace.addProfileAccess(alice, publicChannel);
        workspace.addProfileAccess(alice, publicChannel);

        assertEquals(1, workspace.getProfileAccess(alice).size());
    }

    @Test
    void addProfileAccessThrowsForProfileNotInWorkspace() {
        workspace.addChannel(publicChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.addProfileAccess(alice, publicChannel));
    }

    @Test
    void addProfileAccessThrowsForChannelNotInWorkspace() {
        workspace.addProfile(alice);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.addProfileAccess(alice, publicChannel));
    }

    @Test
    void getProfileAccessCannotBeModified() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addProfileAccess(alice, publicChannel);

        List<Channel> channels = workspace.getProfileAccess(alice);

        assertThrows(UnsupportedOperationException.class, () -> channels.add(privateChannel));
    }

    @Test
    void accessIsPerProfile() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(publicChannel);

        workspace.addProfileAccess(alice, publicChannel);

        assertFalse(workspace.hasProfileAccess(bob, publicChannel));
    }

    // --- a different object with the same id as a profile in the workspace ---

    @Test
    void hasProfileAccessIsFalseForCopyWithSameId() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(alice, publicChannel);
        Profile copy = new Profile("p1", "Fake");

        assertTrue(workspace.hasProfileAccess(alice, publicChannel));
        assertFalse(workspace.hasProfileAccess(copy, publicChannel));
    }

    @Test
    void hasProfileAccessIsFalseForNullProfile() {
        workspace.addChannel(publicChannel);

        assertFalse(workspace.hasProfileAccess(null, publicChannel));
    }

    @Test
    void addProfileAccessThrowsForCopyWithSameId() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        Profile copy = new Profile("p1", "Fake");

        assertThrows(IllegalArgumentException.class,
                () -> workspace.addProfileAccess(copy, publicChannel));
        assertTrue(workspace.getPermittedProfiles(publicChannel).isEmpty());
    }

    @Test
    void removingCopyWithSameIdThrowsAndKeepsProfileAndAccess() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(alice, publicChannel);
        Profile copy = new Profile("p1", "Fake");

        assertThrows(IllegalArgumentException.class, () -> workspace.removeProfile(copy));

        assertSame(alice, workspace.getProfile("p1"));
        assertTrue(workspace.getPermittedProfiles(publicChannel).contains(alice));
    }

    @Test
    void removingNullProfileThrows() {
        assertThrows(IllegalArgumentException.class, () -> workspace.removeProfile(null));
    }

    // A public channel in the workspace does not by itself give access.
    @Test
    void publicChannelDoesNotGiveAccessWithoutJoining() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removeProfileAccessRemovesAccess() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addProfileAccess(alice, publicChannel);

        workspace.revokeAccess(alice, publicChannel);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
        assertTrue(workspace.getProfileAccess(alice).isEmpty());
    }

    @Test
    void removeProfileAccessWithoutAccessDoesNothing() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);

        assertDoesNotThrow(() -> workspace.revokeAccess(alice, publicChannel));
        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removeProfileAccessKeepsOtherChannels() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addChannel(privateChannel);
        workspace.addProfileAccess(alice, publicChannel);
        workspace.addProfileAccess(alice, privateChannel);

        workspace.revokeAccess(alice, publicChannel);

        assertEquals(List.of(privateChannel), workspace.getProfileAccess(alice));
    }

    // --- removing profile/channel also removes access ---

    @Test
    void removingProfileRemovesItsAccess() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addProfileAccess(alice, publicChannel);

        workspace.removeProfile(alice);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
        assertTrue(workspace.getProfileAccess(alice).isEmpty());
    }

    @Test
    void readdedProfileDoesNotGetOldAccessBack() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addProfileAccess(alice, publicChannel);
        workspace.removeProfile(alice);

        workspace.addProfile(alice);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removingChannelRemovesAccessForAllProfiles() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(publicChannel);
        workspace.addChannel(privateChannel);
        workspace.addProfileAccess(alice, publicChannel);
        workspace.addProfileAccess(bob, publicChannel);
        workspace.addProfileAccess(bob, privateChannel);

        workspace.removeChannel(publicChannel);

        assertFalse(workspace.hasProfileAccess(alice, publicChannel));
        assertFalse(workspace.hasProfileAccess(bob, publicChannel));
        assertEquals(List.of(privateChannel), workspace.getProfileAccess(bob));
    }

    // --- joinChannel ---

    @Test
    void joiningPublicChannelGivesAccess() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);

        workspace.joinChannel(alice, publicChannel);

        assertTrue(workspace.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void joiningPrivateChannelThrows() {
        workspace.addProfile(alice);
        workspace.addChannel(privateChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.joinChannel(alice, privateChannel));
        assertFalse(workspace.hasProfileAccess(alice, privateChannel));
    }

    @Test
    void joiningChannelNotInWorkspaceThrows() {
        workspace.addProfile(alice);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.joinChannel(alice, publicChannel));
    }

    @Test
    void joiningWithProfileNotInWorkspaceThrows() {
        workspace.addChannel(publicChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.joinChannel(alice, publicChannel));
    }

    // --- inviteToChannel ---

    @Test
    void invitingToPrivateChannelGivesAccess() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(privateChannel);
        workspace.addProfileAccess(alice, privateChannel);

        workspace.inviteToChannel(alice, bob, privateChannel);

        assertTrue(workspace.hasProfileAccess(bob, privateChannel));
    }

    @Test
    void invitingToPublicChannelGivesAccess() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(alice, publicChannel);

        workspace.inviteToChannel(alice, bob, publicChannel);

        assertTrue(workspace.hasProfileAccess(bob, publicChannel));
    }

    @Test
    void invitingWithoutAccessThrows() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(privateChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.inviteToChannel(alice, bob, privateChannel));
        assertFalse(workspace.hasProfileAccess(bob, privateChannel));
    }

    @Test
    void invitingProfileNotInWorkspaceThrows() {
        workspace.addProfile(alice);
        workspace.addChannel(privateChannel);
        workspace.addProfileAccess(alice, privateChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.inviteToChannel(alice, bob, privateChannel));
    }

    @Test
    void adminCanPromoteMember() {
        ChannelAccess access = new ChannelAccess();
        Workspace workspaceWithAdmin = new Workspace("w2", "Admins", access);
        workspaceWithAdmin.addProfile(alice);
        workspaceWithAdmin.addProfile(bob);
        workspaceWithAdmin.addChannel(publicChannel);
        workspaceWithAdmin.joinChannel(alice, publicChannel);
        workspaceWithAdmin.joinChannel(bob, publicChannel);
        access.addFirstAdmin(alice, publicChannel);

        workspaceWithAdmin.promoteToAdmin(alice, bob, publicChannel);

        assertTrue(workspaceWithAdmin.isAdmin(bob, publicChannel));
    }

    @Test
    void memberCannotPromoteThemselves() {
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(alice, publicChannel);

        assertThrows(IllegalArgumentException.class,
                () -> workspace.promoteToAdmin(alice, alice, publicChannel));
        assertFalse(workspace.isAdmin(alice, publicChannel));
    }

    // --- searching channels ---
    // The matching is tested in ChannelRegistryTest and the visibility in ChannelAccessTests,
    // these check that Workspace combines them.

    @Test
    void searchReturnsMatchingChannelsTheProfileMaySee() {
        Channel hidden = new Channel("c3", "secret plans", false);
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addChannel(privateChannel);
        workspace.addChannel(hidden);
        workspace.addProfileAccess(alice, privateChannel);

        assertEquals(List.of(publicChannel, privateChannel), workspace.searchChannels(alice, ""));
        assertEquals(List.of(privateChannel), workspace.searchChannels(alice, " SECRET "));
    }

    @Test
    void searchSkipsArchivedAndDeletedChannels() {
        Channel archived = new Channel("c3", "general archive", true);
        Channel deleted = new Channel("c4", "general old", true);
        workspace.addProfile(alice);
        workspace.addChannel(publicChannel);
        workspace.addChannel(archived);
        workspace.addChannel(deleted);

        workspace.archiveChannel(archived);
        workspace.removeChannel(deleted);

        assertEquals(List.of(publicChannel), workspace.searchChannels(alice, "general"));
    }

    @Test
    void searchFindsNothingForProfileOutsideTheWorkspace() {
        workspace.addChannel(publicChannel);

        assertTrue(workspace.searchChannels(alice, "").isEmpty());
    }

    // --- deleting a private channel when its last member leaves ---

    // Alice and Bob are members of the private channel and Alice is also in the public one.
    private void twoMembersInPrivateChannel() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(publicChannel);
        workspace.addChannel(privateChannel);
        workspace.addProfileAccess(alice, publicChannel);
        workspace.addProfileAccess(alice, privateChannel);
        workspace.addProfileAccess(bob, privateChannel);
    }

    private void assertDeleted(Channel channel) {
        assertFalse(workspace.containsChannel(channel.getId()));
        assertFalse(workspace.getAllChannels().contains(channel));
        assertFalse(workspace.getArchivedChannels().contains(channel));
    }

    @Test
    void leavingRemovesAccessButKeepsChannelWhileOthersRemain() {
        twoMembersInPrivateChannel();

        workspace.leaveChannel(alice, privateChannel);

        assertFalse(workspace.hasProfileAccess(alice, privateChannel));
        assertTrue(workspace.containsChannel(privateChannel.getId()));
        assertEquals(List.of(bob), workspace.getPermittedProfiles(privateChannel));
    }

    @Test
    void lastMemberLeavingDeletesPrivateChannel() {
        twoMembersInPrivateChannel();

        workspace.leaveChannel(alice, privateChannel);
        workspace.leaveChannel(bob, privateChannel);

        assertDeleted(privateChannel);
    }

    @Test
    void deletedChannelIsKeptWithItsChatLog() {
        twoMembersInPrivateChannel();
        ObservableConversation chatLog = privateChannel.getChatlog();

        workspace.leaveChannel(alice, privateChannel);
        workspace.leaveChannel(bob, privateChannel);

        assertSame(privateChannel, workspace.getChannel(privateChannel.getId()));
        assertSame(chatLog, privateChannel.getChatlog());
    }

    @Test
    void nobodyCanAccessDeletedChannel() {
        twoMembersInPrivateChannel();
        workspace.leaveChannel(alice, privateChannel);
        workspace.leaveChannel(bob, privateChannel);

        assertFalse(workspace.canSee(alice, privateChannel));
        assertFalse(workspace.canPost(alice, privateChannel));
        assertTrue(workspace.searchChannels(alice, "secret").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> workspace.addProfileAccess(alice, privateChannel));
        assertThrows(IllegalArgumentException.class, () -> workspace.inviteToChannel(bob, alice, privateChannel));
    }

    @Test
    void lastMemberLeavingArchivedPrivateChannelDeletesIt() {
        twoMembersInPrivateChannel();
        workspace.archiveChannel(privateChannel);

        workspace.leaveChannel(alice, privateChannel);
        workspace.leaveChannel(bob, privateChannel);

        assertDeleted(privateChannel);
    }

    @Test
    void emptyPublicChannelIsNotDeleted() {
        twoMembersInPrivateChannel();

        workspace.leaveChannel(alice, publicChannel);

        assertTrue(workspace.containsChannel(publicChannel.getId()));
        assertTrue(workspace.getPermittedProfiles(publicChannel).isEmpty());
    }

    @Test
    void leavingWithoutAccessDoesNotDeleteEmptyPrivateChannel() {
        workspace.addProfile(alice);
        workspace.addChannel(privateChannel);

        workspace.leaveChannel(alice, privateChannel);

        assertTrue(workspace.containsChannel(privateChannel.getId()));
    }

    @Test
    void revokingAccessOfLastMemberDeletesPrivateChannel() {
        twoMembersInPrivateChannel();
        workspace.revokeAccess(bob, privateChannel);

        workspace.revokeAccess(alice, privateChannel);

        assertDeleted(privateChannel);
    }

    @Test
    void removingLastMemberFromWorkspaceDeletesPrivateChannel() {
        twoMembersInPrivateChannel();
        workspace.leaveChannel(bob, privateChannel);

        workspace.removeProfile(alice);

        assertDeleted(privateChannel);
        assertTrue(workspace.containsChannel(publicChannel.getId()));
    }

    @Test
    void removingOneOfTwoMembersFromWorkspaceKeepsPrivateChannel() {
        twoMembersInPrivateChannel();

        workspace.removeProfile(alice);

        assertTrue(workspace.containsChannel(privateChannel.getId()));
    }

    @Test
    void isLastMemberOnlyForTheOnlyMember() {
        twoMembersInPrivateChannel();

        assertFalse(workspace.isLastMember(alice, privateChannel));
        assertTrue(workspace.isLastMember(alice, publicChannel));
        assertFalse(workspace.isLastMember(bob, publicChannel));

        workspace.leaveChannel(bob, privateChannel);

        assertTrue(workspace.isLastMember(alice, privateChannel));
    }

    @Test
    void isLastMemberIsFalseForCopyWithSameId() {
        twoMembersInPrivateChannel();
        workspace.leaveChannel(bob, privateChannel);

        assertFalse(workspace.isLastMember(new Profile("p1", "Fake"), privateChannel));
    }

    // --- getMembers ---

    // Alice, Bob and Carol all get access to the channel.
    private Profile addCarolAndGiveAllAccess() {
        Profile carol = new Profile("p3", "Carol");
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addProfile(carol);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(alice, publicChannel);
        workspace.joinChannel(bob, publicChannel);
        workspace.joinChannel(carol, publicChannel);
        return carol;
    }

    private static List<String> namesOf(List<ChannelMember> members) {
        return members.stream().map(member -> member.profile().getName()).toList();
    }

    @Test
    void getMembersGivesCorrectRoles() {
        Profile carol = addCarolAndGiveAllAccess();
        access.addFirstAdmin(alice, publicChannel);

        assertEquals(List.of(
                        new ChannelMember(alice, ChannelRole.ADMIN),
                        new ChannelMember(bob, ChannelRole.MEMBER),
                        new ChannelMember(carol, ChannelRole.MEMBER)),
                workspace.getMembers(publicChannel));
    }

    @Test
    void getMembersPutsAdminFirstEvenIfNameComesLater() {
        addCarolAndGiveAllAccess();
        access.addFirstAdmin(bob, publicChannel);

        assertEquals(List.of("Bob", "Alice", "Carol"), namesOf(workspace.getMembers(publicChannel)));
    }

    @Test
    void getMembersSortsEachGroupByName() {
        Profile carol = addCarolAndGiveAllAccess();
        access.addFirstAdmin(carol, publicChannel);
        workspace.promoteToAdmin(carol, alice, publicChannel);

        // admins: Alice, Carol (sorted), then members: Bob
        assertEquals(List.of("Alice", "Carol", "Bob"), namesOf(workspace.getMembers(publicChannel)));
    }

    @Test
    void getMembersSortsIgnoringCase() {
        Profile lowercase = new Profile("p3", "anna");
        workspace.addProfile(lowercase);
        workspace.addProfile(bob);
        workspace.addChannel(publicChannel);
        workspace.joinChannel(lowercase, publicChannel);
        workspace.joinChannel(bob, publicChannel);

        assertEquals(List.of("anna", "Bob"), namesOf(workspace.getMembers(publicChannel)));
    }

    @Test
    void getMembersLeavesOutProfileThatLostAccess() {
        addCarolAndGiveAllAccess();

        workspace.revokeAccess(bob, publicChannel);

        assertEquals(List.of("Alice", "Carol"), namesOf(workspace.getMembers(publicChannel)));
    }

    @Test
    void getMembersLeavesOutProfileThatLeftTheWorkspace() {
        addCarolAndGiveAllAccess();

        workspace.removeProfile(bob);

        assertEquals(List.of("Alice", "Carol"), namesOf(workspace.getMembers(publicChannel)));
    }

    @Test
    void getMembersLeavesOutProfileWithAccessToOtherChannelOnly() {
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addChannel(publicChannel);
        workspace.addChannel(privateChannel);
        workspace.joinChannel(alice, publicChannel);
        workspace.addProfileAccess(bob, privateChannel);

        assertEquals(List.of("Alice"), namesOf(workspace.getMembers(publicChannel)));
    }

    @Test
    void getMembersIsEmptyForChannelNobodyHasAccessTo() {
        workspace.addChannel(publicChannel);

        assertTrue(workspace.getMembers(publicChannel).isEmpty());
    }

    @Test
    void getMembersCannotBeModified() {
        addCarolAndGiveAllAccess();

        List<ChannelMember> members = workspace.getMembers(publicChannel);

        assertThrows(UnsupportedOperationException.class,
                () -> members.add(new ChannelMember(alice, ChannelRole.MEMBER)));
    }
}
