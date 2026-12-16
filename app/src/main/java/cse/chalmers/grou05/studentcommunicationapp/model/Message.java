package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileListener;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

interface MessageMethods {
    // A message contains id, text body, sender, time and a list of files.
    // The text or the list can be empty, but not both.
    String getId();
    String getText();
    Profile getSender();
    LocalDateTime getTime();
    List<Attachment> getAttachments();
}

public final class Message implements MessageMethods, ProfileListener {

    private final String id;
    private final String message;
    private final Profile sender;
    private final LocalDateTime time;
    // Unmodifiable, and Attachment is immutable, so the message stays immutable.
    private final List<Attachment> attachments;

    public Message(String message, Profile sender) {
        this(message, sender, List.of());
    }

    // A message needs text, at least one file, or both. The text may be empty when there are files.
    public Message(String message, Profile sender, List<Attachment> attachments) {
        String text = message == null ? "" : message;
        List<Attachment> files = attachments == null ? List.of() : List.copyOf(attachments);
        if (text.isBlank() && files.isEmpty()) {
            throw new IllegalArgumentException("A message needs text or a file");
        }
        // UUID så att varje meddelande har ett unikt id, även om två har samma text.
        this.id = UUID.randomUUID().toString();
        this.message = text;
        this.sender = sender;
        this.time = LocalDateTime.now();
        this.attachments = files;
        sender.addListener(this);
    }

    @Override
    public String getId() {
        return this.id;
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

    @Override
    // In the order they were picked. Empty when the message has no files.
    public List<Attachment> getAttachments() {
        return attachments;
    }

    @Override
    public void updateOnProfileChange() {
        // Will have updateMessageListeners Here
    }
}