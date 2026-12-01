package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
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
        textArea.setMinWidth(0);
        textArea.addEventFilter(KeyEvent.KEY_PRESSED, this::enterKeyPressed);

        textArea.setPrefRowCount(1);
        textArea.setWrapText(true);
        textArea.textProperty().addListener((obs, oldText, newText) -> {
            int lines = Math.max(1, newText.split("\\R", -1).length);
            textArea.setPrefRowCount(Math.min(lines, 15)); // cap growth; extra text can scroll
        });

        Button sendButton = new Button("Send");
        sendButton.setMinWidth(Region.USE_PREF_SIZE);
        sendButton.setOnAction(e -> sendMessage());

        HBox row = new HBox(textArea, sendButton);
        row.setSpacing(10);
        HBox.setHgrow(textArea, Priority.ALWAYS);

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
