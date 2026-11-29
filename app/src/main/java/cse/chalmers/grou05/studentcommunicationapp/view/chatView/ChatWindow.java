package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelView;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import javafx.geometry.Insets;
import javafx.scene.layout.VBox;

public class ChatWindow extends VBox {
    private final TextWritingWindow textWritingWindow = new TextWritingWindow();
    private final ChatLogWindow chatLogWindow;

    public ChatWindow(WorkspaceView wv){
        int spacing = 20;

        this.setPadding(new Insets(10));
        this.setSpacing(spacing);

        chatLogWindow = new ChatLogWindow(wv);

        this.getChildren().addAll(chatLogWindow, textWritingWindow);
    }

    public ChatLogWindow getChatLogWindow(){return chatLogWindow;}
    public TextWritingWindow getTextWritingWindow() {
        return textWritingWindow;
    }
}
