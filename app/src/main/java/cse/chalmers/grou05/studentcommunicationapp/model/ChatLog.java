package cse.chalmers.grou05.studentcommunicationapp.model;


import app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.model.Message;

import java.util.ArrayList;
import java.util.List;

interface Conversations {
    List<Message> get(); 
    void add(Message message);
}

public class ChatLog implements Conversations {

    private List<Message> messages;

    public Chatlog() {
        this.messages = new ArrayList<Message>();
    }

    @Override
    public List<Message> get() {
        return List.copyOf(this.messages);
    }

    @Override
    public void add(Message message) {
        this.messages.add(message);
    }
}
