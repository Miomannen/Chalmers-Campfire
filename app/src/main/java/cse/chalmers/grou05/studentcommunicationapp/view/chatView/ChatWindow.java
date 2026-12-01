package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelView;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ChatWindow extends VBox {
    private final TextWritingWindow textWritingWindow = new TextWritingWindow();
    private final ChatLogWindow chatLogWindow;

    public ChatWindow(WorkspaceView wv){
        int spacing = 20;

        this.setPadding(new Insets(20)); // padding ontop of chat-window
        this.setSpacing(spacing);
        this.setAlignment(Pos.BOTTOM_RIGHT);
        this.setMaxHeight(Double.MAX_VALUE);

        chatLogWindow = new ChatLogWindow(wv);

        this.getChildren().addAll(chatLogWindow, textWritingWindow);
        VBox.setVgrow(chatLogWindow, Priority.ALWAYS);
    }

    public ChatLogWindow getChatLogWindow(){return chatLogWindow;}
    public TextWritingWindow getTextWritingWindow() {
        return textWritingWindow;
    }
}

    //@Override
    //public void start(Stage stage) {

    //    Scene scene = new Scene(new ChatLayoutBuilder().createLayout(), 640, 480);

    //    stage.setScene(scene);
    //    stage.show();
    //}




}