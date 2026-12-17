package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput.PickedFile;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelSymbol;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.IndexRange;
import javafx.scene.control.Tooltip;
import javafx.scene.control.skin.TextAreaSkin;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.scene.transform.Shear;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** The box to write messages in. Send is on the same row, so the text wraps before it.
 * What is written can use markdown (see Markdown), which is shown when the message is sent.
 * The buttons above the text, and their shortcuts, put the markdown around the selected text.*/
public class TextWritingWindow extends StackPane implements MessageInput {
    // Cmd + Backspace on macOS, Ctrl + Backspace elsewhere.
    private static final KeyCombination DELETE_TO_LINE_START =
            new KeyCodeCombination(KeyCode.BACK_SPACE, KeyCombination.SHORTCUT_DOWN);

    private final TextArea textArea = new TextArea();
    private final Button sendButton = new Button("Send");
    // Made here instead of with the TextArea's prompt text, which can't show the lock.
    private final ChannelSymbol placeholderSymbol = new ChannelSymbol();
    private final Label placeholderName = new Label();
    private final HBox placeholder = new HBox();
    private Region textAreaContent;

    // The picked files above the text, and errors such as a too large file. Hidden until needed.
    private final PickedFilesRow pickedFiles = new PickedFilesRow(index -> this.onRemoveAttachment.accept(index));
    private final Label errorLabel = new Label();

    //Does nothing until a controller registers a real handler
    private Consumer<String> onSend = text -> {};
    private Consumer<List<Path>> onAttach = files -> {};
    private IntConsumer onRemoveAttachment = index -> {};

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

        StackPane textPart = new StackPane(row, scrollBar);

        VBox card = new VBox(createToolbar(), pickedFiles, textPart);
        card.getStyleClass().add("composer");
        showAttachments(List.of());

        errorLabel.getStyleClass().add("composer-error");
        errorLabel.setWrapText(true);
        hideError();

        this.getChildren().add(new VBox(errorLabel, card));
    }

    /** Opens the computer's file picker, where several files can be chosen at once.
     * Nothing happens if it's cancelled.*/
    private void pickFiles() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Send files");
        List<File> files = chooser.showOpenMultipleDialog(getScene() == null ? null : getScene().getWindow());
        if (files != null && !files.isEmpty()) {
            attach(files.stream().map(File::toPath).toList());
        }
        textArea.requestFocus();
    }

    /** Files dragged onto the chat (see {@link ChatWindow}) are picked like with the paperclip.*/
    void filesDropped(List<Path> files) {
        if (!files.isEmpty()) {
            attach(files);
        }
        textArea.requestFocus();
    }

    private void attach(List<Path> files) {
        hideError();
        onAttach.accept(files);
    }

    private HBox createToolbar() {
        HBox toolbar = new HBox();
        toolbar.getStyleClass().add("composer-toolbar");
        for (TextFormat format : TextFormat.values()) {
            toolbar.getChildren().add(createFormatButton(format));
        }
        toolbar.getChildren().add(createAttachButton());
        return toolbar;
    }

    /** A paperclip, like the attach button in most chat apps. A line, so it's an SVGPath and not a
     * Region with -fx-shape, which can only be filled. Its color is in style.css.*/
    private Button createAttachButton() {
        SVGPath clip = new SVGPath();
        clip.setContent("M10.5 4 V11 A3 3 0 0 1 4.5 11 V3.5 A2 2 0 0 1 8.5 3.5 V10.5 A1 1 0 0 1 6.5 10.5 V5");
        clip.getStyleClass().add("attach-icon");
        Button button = new Button();
        button.setGraphic(clip);
        button.getStyleClass().add("attach-button");
        button.setTooltip(new Tooltip("Send files"));
        button.setFocusTraversable(false);
        button.setOnAction(e -> pickFiles());
        return button;
    }

    /** Shows what the format looks like, e.g. a bold B, like in Slack and Word.*/
    private Button createFormatButton(TextFormat format) {
        Text icon = new Text(switch (format) {
            case BOLD -> "B";
            case ITALIC -> "I";
            case UNDERLINE -> "U";
            case STRIKETHROUGH -> "S";
        });
        icon.getStyleClass().addAll("format-icon", "format-" + format.name().toLowerCase());
        icon.setUnderline(format == TextFormat.UNDERLINE);
        icon.setStrikethrough(format == TextFormat.STRIKETHROUGH);
        if (format == TextFormat.ITALIC) {
            // Comic Sans MS has no italic (see MarkdownText).
            icon.getTransforms().add(new Shear(-0.2, 0));
        }

        Button button = new Button();
        button.setGraphic(icon);
        button.getStyleClass().add("format-button");
        button.setTooltip(new Tooltip(format.description()));
        // Clicking it must not take the focus, or the text area would lose the selection.
        button.setFocusTraversable(false);
        button.setOnAction(e -> {
            wrapSelection(format.marker());
            textArea.requestFocus();
        });
        return button;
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

    @Override
    public void setOnSend(Consumer<String> handler) {
        this.onSend = Objects.requireNonNull(handler);
    }

    @Override
    public void setOnAttach(Consumer<List<Path>> handler) {
        this.onAttach = Objects.requireNonNull(handler);
    }

    @Override
    public void setOnRemoveAttachment(IntConsumer handler) {
        this.onRemoveAttachment = Objects.requireNonNull(handler);
    }

    @Override
    public void showAttachments(List<PickedFile> files) {
        pickedFiles.show(files);
    }

    @Override
    public void showError(String message) {
        errorLabel.setText(message);
        setShown(errorLabel, true);
    }

    private void hideError() {
        setShown(errorLabel, false);
    }

    @Override
    public void messageSent() {
        textArea.clear();
        showAttachments(List.of());
        hideError();
    }

    /** managed=false too, so a hidden part takes no space.*/
    private static void setShown(Region region, boolean shown) {
        region.setVisible(shown);
        region.setManaged(shown);
    }

    private void onKeyPressed(KeyEvent event) {
        for (TextFormat format : TextFormat.values()) {
            if (format.shortcut().match(event)) {
                wrapSelection(format.marker());
                event.consume();
                return;
            }
        }
        if (DELETE_TO_LINE_START.match(event) && deleteLineBreakBeforeCaret()) {
            event.consume();
            return;
        }
        if (isPlainArrow(event, KeyCode.UP) && moveToEndOnEdgeLine(0, event.isShiftDown())) {
            event.consume();
            return;
        }
        if (isPlainArrow(event, KeyCode.DOWN) && moveToEndOnEdgeLine(textArea.getLength(), event.isShiftDown())) {
            event.consume();
            return;
        }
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

    /** Puts the marker on both sides of the selection and keeps the text selected. With nothing
     * selected, the caret ends up between the two markers, ready to write in.
     * Spaces at the ends of the selection (e.g. from double-clicking a word) are left outside,
     * since markdown doesn't count "** bold **" as bold.*/
    void wrapSelection(String marker) {
        IndexRange selection = textArea.getSelection();
        int start = selection.getStart();
        int end = selection.getEnd();
        String text = textArea.getText();
        while (start < end && Character.isWhitespace(text.charAt(start))) {
            start++;
        }
        while (end > start && Character.isWhitespace(text.charAt(end - 1))) {
            end--;
        }
        String selected = text.substring(start, end);
        textArea.selectRange(start, end);
        textArea.replaceSelection(marker + selected + marker);
        int innerStart = start + marker.length();
        textArea.selectRange(innerStart, innerStart + selected.length());
    }

    /**
     * Cmd + Backspace deletes back to the start of the line, so at the start of a line it did nothing.
     * There it now deletes the line break instead, joining the line with the one above, like
     * Alt + Backspace does. Only after a line break made with Shift + Enter: at the start of a line
     * that only wraps, the text deletes back to the line start as usual.
     */
    private boolean deleteLineBreakBeforeCaret() {
        int caret = textArea.getCaretPosition();
        boolean atLineStart = caret > 0 && textArea.getText().charAt(caret - 1) == '\n';
        if (textArea.getSelection().getLength() > 0 || !atLineStart) {
            return false;
        }
        textArea.deleteText(caret - 1, caret);
        return true;
    }

    /** Shift is allowed, it selects. Alt + Up/Down switches channel (see KeyboardShortcuts).*/
    private static boolean isPlainArrow(KeyEvent event, KeyCode arrow) {
        return event.getCode() == arrow && !event.isAltDown() && !event.isControlDown()
                && !event.isMetaDown() && !event.isShortcutDown();
    }

    /**
     * Up on the top line goes to the very start of the text, and down on the bottom line to the very
     * end, like in most text fields on macOS. The lines are the ones on screen, so a long line that
     * wraps counts as several. {@code end} is 0 for the start and the text's length for the end.
     * Returns false when the caret isn't on that line, so the arrow moves one line as usual.
     */
    private boolean moveToEndOnEdgeLine(int end, boolean select) {
        if (!(textArea.getSkin() instanceof TextAreaSkin skin)) {
            return false;
        }
        double caretLine = skin.getCharacterBounds(textArea.getCaretPosition()).getMinY();
        double endLine = skin.getCharacterBounds(end).getMinY();
        if (caretLine != endLine) {
            return false;
        }
        if (select) {
            textArea.selectRange(textArea.getAnchor(), end);
        } else {
            textArea.positionCaret(end);
        }
        return true;
    }

    /** Also with no text, since a file can be sent alone. The controller empties the box once sent.*/
    private void send() {
        onSend.accept(textArea.getText().strip());
    }
}
