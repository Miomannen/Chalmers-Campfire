package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelSymbol;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// The chat to the right of the sidebar: the open channel's name, its messages and the box to write in.
public class ChatWindow extends VBox implements ConversationDisplay {
    private final ChannelSymbol channelSymbol = new ChannelSymbol();
    private final Label channelName = new Label();
    private final TextWritingWindow textWritingWindow = new TextWritingWindow();
    private final ChatLogWindow chatLogWindow;

    // Depends on the conversation interface, not on a concrete ChatLog or on other views.
    // linkOpener opens the links in the messages.
    public ChatWindow(LinkOpener linkOpener){
        chatLogWindow = new ChatLogWindow(linkOpener);
        getStyleClass().add("chat-area");
        this.setMaxHeight(Double.MAX_VALUE);

        channelName.getStyleClass().add("chat-header-title");
        HBox header = new HBox(channelSymbol, channelName);
        header.getStyleClass().add("chat-header");

        VBox.setVgrow(chatLogWindow, Priority.ALWAYS);
        this.getChildren().addAll(header, chatLogWindow, textWritingWindow);

        showNoConversation();
    }

    @Override
    public void showConversation(String name, boolean isPrivate, ObservableConversation conversation) {
        channelSymbol.setVisible(true);
        channelSymbol.show(isPrivate);
        channelName.setText(name);
        chatLogWindow.showConversation(name, isPrivate, conversation);
        textWritingWindow.showPlaceholder(name, isPrivate);
        textWritingWindow.setDisable(false);
    }

    // There is nowhere to send messages, so the input is disabled.
    @Override
    public void showNoConversation() {
        channelSymbol.setVisible(false);
        channelName.setText("No channel selected");
        chatLogWindow.showConversation(null, false, null);
        textWritingWindow.hidePlaceholder();
        textWritingWindow.setDisable(true);
    }

    // Returns false if there is nowhere to write, e.g. no channel is open.
    public boolean startTyping(String text) {
        if (textWritingWindow.isDisabled()) {
            return false;
        }
        textWritingWindow.startTyping(text);
        return true;
    }

    public MessageInput getMessageInput() {
        return textWritingWindow;
    }
}
