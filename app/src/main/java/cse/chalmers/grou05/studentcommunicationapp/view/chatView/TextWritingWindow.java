package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.geometry.Insets;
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
    private Region textAreaContent;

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
        textArea.fontProperty().addListener((obs, oldFont, newFont) -> {
            updateTextAreaHeight();
        });
        textArea.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            textAreaContent = null;
            updateTextAreaHeight();
        });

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
        if (textArea.lookup(".content") instanceof Region content && content != textAreaContent) {
            textAreaContent = content;
            content.widthProperty().addListener((obs, oldWidth, newWidth) -> updateTextAreaHeight());
            content.insetsProperty().addListener((obs, oldInsets, newInsets) -> updateTextAreaHeight());
        }

        Text text = new Text(textArea.getText());
        text.setFont(textArea.getFont());
        Insets insets = textAreaContent == null ? textArea.getInsets() : textAreaContent.getInsets();
        double contentWidth = textAreaContent == null ? textArea.getWidth() : textAreaContent.getWidth();
        text.setWrappingWidth(Math.max(0, contentWidth - insets.getLeft() - insets.getRight()));

        double textHeight = text.getLayoutBounds().getHeight();
        Text line = new Text("A");
        line.setFont(textArea.getFont());
        double lineHeight = line.getLayoutBounds().getHeight();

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
