package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLogListener;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public class ChatLogWindow extends StackPane implements ChatLogListener {
    // Messages from the same sender closer than this are shown as one group.
    private static final Duration GROUP_TIME = Duration.ofMinutes(5);

    // Needs to both read messages and listen for new ones.
    private ObservableConversation conversation;
    // The last shown message, to know if the next one continues its group.
    private Message lastMessage;
    private final VBox messageBox = new VBox();
    private final ScrollPane scrollPane = new ScrollPane(messageBox);

    public ChatLogWindow() {
        messageBox.getStyleClass().add("message-list");
        this.setMaxHeight(Double.MAX_VALUE);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Scroll to the newest message whenever the list grows.
        messageBox.heightProperty().addListener((obs, oldHeight, newHeight) -> scrollPane.setVvalue(1.0));
        getChildren().add(scrollPane);
    }

    @Override
    public void onMessageAdded(Message message) {
        showMessage(message);
    }

    public void detach() {
        if(conversation == null){return;}
        conversation.removeListener(this);
    }

    // Stops listening to the old conversation and shows the new one (null shows nothing).
    public void showConversation(String channelName, ObservableConversation conversation) {
        detach();
        this.conversation = conversation;
        lastMessage = null;
        messageBox.getChildren().clear();
        if (conversation == null) {return;}
        messageBox.getChildren().add(createIntro(channelName));
        conversation.addListener(this);
        for (Message message : conversation.getMessages()) {
            showMessage(message);
        }
    }

    private void showMessage(Message message) {
        messageBox.getChildren().add(new MessageView(message, startsGroup(message)));
        lastMessage = message;
    }

    private boolean startsGroup(Message message) {
        return lastMessage == null
                || startsGroup(lastMessage.getSender(), lastMessage.getTime(), message.getSender(), message.getTime());
    }

    // A message starts a new group if someone else sent it, or if more than GROUP_TIME has passed.
    // Takes the values instead of two Messages, so the rule can be tested with any times
    // (a Message always gets the current time).
    static boolean startsGroup(String previousSender, LocalDateTime previousTime, String sender, LocalDateTime time) {
        return !Objects.equals(previousSender, sender)
                || Duration.between(previousTime, time).compareTo(GROUP_TIME) > 0;
    }

    // Shown above the first message, so an empty channel doesn't look broken.
    private VBox createIntro(String channelName) {
        Label icon = new Label("#");
        icon.getStyleClass().add("channel-intro-icon");
        Label name = new Label("#" + channelName);
        name.getStyleClass().add("channel-intro-title");
        Label text = new Label("This is the beginning of #" + channelName + ".");
        text.getStyleClass().add("channel-intro-text");
        text.setWrapText(true);

        VBox intro = new VBox(icon, name, text);
        intro.getStyleClass().add("channel-intro");
        return intro;
    }
}
