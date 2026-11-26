package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import javafx.geometry.Insets;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;


// Old version is at bottom
public class ChatWindow extends VBox {

    public ChatWindow(){
        ChatLog log = new ChatLog();
        this.setPadding(new Insets(10));
        this.setSpacing(20);

        ChatLogWindow chatLogWindow = new ChatLogWindow(log);
        StackPane messageWritingWindow = new TextWritingWindow(log);

        this.getChildren().addAll(chatLogWindow, messageWritingWindow);
    }


/*
public class ChatWindow extends VBox {

    public ChatWindow(){
        ChatLog log = new ChatLog();
        this.setPadding(new Insets(10));
        this.setSpacing(20);

        ChatLogWindow chatLogWindow = new ChatLogWindow(log);
        StackPane messageWritingWindow = new TextWritingWindow(log);

        this.getChildren().addAll(chatLogWindow, messageWritingWindow);
    }

*/





}