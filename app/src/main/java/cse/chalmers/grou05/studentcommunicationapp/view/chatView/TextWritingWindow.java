package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

public class TextWritingWindow extends StackPane {
    private final ChatLog log;
    private final Profile sender;
public class TextWritingWindow extends StackPane {
    private final TextArea textArea = new TextArea();
    private final Button sendButton = new Button("Send");

    // The sender's name is read when each message is sent, so a name change applies to new messages.
    public TextWritingWindow(ChatLog chatLog, Profile sender) {
        log = chatLog;
        this.sender = sender;

        this.setMaxHeight(Region.USE_PREF_SIZE);
        this.setPrefSize(500, 150);

        textArea.setPrefSize(500, 200);
        textArea.setWrapText(true);
        textArea.addEventFilter(KeyEvent.KEY_PRESSED, this::enterKeyPressed);

        Button sendButton = new Button("Send");
        sendButton.setOnAction(e -> sendMessage());
        // Never let the text area squeeze the button so small that "Send" turns into "...".
        sendButton.setMinWidth(Region.USE_PREF_SIZE);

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

    private void sendMessage() {
        String text = textArea.getText().strip();
        if (!text.isEmpty()) {
            log.addMessage(new Message(text, sender.getName(), sender.getTitles()));
            textArea.clear();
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

}
