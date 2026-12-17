package cse.chalmers.grou05.studentcommunicationapp.model;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * A file sent in a message: its name and a copy of its content. Immutable: the content is copied
 * both in and out, so the file can't change after it was sent.
 */
public final class Attachment {
    // The largest file that can be sent. TODO: agree on the limit in the group (issue #131).
    public static final long MAX_SIZE_BYTES = 10L * 1024 * 1024;

    private static final Set<String> IMAGE_EXTENSIONS = Set.of("png", "jpg", "jpeg", "gif", "bmp");

    private final String fileName;
    private final byte[] content;

    public Attachment(String fileName, byte[] content) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("A file needs a name");
        }
        Objects.requireNonNull(content, "content");
        checkSize(content.length);
        this.fileName = fileName.strip();
        this.content = content.clone();
    }

    /**Lets the size be checked before a large file is read into memory.*/
    public static void checkSize(long sizeInBytes) {
        if (sizeInBytes > MAX_SIZE_BYTES) {
            throw new IllegalArgumentException(
                    "The file is too large, the limit is " + MAX_SIZE_BYTES / (1024 * 1024) + " MB");
        }
    }

    public String getFileName() {
        return fileName;
    }

    public long getSize() {
        return content.length;
    }

    /** A copy, so the attachment stays the same whatever is done with it.*/
    public byte[] getContent() {
        return content.clone();
    }

    /** Decided from the file name's extension, e.g. "photo.PNG".*/
    public boolean isImage() {
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 && IMAGE_EXTENSIONS.contains(fileName.substring(dot + 1).toLowerCase(Locale.ROOT));
    }
}
