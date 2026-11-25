package cse.chalmers.grou05.studentcommunicationapp.model.users;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class ProfileTest {

    @Test
    void setNameChangesName() {
        Profile profile = new Profile("1", "Alice");

        profile.setName("Bob");

        assertEquals("Bob", profile.getName());
    }

    @Test
    void addAndRemoveTitle() {
        Profile profile = new Profile("1", "Alice");

        profile.addTitle("TA");
        profile.addTitle("Student");
        profile.removeTitle("TA");

        assertEquals(List.of("Student"), profile.getTitles());
    }

    @Test
    void addingSameTitleTwiceThrows() {
        Profile profile = new Profile("1", "Alice");
        profile.addTitle("TA");

        assertThrows(IllegalArgumentException.class, () -> profile.addTitle("TA"));
    }

    @Test
    void removingMissingTitleThrows() {
        Profile profile = new Profile("1", "Alice");

        assertThrows(IllegalArgumentException.class, () -> profile.removeTitle("TA"));
    }
}
