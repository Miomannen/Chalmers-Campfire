package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput.PickedFile;
import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import javafx.scene.control.Button;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TextWritingWindowTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final TextWritingWindow window = new TextWritingWindow();
    private final TextArea textArea = (TextArea) window.lookup(".composer-text");

    @Test
    public void theSelectionGetsMarkersAroundItAndStaysSelected() {
        textArea.setText("make this bold");
        textArea.selectRange(5, 9);

        window.wrapSelection("**");

        assertEquals("make **this** bold", textArea.getText());
        assertEquals("this", textArea.getSelectedText());
    }

    @Test
    public void spacesAtTheEndsOfTheSelectionStayOutside() {
        textArea.setText("a word here");
        textArea.selectRange(1, 7);

        window.wrapSelection("__");

        assertEquals("a __word__ here", textArea.getText());
        assertEquals("word", textArea.getSelectedText());
    }

    @Test
    public void thereIsAButtonForEveryFormat() {
        List<Button> buttons = window.lookupAll(".format-button").stream().map(node -> (Button) node).toList();

        assertEquals(TextFormat.values().length, buttons.size());
        assertTrue(buttons.stream().noneMatch(Button::isFocusTraversable));
    }

    @Test
    public void theUnderlineButtonUnderlinesTheSelection() {
        textArea.setText("important");
        textArea.selectAll();
        Button underline = window.lookupAll(".format-button").stream()
                .map(node -> (Button) node)
                .filter(button -> button.getTooltip().getText().startsWith("Underline"))
                .findFirst().orElseThrow();

        underline.fire();

        assertEquals("__important__", textArea.getText());
    }

    @Test
    public void withNothingSelectedTheCaretEndsUpBetweenTheMarkers() {
        textArea.setText("hi ");
        textArea.positionCaret(3);

        window.wrapSelection("*");

        assertEquals("hi **", textArea.getText());
        assertEquals(4, textArea.getCaretPosition());
    }

    // The arrows need the text laid out, to know which line the caret is on.
    private void showInAWindow() {
        new Scene(window, 400, 300);
        window.applyCss();
        window.layout();
    }

    private void press(KeyCode arrow, boolean shift) {
        Event.fireEvent(textArea, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", arrow, shift, false, false, false));
    }

    @Test
    public void upOnTheTopLineGoesToTheStart() {
        textArea.setText("first line\nsecond line");
        showInAWindow();
        textArea.positionCaret(5);

        press(KeyCode.UP, false);

        assertEquals(0, textArea.getCaretPosition());
    }

    @Test
    public void downOnTheBottomLineGoesToTheEnd() {
        textArea.setText("first line\nsecond line");
        showInAWindow();
        textArea.positionCaret(15);

        press(KeyCode.DOWN, false);

        assertEquals(textArea.getLength(), textArea.getCaretPosition());
    }

    // Moving up one line is done by the TextArea itself, which doesn't do it without a visible window.
    @Test
    public void upOnAnotherLineDoesNotJumpToTheStart() {
        textArea.setText("first line\nsecond line");
        showInAWindow();
        textArea.positionCaret(15);

        press(KeyCode.UP, false);

        assertNotEquals(0, textArea.getCaretPosition());
    }

    @Test
    public void shiftSelectsToTheEnd() {
        textArea.setText("first line\nsecond line");
        showInAWindow();
        textArea.positionCaret(15);

        press(KeyCode.DOWN, true);

        assertEquals("nd line", textArea.getSelectedText());
    }

    // Cmd on macOS, Ctrl elsewhere, like KeyCombination.SHORTCUT_DOWN.
    private void pressShortcutBackspace() {
        boolean mac = System.getProperty("os.name").startsWith("Mac");
        Event.fireEvent(textArea, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.BACK_SPACE,
                false, !mac, false, mac));
    }

    @Test
    public void shortcutBackspaceOnAnEmptyLineDeletesTheLine() {
        textArea.setText("first\n\nthird");
        textArea.positionCaret(6);

        pressShortcutBackspace();

        assertEquals("first\nthird", textArea.getText());
        assertEquals(5, textArea.getCaretPosition());
    }

    @Test
    public void shortcutBackspaceAtTheStartOfALineJoinsItWithTheLineAbove() {
        textArea.setText("first\nsecond");
        textArea.positionCaret(6);

        pressShortcutBackspace();

        assertEquals("firstsecond", textArea.getText());
    }

    @Test
    public void shortcutBackspaceInsideALineIsLeftToTheTextArea() {
        textArea.setText("first\nsecond");
        textArea.positionCaret(9);

        pressShortcutBackspace();

        assertTrue(textArea.getText().startsWith("first\n"), textArea.getText());
    }

    // --- dropped files ---

    @Test
    public void droppedFilesArePickedLikeWithThePaperclip() {
        List<List<Path>> attached = new ArrayList<>();
        window.setOnAttach(attached::add);

        window.filesDropped(List.of(Path.of("a.txt"), Path.of("b.txt")));

        assertEquals(List.of(List.of(Path.of("a.txt"), Path.of("b.txt"))), attached);
    }

    // --- the picked files above the text ---

    private static byte[] png() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(40, 20, BufferedImage.TYPE_INT_RGB), "png", out);
        return out.toByteArray();
    }

    @Test
    public void imagesAreSquarePreviewsAndOtherFilesChips() throws IOException {
        window.showAttachments(List.of(new PickedFile("photo.png", 100, png()), new PickedFile("notes.txt", 2048, null)));

        assertTrue(window.lookup(".picked-files").isVisible());
        ImageView thumbnail = (ImageView) window.lookup(".attachment-thumbnail");
        // The middle of the 40 x 20 image, so it isn't stretched.
        assertEquals(new Rectangle2D(10, 0, 20, 20), thumbnail.getViewport());
        assertEquals("notes.txt", ((Label) window.lookup(".attachment-chip .attachment-name")).getText());
    }

    @Test
    public void severalImagesGetOnePreviewEach() throws IOException {
        window.showAttachments(List.of(new PickedFile("a.png", 1, png()), new PickedFile("b.png", 1, png())));

        assertEquals(2, window.lookupAll(".attachment-thumbnail").size());
    }

    @Test
    public void anImageThatCantBeShownGetsAChip() {
        window.showAttachments(List.of(new PickedFile("photo.png", 3, new byte[]{1, 2, 3})));

        assertNull(window.lookup(".attachment-thumbnail"));
        assertNotNull(window.lookup(".attachment-chip"));
    }

    @Test
    public void eachCrossRemovesItsOwnFile() throws IOException {
        List<Integer> removed = new ArrayList<>();
        window.setOnRemoveAttachment(removed::add);
        window.showAttachments(List.of(new PickedFile("a.txt", 1, null), new PickedFile("b.png", 1, png())));

        ((Button) window.lookup(".thumbnail-remove")).fire();
        ((Button) window.lookup(".attachment-remove")).fire();

        assertEquals(List.of(1, 0), removed);
    }

    @Test
    public void noFilesShowsNothingAboveTheText() {
        window.showAttachments(List.of());

        assertFalse(window.lookup(".picked-files").isVisible());
    }

    @Test
    public void sendingHidesTheFiles() throws IOException {
        window.showAttachments(List.of(new PickedFile("photo.png", 1, png())));

        window.messageSent();

        assertFalse(window.lookup(".picked-files").isVisible());
    }
}
