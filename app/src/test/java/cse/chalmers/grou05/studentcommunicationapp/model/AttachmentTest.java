package cse.chalmers.grou05.studentcommunicationapp.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AttachmentTest {
    @Test
    void holdsNameSizeAndContent() {
        Attachment attachment = new Attachment("notes.txt", new byte[]{1, 2, 3});

        assertEquals("notes.txt", attachment.getFileName());
        assertEquals(3, attachment.getSize());
        assertArrayEquals(new byte[]{1, 2, 3}, attachment.getContent());
    }

    @Test
    void theContentCantBeChangedFromOutside() {
        byte[] content = {1, 2, 3};
        Attachment attachment = new Attachment("notes.txt", content);

        content[0] = 9;
        attachment.getContent()[1] = 9;

        assertArrayEquals(new byte[]{1, 2, 3}, attachment.getContent());
    }

    @Test
    void anEmptyFileIsAllowed() {
        assertEquals(0, new Attachment("empty.txt", new byte[0]).getSize());
    }

    @Test
    void aFileNeedsAName() {
        assertThrows(IllegalArgumentException.class, () -> new Attachment(" ", new byte[1]));
        assertThrows(IllegalArgumentException.class, () -> new Attachment(null, new byte[1]));
    }

    @Test
    void aFileAtTheLimitIsAllowedButNotOneByteMore() {
        assertDoesNotThrow(() -> Attachment.checkSize(Attachment.MAX_SIZE_BYTES));
        assertThrows(IllegalArgumentException.class, () -> Attachment.checkSize(Attachment.MAX_SIZE_BYTES + 1));
    }

    @Test
    void tooLargeContentIsRejected() {
        byte[] tooLarge = new byte[(int) Attachment.MAX_SIZE_BYTES + 1];

        assertThrows(IllegalArgumentException.class, () -> new Attachment("huge.bin", tooLarge));
    }

    @Test
    void imagesAreKnownByTheirExtension() {
        assertTrue(new Attachment("photo.PNG", new byte[1]).isImage());
        assertTrue(new Attachment("cat.jpeg", new byte[1]).isImage());
        assertFalse(new Attachment("report.pdf", new byte[1]).isImage());
        assertFalse(new Attachment("README", new byte[1]).isImage());
    }
}
