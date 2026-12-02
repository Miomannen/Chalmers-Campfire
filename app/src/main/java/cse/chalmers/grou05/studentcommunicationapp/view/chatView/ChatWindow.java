package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import javafx.geometry.Insets;
import javafx.scene.layout.VBox;

public class ChatWindow extends VBox {
    private final TextWritingWindow textWritingWindow = new TextWritingWindow();
    private final ChatLogWindow chatLogWindow;

    // Depends on the conversation interface, not on a concrete ChatLog or on other views.
    public ChatWindow(ObservableConversation conversation){
        int spacing = 20;

        this.setPadding(new Insets(10));
        this.setSpacing(spacing);

        chatLogWindow = new ChatLogWindow(conversation);

        this.getChildren().addAll(chatLogWindow, textWritingWindow);
    }

    public ChatLogWindow getChatLogWindow(){return chatLogWindow;}
    public TextWritingWindow getTextWritingWindow() {
        return textWritingWindow;
    }
}
