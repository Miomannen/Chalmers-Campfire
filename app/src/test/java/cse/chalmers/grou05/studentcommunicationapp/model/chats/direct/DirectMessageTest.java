package cse.chalmers.grou05.studentcommunicationapp.model.chats.direct;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DirectMessageTest {
    private final Profile alice = new Profile("p1", "Alice");
    private final Profile bob = new Profile("p2", "Bob");
    private final DirectMessage directMessage = new DirectMessage(alice, bob);

    @Test
    void bothProfilesAreParticipants() {
        assertTrue(directMessage.isParticipant(alice));
        assertTrue(directMessage.isParticipant(bob));
    }

    @Test
    void othersAndCopiesWithSameIdAreNotParticipants() {
        assertFalse(directMessage.isParticipant(new Profile("p3", "Carol")));
        assertFalse(directMessage.isParticipant(new Profile("p1", "Fake Alice")));
        assertFalse(directMessage.isParticipant(null));
    }

    @Test
    void otherIsTheOtherProfile() {
        assertSame(bob, directMessage.getOther(alice));
        assertSame(alice, directMessage.getOther(bob));
    }

    @Test
    void otherThrowsForSomeoneOutside() {
        assertThrows(IllegalArgumentException.class, () -> directMessage.getOther(new Profile("p3", "Carol")));
        assertThrows(IllegalArgumentException.class, () -> directMessage.getOther(null));
    }

    @Test
    void eachDirectMessageHasItsOwnIdAndChatLog() {
        DirectMessage another = new DirectMessage(alice, bob);

        assertNotEquals(directMessage.getId(), another.getId());
        assertNotSame(directMessage.getChatlog(), another.getChatlog());
    }
}
