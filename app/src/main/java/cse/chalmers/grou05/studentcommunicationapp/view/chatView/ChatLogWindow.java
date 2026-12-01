package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatLogListener;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;

public class ChatLogWindow extends StackPane implements ChatLogListener {
    private final ChatLog log;
    private final VBox messageBox = new VBox(15);
    private final ScrollPane scrollPane = new ScrollPane(messageBox);

    public ChatLogWindow(ChatLog chatLog) {
        log = chatLog;

        this.setMaxHeight(Double.MAX_VALUE);
        messageBox.setPadding(new Insets(5));
        scrollPane.setFitToWidth(true);

        setPrefSize(200, 200);
        getChildren().add(scrollPane);

        showExistingMessages();
        log.addListener(this);
        scrollToBottom();
    }

    @Override
    public void onMessageAdded(Message message) {
        messageBox.getChildren().add(new MessageView(message));
        scrollToBottom();
    }

    public void detach() {
        log.removeListener(this);
    }

    private void showExistingMessages() {
        for (Message message : log.getMessages()) {
            messageBox.getChildren().add(new MessageView(message));
        }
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
