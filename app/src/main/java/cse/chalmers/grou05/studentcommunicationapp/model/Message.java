package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

interface MessageMethods {
    // A message contains, id, text body, sender, time
    String getId();
    String getText();
    Profile getSender();
    LocalDateTime getTime();
}

public final class Message implements MessageMethods {

    private final String id;
    private final String message;
    private final Profile sender;
    private final LocalDateTime time;

//    public Message(String message, Profile sender) {
//
//        this(message, sender);
//    }

    // The sender's titles are copied when the message is created, just like the name,
    // so the message shows the titles the sender had when it was sent.
    public Message(String message, Profile sender) {
        // UUID så att varje meddelande har ett unikt id, även om två har samma text.
        this.id = UUID.randomUUID().toString();
        this.message = message;
        this.sender = sender;
        this.time = LocalDateTime.now();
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

}