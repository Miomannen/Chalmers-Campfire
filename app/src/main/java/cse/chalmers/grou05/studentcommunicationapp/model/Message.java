package cse.chalmers.grou05.studentcommunicationapp.model;

import java.time.LocalDateTime;
import java.util.UUID;

interface MessageMethods {
    // A message contains, id, textbody, sender, time
    String getId();
    String getText();
    String getSender();
    LocalDateTime getTime();
}

public class Message implements MessageMethods {

    private final String id;
    String message;
    String sender;
    LocalDateTime time;
    
    public Message(String message, String sender) {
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
    public String getSender() {
        return this.sender;
    }

    @Override 
    public LocalDateTime getTime() {
        return this.time;
    }

}
    