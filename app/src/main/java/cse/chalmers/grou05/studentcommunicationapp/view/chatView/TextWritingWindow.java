package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.Objects;
import java.util.function.Consumer;

public class TextWritingWindow extends StackPane implements MessageInput {
    private final TextArea textArea = new TextArea();
    private final Button sendButton = new Button("Send");

    //Does nothing until a controller registers a real handler
    private Consumer<String> onSend = text -> {};

    public TextWritingWindow() {
        this.setMaxHeight(Region.USE_PREF_SIZE);
        this.setPrefSize(500, 150);

        textArea.setPrefSize(500, 200);
        textArea.setWrapText(true);

        // Never let the text area squeeze the button so small that "Send" turns into "...".
        sendButton.setMinWidth(Region.USE_PREF_SIZE);

        sendButton.setOnAction(e -> send());
        textArea.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);

        HBox row = new HBox(textArea, sendButton);
        row.setSpacing(10);

        this.getChildren().addAll(row);
    }
    // The handler is called with the trimmed text whenever the user sends a non-empty message
    @Override
    public void setOnSend(Consumer<String> handler) {
        this.onSend = Objects.requireNonNull(handler);
    }

    private void onKeyPressed(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER)
            return;
        if (event.isShiftDown()) {
            textArea.replaceSelection("\n");
        }
            else {
                send();
        }
        event.consume();
    }

    private void send() {
        String text = textArea.getText().strip();
        if (text.isEmpty())
            return;
        onSend.accept(text);
        textArea.clear();
    }
}
