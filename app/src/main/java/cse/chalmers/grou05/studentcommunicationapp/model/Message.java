package app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.model;


interface getText {
    public String getText();
}

interface getSender {
    public String getSender();
}

interface getTime {
    public long getTime();
}

public class Message implements getText, getSender, getTime {
    
}
