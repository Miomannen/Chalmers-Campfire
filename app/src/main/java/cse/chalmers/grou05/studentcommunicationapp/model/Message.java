package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.AbstractHasId;
import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.HasId;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileListener;

import java.time.LocalDateTime;



interface MessageMethods extends HasId {
    // A message contains, id, textbody, sender, time
    String getText();
    Profile getSender();
    LocalDateTime getTime();
}

public final class Message extends AbstractHasId implements MessageMethods, ProfileListener {


    private final String message;
    private final Profile sender;
    private final LocalDateTime time;



    public Message(String message, Profile sender) {
        // UUID så att varje meddelande har ett unikt id, även om två har samma text.
        this.message = message;
        this.sender = sender;
        this.time = LocalDateTime.now();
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

    @Override
    public void updateOnProfileChange() {
        // Will have updateMessageListeners Here
    }
}