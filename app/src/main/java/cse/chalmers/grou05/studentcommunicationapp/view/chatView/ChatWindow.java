package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ChatWindow extends VBox {

    public ChatWindow(){
        ChatLog log = new ChatLog();

        int spacing = 20;

        this.setPadding(new Insets(20)); // padding ontop of chat-window
        this.setSpacing(spacing);
        this.setAlignment(Pos.BOTTOM_RIGHT);
        this.setMaxHeight(Double.MAX_VALUE);

        ChatLogWindow chatLogWindow = new ChatLogWindow(log);
        StackPane messageWritingWindow = new TextWritingWindow(log);

        VBox.setVgrow(chatLogWindow, Priority.ALWAYS);

        this.getChildren().addAll(chatLogWindow, messageWritingWindow);
    }


    //@Override
    //public void start(Stage stage) {

    //    Scene scene = new Scene(new ChatLayoutBuilder().createLayout(), 640, 480);

    //    stage.setScene(scene);
    //    stage.show();
    //}




}