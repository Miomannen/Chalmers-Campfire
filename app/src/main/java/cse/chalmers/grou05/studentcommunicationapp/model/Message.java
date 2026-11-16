package cse.chalmers.grou05.studentcommunicationapp.model;


interface MessageMethods {
    String getText();
    String getSender();
    long getTime();
}

public class Message implements MessageMethods {


    @Override
    public String getText() {
        return "";
    }

    @Override
    public String getSender() {
        return "";
    }

    @Override
    public long getTime() {
        return 0;
    }
}
