package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import javafx.scene.control.Button;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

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
}
