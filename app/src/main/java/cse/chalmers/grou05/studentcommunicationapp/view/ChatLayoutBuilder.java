package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.geometry.Insets;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;

public class ChatLayoutBuilder {

    public ChatLayoutBuilder(){

    }

    public VBox createLayout(){
        ChatLog log = new ChatLog();

        VBox layout = new VBox();
        Insets inset = new Insets(10);
        int spacing = 20;

        layout.setPadding(new Insets(10));
        layout.setSpacing(spacing);

        ChatLogWindow chatLogWindow = new ChatLogWindow(log);
        StackPane messageWritingWindow = new TextWritingWindow(log);
        //StackPane messageWritingWindow = new MsgWindowBuilder().createMsgWindow();

        layout.getChildren().addAll(chatLogWindow, messageWritingWindow);
        return layout;
    }
}
