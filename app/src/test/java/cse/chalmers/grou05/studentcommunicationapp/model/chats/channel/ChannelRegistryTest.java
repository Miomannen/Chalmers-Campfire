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
    private String generalId;
    private String randomId;

    @BeforeEach
    void setUp() {
        registry = new ChannelRegistry();
        general = new Channel("General", true);
        random = new Channel("Random", false);
        registry.addChannel(general);
        registry.addChannel(random);
        generalId = general.getId();
        randomId = random.getId();
    }

    @Test
    void channelIsFoundById() {
        assertTrue(registry.containsChannel(generalId));
        assertSame(general, registry.getChannel(generalId));
        assertFalse(registry.containsChannel("unknown"));
    }

    @Test
    void newChannelIsActive() {
        assertEquals(ChannelStatus.ACTIVE, registry.getStatus(generalId));
        assertEquals(List.of(general, random), registry.getActiveChannels());
        assertTrue(registry.getArchivedChannels().isEmpty());
    }

    @Test
    void activeChannelCanBeArchived() {
        registry.archiveChannel(generalId);

        assertEquals(ChannelStatus.ARCHIVED, registry.getStatus(generalId));
        assertEquals(List.of(random), registry.getActiveChannels());
        assertEquals(List.of(general), registry.getArchivedChannels());
    }

    @Test
    void activeChannelCanBeDeleted() {
        registry.deleteChannel(generalId);

        assertEquals(ChannelStatus.DELETED, registry.getStatus(generalId));
    }

    @Test
    void archivedChannelCanBeDeleted() {
        registry.archiveChannel(generalId);

        registry.deleteChannel(generalId);

        assertEquals(ChannelStatus.DELETED, registry.getStatus(generalId));
    }

    @Test
    void archivedChannelCannotBeArchivedAgain() {
        registry.archiveChannel(generalId);

        assertThrows(IllegalStateException.class, () -> registry.archiveChannel(generalId));
        assertEquals(ChannelStatus.ARCHIVED, registry.getStatus(generalId));
    }

    @Test
    void deletedChannelCannotBeArchived() {
        registry.deleteChannel(generalId);

        assertThrows(IllegalStateException.class, () -> registry.archiveChannel(generalId));
        assertEquals(ChannelStatus.DELETED, registry.getStatus(""));
    }

    @Test
    void deletedChannelCannotBeDeletedAgain() {
        registry.deleteChannel(generalId);

        assertThrows(IllegalStateException.class, () -> registry.deleteChannel(generalId));
    }

    @Test
    void deletedChannelIsInNeitherListButIsKept() {
        registry.deleteChannel(generalId);

        assertEquals(List.of(random), registry.getActiveChannels());
        assertTrue(registry.getArchivedChannels().isEmpty());
        assertTrue(registry.containsChannel(generalId));
        assertSame(general, registry.getChannel(generalId));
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
        registry.addChannel(new Channel("  Labs ", true));

        assertTrue(registry.isNameTaken("  gENERAL "));
        assertTrue(registry.isNameTaken("labs"));
    }

    @Test
    void nameOfArchivedChannelIsTaken() {
        registry.archiveChannel(generalId);

        assertTrue(registry.isNameTaken("General"));
    }

    @Test
    void nameOfDeletedChannelIsFree() {
        registry.deleteChannel(generalId);

        assertFalse(registry.isNameTaken("General"));
    }

    @Test
    void nameIsTakenIfOneOfTheChannelsWithThatNameIsNotDeleted() {
        registry.deleteChannel(generalId);
        registry.addChannel(new Channel("General", true));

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

    /**
     *
     * No way to inject id into Channel with new implementation
    @Test
    void duplicateIdThrowsAndKeepsOriginal() {
        Channel duplicate = new Channel(generalId, "Other", true);

        assertThrows(IllegalArgumentException.class, () -> registry.addChannel(duplicate));
        assertSame(general, registry.getChannel(generalId));
    }
     **/

    @Test
    void idOfDeletedChannelCannotBeReused() {
        registry.deleteChannel(generalId);

        assertThrows(IllegalArgumentException.class, () -> registry.addChannel(general));
        assertEquals(ChannelStatus.DELETED, registry.getStatus(generalId));
    }

/**
 *
 * No way to inject id into Channel with new implementation
    @Test
    void nullArgumentsThrow() {
        Channel channelWithoutId = new Channel(null, "Other", true);

        assertThrows(NullPointerException.class, () -> registry.addChannel(null));
        assertThrows(NullPointerException.class, () -> registry.addChannel(channelWithoutId));
        assertThrows(NullPointerException.class, () -> registry.isNameTaken(null));
    }
    **/
}
