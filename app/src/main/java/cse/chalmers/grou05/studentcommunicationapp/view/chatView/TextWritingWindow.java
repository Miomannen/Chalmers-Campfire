package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public class TextWritingWindow extends StackPane {
    private final TextArea textArea = new TextArea();
    private final Button sendButton = new Button("Send");

    public TextWritingWindow() {
        this.setMaxHeight(Region.USE_PREF_SIZE);
        this.setPrefSize(500, 150);

        textArea.setPrefSize(500, 200);
        textArea.setWrapText(true);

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
