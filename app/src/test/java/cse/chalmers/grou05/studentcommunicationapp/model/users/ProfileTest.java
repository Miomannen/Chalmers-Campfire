package cse.chalmers.grou05.studentcommunicationapp.model.users;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ProfileTest {

    @Test
    void setNameChangesName() {
        Profile profile = new Profile("Alice");

        profile.setName("Bob");

        assertEquals("Bob", profile.getName());
    }

    @Test
    void addAndRemoveTitle() {
        Profile profile = new Profile("Alice");

        profile.addTitle("TA");
        profile.addTitle("Student");
        profile.removeTitle("TA");

        assertEquals(List.of("Student"), profile.getTitles());
    }

    @Test
    void addingSameTitleTwiceThrows() {
        Profile profile = new Profile("Alice");
        profile.addTitle("TA");

        assertThrows(IllegalArgumentException.class, () -> profile.addTitle("TA"));
    }

    @Test
    void removingMissingTitleThrows() {
        Profile profile = new Profile("Alice");

        assertThrows(IllegalArgumentException.class, () -> profile.removeTitle("TA"));
    }

    @Test
    void nameIsStripped() {
        Profile profile = new Profile("Alice");

        profile.setName("  Bob ");

        assertEquals("Bob", profile.getName());
    }

    @Test
    void emptyNameThrowsAndKeepsOldName() {
        Profile profile = new Profile("Alice");

        assertThrows(IllegalArgumentException.class, () -> profile.setName("   "));
        assertThrows(IllegalArgumentException.class, () -> profile.setName(null));
        assertThrows(IllegalArgumentException.class, () -> new Profile(""));
        assertEquals("Alice", profile.getName());
    }

    @Test
    void emptyTitleThrows() {
        Profile profile = new Profile("Alice");

        assertThrows(IllegalArgumentException.class, () -> profile.addTitle(" "));
        assertTrue(profile.getTitles().isEmpty());
    }

    @Test
    void setTitlesReplacesAllInOrder() {
        Profile profile = new Profile("Alice");
        profile.addTitle("TA");

        profile.setTitles(List.of(" Teacher", "Student"));

        assertEquals(List.of("Teacher", "Student"), profile.getTitles());
    }

    @Test
    void setTitlesTellsListeners() {
        Profile profile = new Profile("1", "Alice");
        int[] updates = {0};
        profile.addListener(() -> updates[0]++);

        profile.setTitles(List.of("TA"));

        assertEquals(1, updates[0]);
    }

    @Test
    void setTitlesWithDuplicateOrEmptyChangesNothing() {
        Profile profile = new Profile("Alice");
        profile.addTitle("TA");

        // "Student" and " Student" are the same title once the spaces are removed.
        assertThrows(IllegalArgumentException.class, () -> profile.setTitles(List.of("Student", " Student")));
        assertThrows(IllegalArgumentException.class, () -> profile.setTitles(List.of("Student", "")));
        assertEquals(List.of("TA"), profile.getTitles());
    }

    @Test
    void testHasIdNameInterface(){
        String firstName = "first";
        String secondName = "second";
        Profile primary = new Profile(firstName);
        Profile other = new Profile("other");

        assertNotNull(primary.getId());
        assertNotEquals(primary.getId(), other.getId());
        assertEquals(firstName, primary.getName());

        primary.setName(secondName);

        assertEquals(secondName, primary.getName());
    }
}
