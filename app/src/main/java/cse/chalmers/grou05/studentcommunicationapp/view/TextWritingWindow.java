package cse.chalmers.grou05.studentcommunicationapp.view;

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
    //private final ChatLog log;
    private final TextArea textArea = new TextArea();
    private final Button sendButton = new Button("Send");

    public TextWritingWindow() {
        //log = chatLog;

        this.setMaxHeight(Region.USE_PREF_SIZE);
        this.setPrefSize(500, 150);

        textArea.setPrefSize(500, 200);
        textArea.setWrapText(true);
        //textArea.addEventFilter(KeyEvent.KEY_PRESSED, this::enterKeyPressed);

        //Button sendButton = new Button("Send");
        //sendButton.setOnAction(e -> sendMessage());

        HBox row = new HBox(textArea, sendButton);
        row.setSpacing(10);

        this.getChildren().addAll(row);
    }

    public Button getSendButton() {
        return sendButton;
    }

    public TextArea getTextArea() {
        return textArea;
    }

    public String getText() {
        return textArea.getText().strip();
    }

    public void clearText() {
        textArea.clear();
    }

    public void insertLineBreak() {
        textArea.replaceSelection("\n");
    }

    /*
    // Enter sends the message, Shift+Enter inserts a line break.
    private void enterKeyPressed(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) return;
        if (event.isShiftDown()) textArea.replaceSelection("\n");
        else sendMessage();

        event.consume();
    }
     */

    /*
    private void sendMessage() {
        String text = textArea.getText().strip();
        if (!text.isEmpty()) {
            log.addMessage(new Message(text, "user"));
            textArea.clear();
        }
    }
     */
}
