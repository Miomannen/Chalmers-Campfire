package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.AbstractHasId;
import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.HasId;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileListener;

import java.time.LocalDateTime;

import java.util.List;
import java.util.Objects;

/** A message contains: <br>
 * <code>id, text body, sender, time and a list of files.</code><br>
 * The text or the list can be empty, but not both.*/
interface MessageMethods extends HasId{
    String getText();
    Profile getSender();
    LocalDateTime getTime();
    List<Attachment> getAttachments();
}

public final class Message extends AbstractHasId implements MessageMethods, ProfileListener {
    private final String message;
    private final Profile sender;
    private final LocalDateTime time;
    /** Unmodifiable, and Attachment is immutable, so the message stays immutable.*/
    private final List<Attachment> attachments;

    public Message(String message, Profile sender) {
        this(message, sender, List.of());
    }

    /** A message needs text, at least one file, or both. The text may be empty when there are files.*/
    public Message(String message, Profile sender, List<Attachment> attachments) {
        this(message, sender, attachments, LocalDateTime.now());
    }

    /**
     * A message sent at the given time, e.g. one read from the database, which was sent earlier.
     *
     * @throws IllegalArgumentException if there is neither text nor a file
     * @throws NullPointerException if the time is null
     */
    public Message(String message, Profile sender, List<Attachment> attachments, LocalDateTime time) {
        String text = message == null ? "" : message;
        List<Attachment> files = attachments == null ? List.of() : List.copyOf(attachments);
        if (text.isBlank() && files.isEmpty()) {
            throw new IllegalArgumentException("A message needs text or a file");
        }

        this.message = text;
        this.sender = sender;
        this.time = Objects.requireNonNull(time, "time");
        this.attachments = files;
        sender.addListener(this);
    }

    @Override
    public String getText() {
        return this.message;
    }

    @Override
    public Profile getSender() {
        return this.sender;
    }

    @Override
    public LocalDateTime getTime() {
        return this.time;
    }

    /** In the order they were picked. Empty when the message has no files.*/
    @Override
    public List<Attachment> getAttachments() {
        return attachments;
    }

    @Override
    public void updateOnProfileChange() {
        // Will have updateMessageListeners here to update the window for edited message or profile.
    }
}