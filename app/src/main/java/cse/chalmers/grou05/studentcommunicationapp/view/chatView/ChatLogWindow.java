package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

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

        messageBox.setPadding(new Insets(5));
        scrollPane.setFitToWidth(true);

        // Scroll to the newest message whenever the list grows.
        messageBox.heightProperty().addListener((obs, oldHeight, newHeight) -> scrollPane.setVvalue(1.0));

        setPrefSize(200, 200);
        getChildren().add(scrollPane);

        showExistingMessages();
        log.addListener(this);
    }

    @Override
    public void onMessageAdded(Message message) {
        messageBox.getChildren().add(new MessageView(message));
    }

    public void detach() {
        log.removeListener(this);
    }

    private void showExistingMessages() {
        for (Message message : log.getMessages()) {
            messageBox.getChildren().add(new MessageView(message));
        }
    }
}
