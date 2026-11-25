package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;

public class TextWritingWindow extends StackPane {
    private final ChatLog log;
    private final TextArea textArea = new TextArea();

    public TextWritingWindow(ChatLog chatLog) {
        log = chatLog;

        this.setMaxHeight(Region.USE_PREF_SIZE);
        this.setPrefSize(500, 150);

        textArea.setPrefSize(500, 200);
        textArea.setWrapText(true);
        textArea.addEventFilter(KeyEvent.KEY_PRESSED, this::enterKeyPressed);

        Button sendButton = new Button("Send");
        sendButton.setOnAction(e -> sendMessage());

        HBox row = new HBox(textArea, sendButton);
        row.setSpacing(10);

        this.getChildren().addAll(row);
    }

    // Enter sends the message, Shift+Enter inserts a line break.
    private void enterKeyPressed(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) return;
        if (event.isShiftDown()) textArea.replaceSelection("\n");
        else sendMessage();

        event.consume();
    }

    private void sendMessage() {
        String text = textArea.getText().strip();
        if (!text.isEmpty()) {
            log.addMessage(new Message(text, "user"));
            textArea.clear();
        }
    }
}
