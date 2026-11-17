package cse.chalmers.grou05.studentcommunicationapp.model;


import app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.model.Message;

import java.util.List;

interface Conversations {
    List<Message> get(); 
    void add(Message message);
}

public class Chatlog implements Conversations {


    @Override
    public List<Message> get() {
        return List.of();
    }

    @Override
    public void add(Message message) {

    }
}
