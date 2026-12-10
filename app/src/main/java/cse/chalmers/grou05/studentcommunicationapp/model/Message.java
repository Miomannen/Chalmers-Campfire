package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileListener;

import java.time.LocalDateTime;
import java.util.UUID;

interface MessageMethods {
    // A message contains, id, text body, sender, time
    String getId();
    String getText();
    Profile getSender();
    LocalDateTime getTime();
}

public final class Message implements MessageMethods, ProfileListener {

    private final String id;
    private final String message;
    private final Profile sender;
    private final LocalDateTime time;



    public Message(String message, Profile sender) {
        // UUID så att varje meddelande har ett unikt id, även om två har samma text.
        this.id = UUID.randomUUID().toString();
        this.message = message;
        this.sender = sender;
        this.time = LocalDateTime.now();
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
    public void updateOnProfileChange() {
        // Will have updateMessageListeners Here
    }
}