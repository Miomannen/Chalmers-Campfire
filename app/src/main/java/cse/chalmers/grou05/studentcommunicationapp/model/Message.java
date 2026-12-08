package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.AbstractHasId;
import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.HasId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

interface MessageMethods extends HasId {
    // A message contains, id, textbody, sender, time
    String getText();
    String getSender();
    List<String> getSenderTitles();
    LocalDateTime getTime();
}

public final class Message extends AbstractHasId implements MessageMethods {
    private final String message;
    private final String sender;
    private final List<String> senderTitles;
    private final LocalDateTime time;

    public Message(String message, String sender) {
        this(message, sender, List.of());
    }

    // The sender's titles are copied when the message is created, just like the name,
    // so the message shows the titles the sender had when it was sent.
    public Message(String message, String sender, List<String> senderTitles) {
        // UUID så att varje meddelande har ett unikt id, även om två har samma text.
        this.message = message;
        this.sender = sender;
        this.senderTitles = List.copyOf(senderTitles);
        this.time = LocalDateTime.now();
    }

    @Override
    public String getText() {
        return this.message;
    }

    @Override
    public String getSender() {
        return this.sender;
    }

    @Override
    public List<String> getSenderTitles() {
        return this.senderTitles;
    }

    @Override
    public LocalDateTime getTime() {
        return this.time;
    }

}