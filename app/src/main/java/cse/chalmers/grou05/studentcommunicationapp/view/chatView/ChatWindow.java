package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import javafx.geometry.Insets;
import javafx.scene.layout.VBox;

public class ChatWindow extends VBox {
    private final TextWritingWindow textWritingWindow = new TextWritingWindow();

    public ChatWindow(ChatLog log){
        int spacing = 20;

        this.setPadding(new Insets(10));
        this.setSpacing(spacing);

        ChatLogWindow chatLogWindow = new ChatLogWindow(log);

        this.getChildren().addAll(chatLogWindow, textWritingWindow);
    }

    public TextWritingWindow getTextWritingWindow() {
        return textWritingWindow;
    }
}
