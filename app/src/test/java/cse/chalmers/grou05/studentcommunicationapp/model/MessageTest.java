package cse.chalmers.grou05.studentcommunicationapp.model;

import java.util.List;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {
    private final Profile alice = new Profile("a", "Alice");
    private final Profile bob = new Profile("b", "Bob");
    private final String text = "Test";

    @Test
    void canGetProfileFromMessage(){
        Message m1 = new Message(text, alice);
        Message m2 = new Message(text, bob);

        assertEquals(alice.getId(), m1.getSender().getId());
        assertEquals(bob.getId(), m2.getSender().getId());
        assertNotEquals(m1.getSender().getId(), m2.getSender().getId());
    }

    @Test
    void canGetTitlesFromSenderInMessage(){
        Message m = new Message(text, alice);
        String title = "Title";
        assertTrue(m.getSender().getTitles().isEmpty());

        alice.addTitle(title);

        assertEquals(List.of(title), m.getSender().getTitles());
    }


}
