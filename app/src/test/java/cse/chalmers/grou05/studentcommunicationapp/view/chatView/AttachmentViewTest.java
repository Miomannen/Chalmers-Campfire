package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AttachmentViewTest {
    @Test
    void sizesAreShownInTheirUnit() {
        assertEquals("0 B", AttachmentView.formatSize(0));
        assertEquals("1023 B", AttachmentView.formatSize(1023));
        assertEquals("1 KB", AttachmentView.formatSize(1024));
        assertEquals("14 KB", AttachmentView.formatSize(14 * 1024 + 100));
        assertEquals("2.5 MB", AttachmentView.formatSize(5 * 1024 * 1024 / 2));
    }
}
