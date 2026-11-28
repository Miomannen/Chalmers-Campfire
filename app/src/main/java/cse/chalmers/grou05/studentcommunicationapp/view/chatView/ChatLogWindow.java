package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelView;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelViewListener;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatLogListener;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;

public class ChatLogWindow extends StackPane implements ChatLogListener, ChannelViewListener {
    private Channel channel;
    private final VBox messageBox = new VBox(15);
    private final ScrollPane scrollPane = new ScrollPane(messageBox);
    private ChannelView channelView;

    public ChatLogWindow(WorkspaceView wv) {
        channelView = wv.getChannelView();
        channelView.addListener(this);
        this.channel = channelView.getCurrentChannel();

        messageBox.setPadding(new Insets(5));
        scrollPane.setFitToWidth(true);

        // Scroll to the newest message whenever the list grows.
        messageBox.heightProperty().addListener((obs, oldHeight, newHeight) -> scrollPane.setVvalue(1.0));

        setPrefSize(200, 200);
        getChildren().add(scrollPane);

        showExistingMessages();
        channel.getChatlog().addListener(this);

    }

    @Override
    public void onMessageAdded(Message message) {
        messageBox.getChildren().add(new MessageView(message));
    }

    public void detach() {
        channel.getChatlog().removeListener(this);
    }

    private void showExistingMessages() {
        for (Message message : channel.getChatlog().getMessages()) {
            messageBox.getChildren().add(new MessageView(message));
        }
    }

    @Override
    public void updateChannelChoice(Channel channel) {
        detach();
        this.channel = channel;
        channel.getChatlog().addListener(this);
        messageBox.getChildren().clear();
        showExistingMessages();
        System.out.println("chatLogWindow");
    }
}
