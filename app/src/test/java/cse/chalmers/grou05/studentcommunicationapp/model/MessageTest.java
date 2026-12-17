package cse.chalmers.grou05.studentcommunicationapp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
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

    // --- files ---

    @Test
    void aMessageWithoutFilesHasNoAttachments() {
        assertTrue(new Message(text, alice).getAttachments().isEmpty());
    }

    @Test
    void aMessageCanHaveTextAndSeveralFiles() {
        Attachment first = new Attachment("notes.txt", new byte[]{1});
        Attachment second = new Attachment("photo.png", new byte[]{2});

        Message message = new Message(text, alice, List.of(first, second));

        assertEquals(text, message.getText());
        assertEquals(List.of(first, second), message.getAttachments());
    }

    @Test
    void aMessageCanHaveFilesAndNoText() {
        Message message = new Message("", alice, List.of(new Attachment("photo.png", new byte[]{1})));

        assertEquals("", message.getText());
        assertEquals(1, message.getAttachments().size());
    }

    @Test
    void aMessageNeedsTextOrAFile() {
        assertThrows(IllegalArgumentException.class, () -> new Message("", alice, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Message("", alice, null));
        assertThrows(IllegalArgumentException.class, () -> new Message("  ", alice));
        assertThrows(IllegalArgumentException.class, () -> new Message(null, alice));
    }

    // The message keeps its own copy of the list, so it can't be changed afterwards.
    @Test
    void theFilesCantBeChangedAfterwards() {
        List<Attachment> files = new ArrayList<>(List.of(new Attachment("a.txt", new byte[]{1})));
        Message message = new Message("", alice, files);

        files.add(new Attachment("b.txt", new byte[]{2}));

        assertEquals(1, message.getAttachments().size());
        assertThrows(UnsupportedOperationException.class,
                () -> message.getAttachments().add(new Attachment("c.txt", new byte[]{3})));
    }

    // E.g. a message read from the database, which was sent earlier.
    @Test
    public void aMessageCanBeGivenTheTimeItWasSent() {
        LocalDateTime sent = LocalDateTime.of(2026, 12, 1, 9, 30);

        Message message = new Message("hej", alice, List.of(), sent);

        assertEquals(sent, message.getTime());
        assertThrows(NullPointerException.class, () -> new Message("hej", alice, List.of(), null));
    }
}
