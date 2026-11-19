package cse.chalmers.grou05.studentcommunicationapp.view;


import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;



public class ChatLogWidow extends StackPane {
    private final ChatLog log;
    private final Label text = new Label();

    public ChatLogWidow(ChatLog chatLog){
        log = chatLog;
        updateText();

        ScrollPane textBox = new ScrollPane(text);
        this.setMaxHeight(Region.USE_PREF_SIZE);
        this.setPrefHeight(200);
        this.setHeight(100);
        this.getChildren().addAll(textBox);
    }

    public void updateText(){
        text.setText(messageLogToString(log));
    }
    private String messageToString(Message m){
        return m.getSender() + ": " + m.getText();
    }

    private String messageLogToString(ChatLog c){
        StringBuilder sb = new StringBuilder();
        for (Message m : log.getMessages()){
            sb.append(messageToString(m) + "\n");
        }
        return sb.toString();
    }

    private String createPlaceholderMessageLog(){
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i<20; i++){
            sb.append("Message nr " + i);
            sb.append("\n");
        }
        return sb.toString();
    }

}
