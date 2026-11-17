package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ChatLayoutBuilder {
    public ChatLayoutBuilder(){
    }



    public VBox createLayout(){
        VBox layout = new VBox();
        Insets inset = new Insets(10);
        int spacing = 20;

        layout.setPadding(new Insets(10));
        layout.setSpacing(spacing);

        StackPane chatLogWindow = new ChatLogWindowBuilder().createChatLogWindow();
        StackPane messageWritingWindow = new MsgWindowBuilder().createMsgWindow();

        layout.getChildren().addAll(chatLogWindow, messageWritingWindow);
        return layout;
    }






}
