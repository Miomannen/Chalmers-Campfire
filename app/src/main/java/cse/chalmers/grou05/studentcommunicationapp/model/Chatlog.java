package app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.model;

interface addMessage {
    public void addMessage(Message message);
}

interface getMessages {
    public Message getMessages();
}

public class Chatlog implements addMessage, getMessages {
    
}
