package app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.model;

import java.time.LocalDateTime;

interface MessageMethods {
    // A message contains, textbody, sender, time
    String getText();
    String getSender();
    LocalDateTime getTime();
}

public class Message implements MessageMethods {

    String message;
    String sender;
    LocalDateTime time;
    
    public Message(String message, String sender) {
        this.message = message;
        this.sender = sender;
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
    public LocalDateTime getTime() {
        return this.time;
    }

}
    