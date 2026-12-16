package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChannelRegistryTest {
    private HandlesChannels registry;
    private Channel general;
    private Channel random;

    @BeforeEach
    void setUp() {
        registry = new ChannelRegistry();
        general = new Channel("c1", "General", true);
        random = new Channel("c2", "Random", false);
        registry.addChannel(general);
        registry.addChannel(random);
    }

    @Test
    void channelIsFoundById() {
        assertTrue(registry.containsChannel("c1"));
        assertSame(general, registry.getChannel("c1"));
        assertFalse(registry.containsChannel("unknown"));
    }

    @Test
    void newChannelIsActive() {
        assertEquals(ChannelStatus.ACTIVE, registry.getStatus("c1"));
        assertEquals(List.of(general, random), registry.getActiveChannels());
        assertTrue(registry.getArchivedChannels().isEmpty());
    }

    @Test
    void activeChannelCanBeArchived() {
        registry.archiveChannel("c1");

        assertEquals(ChannelStatus.ARCHIVED, registry.getStatus("c1"));
        assertEquals(List.of(random), registry.getActiveChannels());
        assertEquals(List.of(general), registry.getArchivedChannels());
    }

    @Test
    void activeChannelCanBeDeleted() {
        registry.deleteChannel("c1");

        assertEquals(ChannelStatus.DELETED, registry.getStatus("c1"));
    }

    @Test
    void archivedChannelCanBeDeleted() {
        registry.archiveChannel("c1");

        registry.deleteChannel("c1");

        assertEquals(ChannelStatus.DELETED, registry.getStatus("c1"));
    }

    @Test
    void archivedChannelCannotBeArchivedAgain() {
        registry.archiveChannel("c1");

        assertThrows(IllegalStateException.class, () -> registry.archiveChannel("c1"));
        assertEquals(ChannelStatus.ARCHIVED, registry.getStatus("c1"));
    }

    @Test
    void deletedChannelCannotBeArchived() {
        registry.deleteChannel("c1");

        assertThrows(IllegalStateException.class, () -> registry.archiveChannel("c1"));
        assertEquals(ChannelStatus.DELETED, registry.getStatus("c1"));
    }

    @Test
    void deletedChannelCannotBeDeletedAgain() {
        registry.deleteChannel("c1");

        assertThrows(IllegalStateException.class, () -> registry.deleteChannel("c1"));
    }

    @Test
    void deletedChannelIsInNeitherListButIsKept() {
        registry.deleteChannel("c1");

        assertEquals(List.of(random), registry.getActiveChannels());
        assertTrue(registry.getArchivedChannels().isEmpty());
        assertTrue(registry.containsChannel("c1"));
        assertSame(general, registry.getChannel("c1"));
    }

    @Test
    void listsCannotBeModified() {
        assertThrows(UnsupportedOperationException.class, () -> registry.getActiveChannels().clear());
        assertThrows(UnsupportedOperationException.class, () -> registry.getArchivedChannels().add(general));
    }

    @Test
    void nameOfActiveChannelIsTaken() {
        assertTrue(registry.isNameTaken("General"));
        assertFalse(registry.isNameTaken("Other"));
    }

    @Test
    void nameComparisonIgnoresCaseAndSurroundingSpaces() {
        registry.addChannel(new Channel("c3", "  Labs ", true));

        assertTrue(registry.isNameTaken("  gENERAL "));
        assertTrue(registry.isNameTaken("labs"));
    }

    @Test
    void nameOfArchivedChannelIsTaken() {
        registry.archiveChannel("c1");

        assertTrue(registry.isNameTaken("General"));
    }

    @Test
    void nameOfDeletedChannelIsFree() {
        registry.deleteChannel("c1");

        assertFalse(registry.isNameTaken("General"));
    }

    @Test
    void nameIsTakenIfOneOfTheChannelsWithThatNameIsNotDeleted() {
        registry.deleteChannel("c1");
        registry.addChannel(new Channel("c3", "General", true));

        assertTrue(registry.isNameTaken("General"));
    }

    @Test
    void renamingChannelChangesWhichNameIsTaken() {
        general.setName("News");

        assertTrue(registry.isNameTaken("News"));
        assertFalse(registry.isNameTaken("General"));
    }

    @Test
    void unknownIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> registry.getChannel("unknown"));
        assertThrows(IllegalArgumentException.class, () -> registry.getStatus("unknown"));
        assertThrows(IllegalArgumentException.class, () -> registry.archiveChannel("unknown"));
        assertThrows(IllegalArgumentException.class, () -> registry.deleteChannel("unknown"));
    }

    @Test
    void duplicateIdThrowsAndKeepsOriginal() {
        Channel duplicate = new Channel("c1", "Other", true);

        assertThrows(IllegalArgumentException.class, () -> registry.addChannel(duplicate));
        assertSame(general, registry.getChannel("c1"));
    }

    @Test
    void idOfDeletedChannelCannotBeReused() {
        registry.deleteChannel("c1");

        assertThrows(IllegalArgumentException.class, () -> registry.addChannel(general));
        assertEquals(ChannelStatus.DELETED, registry.getStatus("c1"));
    }

    @Test
    void nullArgumentsThrow() {
        Channel channelWithoutId = new Channel(null, "Other", true);

        assertThrows(NullPointerException.class, () -> registry.addChannel(null));
        assertThrows(NullPointerException.class, () -> registry.addChannel(channelWithoutId));
        assertThrows(NullPointerException.class, () -> registry.isNameTaken(null));
    }

    // --- searching ---

    @Test
    void searchMatchesPartOfTheNameIgnoringCaseAndSpaces() {
        assertEquals(List.of(general), registry.searchActiveChannels("  GEN "));
        assertEquals(List.of(random), registry.searchActiveChannels("ndo"));
        assertTrue(registry.searchActiveChannels("missing").isEmpty());
    }

    @Test
    void emptySearchReturnsEveryActiveChannel() {
        assertEquals(List.of(general, random), registry.searchActiveChannels(""));
        assertEquals(List.of(general, random), registry.searchActiveChannels("   "));
    }

    @Test
    void searchSkipsArchivedAndDeletedChannels() {
        Channel old = new Channel("c3", "General old", true);
        registry.addChannel(old);

        registry.archiveChannel("c1");
        registry.deleteChannel("c3");

        assertTrue(registry.searchActiveChannels("general").isEmpty());
    }

    @Test
    void searchFindsRenamedChannelByItsNewName() {
        general.setName("Announcements");

        assertEquals(List.of(general), registry.searchActiveChannels("announce"));
        assertTrue(registry.searchActiveChannels("general").isEmpty());
    }

    @Test
    void searchWithNullQueryThrows() {
        assertThrows(NullPointerException.class, () -> registry.searchActiveChannels(null));
    }
}
