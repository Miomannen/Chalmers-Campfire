package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class ChannelAccessTests {
    private ChannelAccess channelAccess;
    private Profile alice;
    private Profile bob;
    private Channel publicChannel;
    private Channel privateChannel;


    @BeforeEach
    void setUp() {
        channelAccess = new ChannelAccess();
        alice = new Profile("Alice");
        bob = new Profile("Bob");
        publicChannel = new Channel("general", true);
        privateChannel = new Channel("secret", false);
    }



    @Test
    void addingProfileDoseNotGiveChannelAccess(){
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfile(bob);

        assertTrue(channelAccess.getProfileAccess(bob).isEmpty());
    }

    @Test
    void addingProfileAccessGivesProfileAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);

        assertTrue(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removingChannelRemovesAccessToEveryone() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfileAccess(bob, publicChannel);
        channelAccess.removeChannel(publicChannel);

        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
        assertFalse(channelAccess.hasProfileAccess(bob, publicChannel));
    }

    @Test
    void removingProfileDoesntRemoveAccessToOtherChannels() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfileAccess(bob, publicChannel);
        channelAccess.removeProfile(bob);

        assertTrue(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removingProfileRemovesItsOwnAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);

        channelAccess.removeProfile(alice);

        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
        assertTrue(channelAccess.getProfileAccess(alice).isEmpty());
    }

    @Test
    void removedProfileHasNoAccessWhenAddedAgain() {
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);

        channelAccess.removeProfile(alice);
        channelAccess.addProfile(alice);

        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void joiningPublicChannelGivesAccess() {
        channelAccess.addProfile(alice);

        channelAccess.joinChannel(alice, publicChannel);

        assertTrue(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void joiningPrivateChannelThrowsAndGivesNoAccess() {
        channelAccess.addProfile(alice);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.joinChannel(alice, privateChannel));
        assertFalse(channelAccess.hasProfileAccess(alice, privateChannel));
    }

    @Test
    void inviterWithAccessGivesInviteeAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, privateChannel);

        channelAccess.inviteToChannel(alice, bob, privateChannel);

        assertTrue(channelAccess.hasProfileAccess(bob, privateChannel));
        assertTrue(channelAccess.hasProfileAccess(alice, privateChannel));
    }

    @Test
    void inviterWithoutAccessThrowsAndGivesNoAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.inviteToChannel(alice, bob, privateChannel));
        assertFalse(channelAccess.hasProfileAccess(bob, privateChannel));
    }

    @Test
    void unknownInviterThrowsAndGivesNoAccess() {
        channelAccess.addProfile(bob);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.inviteToChannel(alice, bob, privateChannel));
        assertFalse(channelAccess.hasProfileAccess(bob, privateChannel));
    }

    @Test
    void invitingNullProfileThrows() {
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, privateChannel);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.inviteToChannel(alice, null, privateChannel));
    }

    @Test
    void invitingToNullChannelThrows() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.inviteToChannel(alice, bob, null));
    }

    @Test
    void revokingAccessOnlyRemovesGivenChannel() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfileAccess(alice, privateChannel);
        channelAccess.addProfileAccess(bob, publicChannel);

        channelAccess.revokeAccess(alice, publicChannel);

        assertEquals(List.of(privateChannel), channelAccess.getProfileAccess(alice));
        assertTrue(channelAccess.hasProfileAccess(bob, publicChannel));
    }

    @Test
    void revokingAccessFromNullProfileThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.revokeAccess(null, publicChannel));
    }

    @Test
    void revokingAccessToNullChannelThrows() {
        channelAccess.addProfile(alice);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.revokeAccess(alice, null));
    }


    @Test
    void revokingAccessFromUnknownProfileThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.revokeAccess(alice, publicChannel));
    }

    @Test
    void permittedProfilesAreOnlyThoseWithAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, privateChannel);
        channelAccess.addProfileAccess(bob, publicChannel);

        assertEquals(List.of(alice), channelAccess.getPermittedProfiles(privateChannel));
    }

    @Test
    void channelWithoutMembersHasNoPermittedProfiles() {
        channelAccess.addProfile(alice);

        assertTrue(channelAccess.getPermittedProfiles(publicChannel).isEmpty());
    }

    @Test
    void addingAccessForUnknownProfileThrowsAndGivesNoAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.addProfileAccess(alice, publicChannel));
        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void joiningWithUnknownProfileThrowsAndGivesNoAccess() {
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.joinChannel(alice, publicChannel));
        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void invitingUnknownProfileThrowsAndGivesNoAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, privateChannel);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.inviteToChannel(alice, bob, privateChannel));
        assertFalse(channelAccess.hasProfileAccess(bob, privateChannel));
    }

    @Test
    void revokingAccessGivesFalseFromHasProfileAccess(){
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.revokeAccess(alice, publicChannel);

        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
    }


    // Alice is admin and Bob is a member of the private channel.
    private void setUpAdminAndMember() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, privateChannel);
        channelAccess.addProfileAccess(bob, privateChannel);
        channelAccess.addFirstAdmin(alice, privateChannel);
    }

    @Test
    void newMembersAreNotAdmins() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.joinChannel(alice, publicChannel);
        channelAccess.inviteToChannel(alice, bob, publicChannel);

        assertFalse(channelAccess.isAdmin(alice, publicChannel));
        assertFalse(channelAccess.isAdmin(bob, publicChannel));
    }

    @Test
    void unknownProfileAndNullAreNotAdmins() {
        assertFalse(channelAccess.isAdmin(alice, publicChannel));
        assertFalse(channelAccess.isAdmin(null, publicChannel));
        assertFalse(channelAccess.isAdmin(alice, null));
    }

    @Test
    void firstAdminIsAdminAndKeepsAccess() {
        setUpAdminAndMember();

        assertTrue(channelAccess.isAdmin(alice, privateChannel));
        assertTrue(channelAccess.hasProfileAccess(alice, privateChannel));
        assertFalse(channelAccess.isAdmin(bob, privateChannel));
    }

    @Test
    void firstAdminMustBeMember() {
        channelAccess.addProfile(alice);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.addFirstAdmin(alice, privateChannel));
        assertFalse(channelAccess.hasProfileAccess(alice, privateChannel));
    }

    @Test
    void firstAdminCannotBeAddedWhenChannelHasAdmin() {
        setUpAdminAndMember();

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.addFirstAdmin(bob, privateChannel));
        assertFalse(channelAccess.isAdmin(bob, privateChannel));
    }

    @Test
    void adminCanPromoteMember() {
        setUpAdminAndMember();

        channelAccess.promoteToAdmin(alice, bob, privateChannel);

        assertTrue(channelAccess.isAdmin(bob, privateChannel));
        assertTrue(channelAccess.isAdmin(alice, privateChannel));
    }

    @Test
    void memberCannotPromoteAnyone() {
        setUpAdminAndMember();
        Profile carl = new Profile("p3", "Carl");
        channelAccess.addProfile(carl);
        channelAccess.addProfileAccess(carl, privateChannel);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.promoteToAdmin(bob, bob, privateChannel));
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.promoteToAdmin(bob, carl, privateChannel));
        assertFalse(channelAccess.isAdmin(bob, privateChannel));
        assertFalse(channelAccess.isAdmin(carl, privateChannel));
    }

    @Test
    void unknownProfileCannotPromote() {
        setUpAdminAndMember();
        Profile stranger = new Profile("p3", "Stranger");

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.promoteToAdmin(stranger, bob, privateChannel));
        assertFalse(channelAccess.isAdmin(bob, privateChannel));
    }

    @Test
    void profileWithoutAccessCannotBePromoted() {
        setUpAdminAndMember();
        Profile carl = new Profile("p3", "Carl");
        channelAccess.addProfile(carl);

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.promoteToAdmin(alice, carl, privateChannel));
        assertFalse(channelAccess.isAdmin(carl, privateChannel));
        assertFalse(channelAccess.hasProfileAccess(carl, privateChannel));
    }

    @Test
    void promotingNullThrows() {
        setUpAdminAndMember();

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.promoteToAdmin(alice, null, privateChannel));
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.promoteToAdmin(null, bob, privateChannel));
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.promoteToAdmin(alice, bob, null));
    }

    @Test
    void adminOfOneChannelIsNotAdminOfAnother() {
        setUpAdminAndMember();
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfileAccess(bob, publicChannel);

        assertFalse(channelAccess.isAdmin(alice, publicChannel));
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.promoteToAdmin(alice, bob, publicChannel));
    }

    @Test
    void adminWhoIsInvitedAgainIsStillAdmin() {
        setUpAdminAndMember();

        channelAccess.inviteToChannel(bob, alice, privateChannel);

        assertTrue(channelAccess.isAdmin(alice, privateChannel));
    }

    @Test
    void adminRoleIsLostWithAccess() {
        setUpAdminAndMember();

        channelAccess.revokeAccess(alice, privateChannel);
        channelAccess.inviteToChannel(bob, alice, privateChannel);

        assertTrue(channelAccess.hasProfileAccess(alice, privateChannel));
        assertFalse(channelAccess.isAdmin(alice, privateChannel));
    }

    // --- seeing channels ---

    @Test
    void everyProfileCanSeePublicChannelsWithoutJoining() {
        channelAccess.addProfile(alice);

        assertTrue(channelAccess.canSee(alice, publicChannel));
    }

    @Test
    void onlyProfilesWithAccessCanSeePrivateChannels() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, privateChannel);

        assertTrue(channelAccess.canSee(alice, privateChannel));
        assertFalse(channelAccess.canSee(bob, privateChannel));
    }

    @Test
    void unknownOrMissingProfileCanSeeNothing() {
        assertFalse(channelAccess.canSee(alice, publicChannel));
        assertFalse(channelAccess.canSee(null, publicChannel));
        assertFalse(channelAccess.canSee(alice, null));
    }

    // --- a different object with the same id as a profile in the space ---
    @Test
    void addingAccessForCopyWithSameIdThrowsAndGivesNoAccess() {
        channelAccess.addProfile(alice);
        Profile copy = new Profile("p1", "Fake");

        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.addProfileAccess(copy, publicChannel));
        assertTrue(channelAccess.getPermittedProfiles(publicChannel).isEmpty());
    }

    @Test
    void addingAccessForNullProfileThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> channelAccess.addProfileAccess(null, publicChannel));
    }

    @Test
    void copyWithSameIdCanSeeNothing() {
        channelAccess.addProfile(alice);
        Profile copy = new Profile("p1", "Fake");

        assertTrue(channelAccess.canSee(alice, publicChannel));
        assertFalse(channelAccess.canSee(copy, publicChannel));
    }

    @Test
    void removingCopyWithSameIdThrowsAndKeepsRealProfile() {
        alice = new Profile("p1", "Alice");
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);
        Profile copy = new Profile("p1", "Fake");

        assertThrows(IllegalArgumentException.class, () -> channelAccess.removeProfile(copy));
        assertTrue(channelAccess.containsProfile("p1"));
        assertTrue(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removingNullProfileThrows() {
        assertThrows(IllegalArgumentException.class, () -> channelAccess.removeProfile(null));
    }
}
