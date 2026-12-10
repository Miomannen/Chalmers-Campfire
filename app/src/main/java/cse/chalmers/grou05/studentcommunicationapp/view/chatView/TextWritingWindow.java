package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelSymbol;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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

// The box to write messages in. Send is on the same row, so the text wraps before it.
public class TextWritingWindow extends StackPane implements MessageInput {
    private final TextArea textArea = new TextArea();
    private final Button sendButton = new Button("Send");
    // Made here instead of with the TextArea's prompt text, which can't show the lock.
    private final ChannelSymbol placeholderSymbol = new ChannelSymbol();
    private final Label placeholderName = new Label();
    private final HBox placeholder = new HBox();
    private Region textAreaContent;

    //Does nothing until a controller registers a real handler
    private Consumer<String> onSend = text -> {};

    public TextWritingWindow() {
        this.setMaxHeight(Region.USE_PREF_SIZE);
        textArea.setMinWidth(0);

        textArea.setPrefRowCount(1);
        textArea.setWrapText(true);

        // Listeners for recalculating the textwindow size when you write
        textArea.textProperty().addListener( observable -> {
            updateTextAreaHeight();
        });
        textArea.fontProperty().addListener(observable -> {
            updateTextAreaHeight();
        });
        textArea.skinProperty().addListener(observable -> {
            textAreaContent = null;
            updateTextAreaHeight();
        });

        // Never let the text area squeeze the button so small that "Send" turns into "...".
        sendButton.setMinWidth(Region.USE_PREF_SIZE);

        sendButton.setOnAction(e -> send());
        textArea.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);

        getStyleClass().add("composer-area");
        textArea.getStyleClass().add("composer-text");
        sendButton.getStyleClass().add("primary");

        Label placeholderStart = new Label("Message");
        placeholder.getChildren().addAll(placeholderStart, placeholderSymbol, placeholderName);
        placeholder.getStyleClass().add("composer-placeholder");
        // Clicks go through to the text area, and it's only shown while nothing is written.
        placeholder.setMouseTransparent(true);
        placeholder.visibleProperty().bind(textArea.textProperty().isEmpty());
        StackPane.setAlignment(placeholder, Pos.TOP_LEFT);
        StackPane text = new StackPane(textArea, placeholder);
        HBox.setHgrow(text, Priority.ALWAYS);
        text.setMinWidth(0);

        Label hint = new Label("Shift + Enter for a new line");
        hint.getStyleClass().add("composer-hint");

        HBox row = new HBox(text, hint, sendButton);
        row.getStyleClass().add("composer-row");

        // On top of the box's right edge, not in the row, so it never takes space from the text.
        TextAreaScrollBar scrollBar = new TextAreaScrollBar(textArea);
        StackPane.setAlignment(scrollBar, Pos.CENTER_RIGHT);

        StackPane card = new StackPane(row, scrollBar);
        card.getStyleClass().add("composer");

        this.getChildren().add(card);
    }

    private void updateTextAreaHeight() {
        if (textArea.lookup(".content") instanceof Region content && content != textAreaContent) {
            textAreaContent = content;
            content.widthProperty().addListener(observable -> updateTextAreaHeight());
            content.insetsProperty().addListener(observable -> updateTextAreaHeight());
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

    void startTyping(String text) {
        textArea.requestFocus();
        textArea.appendText(text);
        textArea.end();
    }

    void showPlaceholder(String channelName, boolean isPrivate) {
        placeholderSymbol.show(isPrivate);
        placeholderName.setText(channelName);
        placeholder.setOpacity(1);
    }

    // When there is no channel, the box is empty and disabled.
    void hidePlaceholder() {
        placeholder.setOpacity(0);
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
