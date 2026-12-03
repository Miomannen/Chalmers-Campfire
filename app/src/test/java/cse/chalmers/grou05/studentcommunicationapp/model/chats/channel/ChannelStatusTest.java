package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ChannelStatusTest {

    @Test
    void activeCanBecomeArchivedOrDeleted() {
        assertTrue(ChannelStatus.ACTIVE.canChangeTo(ChannelStatus.ARCHIVED));
        assertTrue(ChannelStatus.ACTIVE.canChangeTo(ChannelStatus.DELETED));
        assertFalse(ChannelStatus.ACTIVE.canChangeTo(ChannelStatus.ACTIVE));
    }

    @Test
    void archivedCanOnlyBecomeDeleted() {
        assertTrue(ChannelStatus.ARCHIVED.canChangeTo(ChannelStatus.DELETED));
        assertFalse(ChannelStatus.ARCHIVED.canChangeTo(ChannelStatus.ACTIVE));
        assertFalse(ChannelStatus.ARCHIVED.canChangeTo(ChannelStatus.ARCHIVED));
    }

    @Test
    void deletedCannotChange() {
        for (ChannelStatus next : ChannelStatus.values()) {
            assertFalse(ChannelStatus.DELETED.canChangeTo(next));
        }
    }
}
