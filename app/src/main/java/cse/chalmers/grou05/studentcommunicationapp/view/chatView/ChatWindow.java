package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ChatWindow extends VBox implements ConversationDisplay {
    // Shows which workspace and channel is open.
    private final Label titleLabel = new Label();
    private final TextWritingWindow textWritingWindow = new TextWritingWindow();
    private final ChatLogWindow chatLogWindow;

    // Depends on the conversation interface, not on a concrete ChatLog or on other views.
    public ChatWindow(){
        int spacing = 20;

        this.setPadding(new Insets(20)); // padding ontop of chat-window
        this.setSpacing(spacing);
        this.setAlignment(Pos.BOTTOM_RIGHT);
        this.setMaxHeight(Double.MAX_VALUE);

        chatLogWindow = new ChatLogWindow(null);
        showNoConversation();

        this.getChildren().addAll(titleLabel, chatLogWindow, textWritingWindow);
        VBox.setVgrow(chatLogWindow, Priority.ALWAYS);
        titleLabel.setMaxWidth(Double.MAX_VALUE);
    }

    @Override
    public void showConversation(String title, ObservableConversation conversation) {
        titleLabel.setText(title);
        chatLogWindow.showConversation(conversation);
        textWritingWindow.setDisable(false);
    }

    // There is nowhere to send messages, so the input is disabled.
    @Override
    public void showNoConversation() {
        titleLabel.setText("No channel selected");
        chatLogWindow.showConversation(null);
        textWritingWindow.setDisable(true);
    }

    public TextWritingWindow getTextWritingWindow() {
        return textWritingWindow;
    }
}
