package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelViewListener;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLogListener;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;

public class ChatLogWindow extends StackPane implements ChatLogListener, ChannelViewListener {
    // Needs to both read messages and listen for new ones.
    private ObservableConversation conversation;
    private final VBox messageBox = new VBox(15);
    private final ScrollPane scrollPane = new ScrollPane(messageBox);

    public ChatLogWindow(ObservableConversation conversation) {
        this.setMaxHeight(Double.MAX_VALUE);
        messageBox.setPadding(new Insets(5));
        scrollPane.setFitToWidth(true);

        // Scroll to the newest message whenever the list grows.
        messageBox.heightProperty().addListener((obs, oldHeight, newHeight) -> scrollPane.setVvalue(1.0));

        getChildren().add(scrollPane);

        showConversation(conversation);
        scrollToBottom();

    }

    @Override
    public void onMessageAdded(Message message) {
        messageBox.getChildren().add(new MessageView(message));
        scrollToBottom();
    }

    public void detach() {
        if(conversation == null){return;}
        conversation.removeListener(this);
    }

    // Stops listening to the old conversation and shows the new one (null shows nothing).
    public void showConversation(ObservableConversation conversation) {
        detach();
        this.conversation = conversation;
        messageBox.getChildren().clear();
        if (conversation == null) {return;}
        conversation.addListener(this);
        showExistingMessages();
    }

    private void showExistingMessages() {
        for (Message message : conversation.getMessages()) {
            messageBox.getChildren().add(new MessageView(message));
        }
    }

    @Override
    public void updateChannelChoice(Channel channel) {
        // The channel list is briefly empty (null) when switching workspace.
        showConversation(channel == null ? null : channel.getChatlog());
    }

    private void scrollToBottom() {
        Platform.runLater(() -> {
            messageBox.applyCss();
            messageBox.layout();
            scrollPane.applyCss();
            scrollPane.layout();
            scrollPane.setVvalue(scrollPane.getVmax());
        });
    }
}
