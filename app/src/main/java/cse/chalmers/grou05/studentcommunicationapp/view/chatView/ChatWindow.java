package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * The chat to the right of the sidebar: a header with the open channel, its messages,
 * and the box to write in at the bottom. Looks are in style.css (.chat-area).
 */
public class ChatWindow extends VBox implements ConversationDisplay {
    private final Label channelHash = new Label("#");
    private final Label channelName = new Label();
    private final TextWritingWindow textWritingWindow = new TextWritingWindow();
    private final ChatLogWindow chatLogWindow = new ChatLogWindow();

    // Depends on the conversation interface, not on a concrete ChatLog or on other views.
    public ChatWindow(){
        getStyleClass().add("chat-area");
        this.setMaxHeight(Double.MAX_VALUE);

        channelHash.getStyleClass().add("chat-header-hash");
        channelName.getStyleClass().add("chat-header-title");
        HBox header = new HBox(channelHash, channelName);
        header.getStyleClass().add("chat-header");

        VBox.setVgrow(chatLogWindow, Priority.ALWAYS);
        this.getChildren().addAll(header, chatLogWindow, textWritingWindow);

        showNoConversation();
    }

    @Override
    public void showConversation(String name, ObservableConversation conversation) {
        channelHash.setVisible(true);
        channelName.setText(name);
        chatLogWindow.showConversation(name, conversation);
        textWritingWindow.setPromptText("Message #" + name);
        textWritingWindow.setDisable(false);
    }

    // There is nowhere to send messages, so the input is disabled.
    @Override
    public void showNoConversation() {
        channelHash.setVisible(false);
        channelName.setText("No channel selected");
        chatLogWindow.showConversation(null, null);
        textWritingWindow.setPromptText("");
        textWritingWindow.setDisable(true);
    }

    public TextWritingWindow getTextWritingWindow() {
        return textWritingWindow;
    }
}
