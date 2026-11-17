package cse.chalmers.grou05.studentcommunicationapp.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

interface Conversations {
    List<Message> get();
    void add(Message message);
}

public class Chatlog implements Conversations {
    private final List<Message> messages;

    public Chatlog() {
        this.messages = new ArrayList<>();
    }

    @Override
    public List<Message> get() {
        return Collections.unmodifiableList(messages);
    }

    @Override
    public void add(Message message) {
        messages.add(message);
    }
}
