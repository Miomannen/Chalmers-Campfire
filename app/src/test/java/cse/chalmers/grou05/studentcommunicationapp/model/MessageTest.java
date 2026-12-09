package cse.chalmers.grou05.studentcommunicationapp.model;

import java.util.ArrayList;
import java.util.List;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MessageTest {

    @Test
    void messageWithoutTitlesHasEmptyTitleList() {
        Message message = new Message("hej", "Alice");

        assertTrue(message.getSenderTitles().isEmpty());
    }

    @Test
    void senderTitlesAreCopiedWhenMessageIsCreated() {
        List<String> titles = new ArrayList<>(List.of("TA"));
        Message message = new Message("hej", "Alice", titles);

        titles.add("Student");

        assertEquals(List.of("TA"), message.getSenderTitles());
    }
}
