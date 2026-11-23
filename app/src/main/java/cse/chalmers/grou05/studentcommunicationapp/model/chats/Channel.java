package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.Chatlog;

public class Channel {
    private String name;
    private final String id;
    private Chatlog chatlog;

    public Channel(String name, Chatlog chatlog) {
        this.name = name;
        this.chatlog = chatlog;
    }

    public String getName() {

    }

    public void setName(String newName) {

    }

    public String getId() {
        
    }

    public Chatlog getChatlog() {

    }

    public boolean containsMessage(String messageText) {

    }

    public Message getMessage(String messageText) {

    }
}
