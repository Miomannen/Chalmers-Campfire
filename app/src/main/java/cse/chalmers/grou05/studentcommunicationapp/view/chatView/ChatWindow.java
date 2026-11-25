package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import javafx.geometry.Insets;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ChatWindow extends VBox {

    public ChatWindow(){
        ChatLog log = new ChatLog();

        Insets inset = new Insets(10);
        int spacing = 20;

        this.setPadding(new Insets(10));
        this.setSpacing(spacing);

        ChatLogWindow chatLogWindow = new ChatLogWindow(log);
        StackPane messageWritingWindow = new TextWritingWindow(log);

        this.getChildren().addAll(chatLogWindow, messageWritingWindow);
    }


    //@Override
    //public void start(Stage stage) {

    //    Scene scene = new Scene(new ChatLayoutBuilder().createLayout(), 640, 480);

    //    stage.setScene(scene);
    //    stage.show();
    //}




}