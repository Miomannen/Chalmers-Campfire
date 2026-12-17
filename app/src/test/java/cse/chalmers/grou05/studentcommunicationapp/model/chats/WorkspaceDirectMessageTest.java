package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessage;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorkspaceDirectMessageTest {
    private Workspace workspace;
    private Profile alice;
    private Profile bob;
    private Profile carol;

    @BeforeEach
    void setUp() {
        workspace = new Workspace("w1", "TDA367");
        alice = new Profile("p1", "Alice");
        bob = new Profile("p2", "Bob");
        carol = new Profile("p3", "Carol");
        workspace.addProfile(alice);
        workspace.addProfile(bob);
        workspace.addProfile(carol);
    }

    @Test
    void createdDirectMessageIsFoundInEitherOrder() {
        DirectMessage created = workspace.createDirectMessage(alice, bob);

        assertSame(created, workspace.getDirectMessage(alice, bob).orElseThrow());
        assertSame(created, workspace.getDirectMessage(bob, alice).orElseThrow());
    }

    @Test
    void getOrCreateStartsADirectMessageTheFirstTime() {
        DirectMessage created = workspace.getOrCreateDirectMessage(alice, bob);

        assertSame(created, workspace.getDirectMessage(alice, bob).orElseThrow());
    }

    @Test
    void getOrCreateReturnsTheExistingDirectMessageInEitherOrder() {
        DirectMessage created = workspace.createDirectMessage(alice, bob);

        assertSame(created, workspace.getOrCreateDirectMessage(alice, bob));
        assertSame(created, workspace.getOrCreateDirectMessage(bob, alice));
        assertEquals(1, workspace.getDirectMessages(alice).size());
    }

    @Test
    void getOrCreateThrowsForProfileOutsideTheWorkspace() {
        assertThrows(IllegalArgumentException.class,
                () -> workspace.getOrCreateDirectMessage(alice, new Profile("p4", "Dave")));
    }

    @Test
    void getIsEmptyBeforeADirectMessageIsCreated() {
        assertTrue(workspace.getDirectMessage(alice, bob).isEmpty());
        assertTrue(workspace.getDirectMessages(alice).isEmpty());
    }

    @Test
    void getIsEmptyForProfilesOutsideTheWorkspace() {
        workspace.createDirectMessage(alice, bob);

        assertTrue(workspace.getDirectMessage(alice, new Profile("p4", "Dave")).isEmpty());
        assertTrue(workspace.getDirectMessage(alice, null).isEmpty());
    }

    @Test
    void creatingTheSamePairTwiceThrows() {
        workspace.createDirectMessage(alice, bob);

        assertThrows(IllegalArgumentException.class, () -> workspace.createDirectMessage(alice, bob));
        assertThrows(IllegalArgumentException.class, () -> workspace.createDirectMessage(bob, alice));
        assertEquals(1, workspace.getDirectMessages(alice).size());
    }

    @Test
    void otherPairsGetTheirOwnDirectMessage() {
        DirectMessage aliceAndBob = workspace.createDirectMessage(alice, bob);
        DirectMessage aliceAndCarol = workspace.createDirectMessage(alice, carol);

        assertNotSame(aliceAndBob, aliceAndCarol);
        assertNotSame(aliceAndBob.getChatlog(), aliceAndCarol.getChatlog());
    }

    @Test
    void onlyTheTwoProfilesTakePart() {
        DirectMessage directMessage = workspace.createDirectMessage(alice, bob);

        assertTrue(directMessage.isParticipant(alice));
        assertTrue(directMessage.isParticipant(bob));
        assertFalse(directMessage.isParticipant(carol));
    }

    @Test
    void directMessagesOfAProfileAreTheOnesItTakesPartIn() {
        DirectMessage aliceAndBob = workspace.createDirectMessage(alice, bob);
        DirectMessage carolAndAlice = workspace.createDirectMessage(carol, alice);

        assertEquals(List.of(aliceAndBob, carolAndAlice), workspace.getDirectMessages(alice));
        assertEquals(List.of(aliceAndBob), workspace.getDirectMessages(bob));
        assertEquals(List.of(carolAndAlice), workspace.getDirectMessages(carol));
    }

    @Test
    void newProfileHasNoDirectMessages() {
        assertTrue(workspace.getDirectMessages(alice).isEmpty());
    }

    @Test
    void profileOutsideTheWorkspaceHasNoDirectMessages() {
        workspace.createDirectMessage(alice, bob);

        assertTrue(workspace.getDirectMessages(new Profile("p4", "Dave")).isEmpty());
        assertTrue(workspace.getDirectMessages(null).isEmpty());
    }

    @Test
    void directMessagesAreNotChannels() {
        Channel general = new Channel("c1", "general", true);
        workspace.addChannel(general);

        DirectMessage directMessage = workspace.createDirectMessage(alice, bob);

        assertEquals(List.of(general), workspace.getAllChannels());
        assertTrue(workspace.getArchivedChannels().isEmpty());
        assertTrue(workspace.searchChannels(alice, "bob").isEmpty());
        assertFalse(workspace.containsChannel(directMessage.getId()));
        assertTrue(workspace.getProfileAccess(alice).isEmpty());
    }

    @Test
    void throwsIfAProfileIsNotInTheWorkspace() {
        Profile outsider = new Profile("p4", "Dave");

        assertThrows(IllegalArgumentException.class, () -> workspace.createDirectMessage(alice, outsider));
        assertThrows(IllegalArgumentException.class, () -> workspace.createDirectMessage(outsider, alice));
        assertThrows(IllegalArgumentException.class, () -> workspace.createDirectMessage(alice, null));
    }

    // E.g. a profile loaded again from the database: the same id is the same profile.
    @Test
    void aProfileWithTheSameIdGetsTheSameDirectMessage() {
        DirectMessage directMessage = workspace.createDirectMessage(alice, bob);

        assertSame(directMessage, workspace.getDirectMessage(new Profile("p2", "Bob"), alice).orElseThrow());
    }

    @Test
    void throwsForTheSameProfileTwice() {
        assertThrows(IllegalArgumentException.class, () -> workspace.createDirectMessage(alice, alice));
        assertTrue(workspace.getDirectMessages(alice).isEmpty());
    }
}
