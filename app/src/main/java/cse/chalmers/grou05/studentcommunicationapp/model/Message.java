package cse.chalmers.grou05.studentcommunicationapp.model;


interface MessageMethods {
    String getText();
    String getSender();
    long getTime();
}

public class Message implements MessageMethods {
    private final String text;
    private final String user;
    private final long time;

    public Message(String text, String user) {
        this.text = text;
        this.user = user;
        this.time = System.currentTimeMillis();
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public String getSender() {
        return user;
    }

    @Override
    public long getTime() {
        return time;
    }
}
