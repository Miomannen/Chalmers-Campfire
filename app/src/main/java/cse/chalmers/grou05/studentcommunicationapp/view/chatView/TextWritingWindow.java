package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;

import java.util.Objects;
import java.util.function.Consumer;

public class TextWritingWindow extends StackPane implements MessageInput {
    private final TextArea textArea = new TextArea();
    private final Button sendButton = new Button("Send");

    //Does nothing until a controller registers a real handler
    private Consumer<String> onSend = text -> {};

    public TextWritingWindow() {
        this.setMaxHeight(Region.USE_PREF_SIZE);
        textArea.setMinWidth(0);

        textArea.setPrefRowCount(1);
        textArea.setWrapText(true);

        // Listeners for recalculating the textwindow size when you write
        textArea.textProperty().addListener((obs, oldText, newText) -> {
            updateTextAreaHeight();
        });
        // Listeners for recalculating the textwindow size when window is scaled
        textArea.widthProperty().addListener((obs, oldWidth, newWidth) -> {
            updateTextAreaHeight();
        });
        textArea.fontProperty().addListener((obs, oldFont, newFont) -> updateTextAreaHeight());

        // Never let the text area squeeze the button so small that "Send" turns into "...".
        sendButton.setMinWidth(Region.USE_PREF_SIZE);

        sendButton.setOnAction(e -> send());
        textArea.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);

        HBox row = new HBox(textArea, sendButton);
        row.setSpacing(10);
        HBox.setHgrow(textArea, Priority.ALWAYS);

        this.getChildren().addAll(row);
    }

    private void updateTextAreaHeight() {
        Text text = new Text(textArea.getText());
        text.setFont(textArea.getFont());
        text.setWrappingWidth(textArea.getWidth());

        double textHeight = text.getLayoutBounds().getHeight();
        double lineHeight = new Text("A").getLayoutBounds().getHeight();

        int lines = Math.max(1, (int) Math.round(textHeight / lineHeight));

        textArea.setPrefRowCount(Math.min(lines, 15));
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
