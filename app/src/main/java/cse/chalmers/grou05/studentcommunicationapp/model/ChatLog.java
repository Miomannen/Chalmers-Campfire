package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

interface Conversations {
    List<Message> getMessages(); 
    void addMessage(Message message);
}

public class ChatLog implements Conversations {

    private final List<Message> messages;

    public ChatLog() {
        this.messages = new ArrayList<>();
    }

    @Override
    public List<Message> getMessages() {
        return List.copyOf(this.messages);
    }

    @Override
    public void addMessage(Message message) {
        this.messages.add(Objects.requireNonNull(message));
    }
}
