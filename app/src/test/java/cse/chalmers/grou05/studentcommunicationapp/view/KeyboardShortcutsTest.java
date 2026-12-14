package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// The keys are sent to whichever node would have the focus.
public class KeyboardShortcutsTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final Button button = new Button("Something");
    private final TextField textField = new TextField();
    private final VBox root = new VBox(button, textField);
    private final List<String> done = new ArrayList<>();
    private boolean blocked = false;
    private boolean canWrite = true;

    public KeyboardShortcutsTest() {
        new Scene(root);
        new KeyboardShortcuts(() -> blocked, () -> done.add("settings"),
                steps -> done.add("workspace " + steps), steps -> done.add("channel " + steps),
                text -> canWrite && done.add("typed " + text)).installOn(root);
        button.requestFocus();
    }

    @Test
    public void ctrlTabStepsThroughWorkspaces() {
        press(KeyCode.TAB, false, true, false, false);
        press(KeyCode.TAB, true, true, false, false);

        assertEquals(List.of("workspace 1", "workspace -1"), done);
    }

    @Test
    public void altUpAndDownStepThroughChannels() {
        press(KeyCode.DOWN, false, false, true, false);
        press(KeyCode.UP, false, false, true, false);

        assertEquals(List.of("channel 1", "channel -1"), done);
    }

    @Test
    public void plainArrowsAndTabDoNothing() {
        press(KeyCode.DOWN, false, false, false, false);
        press(KeyCode.TAB, false, false, false, false);

        assertTrue(done.isEmpty());
    }

    @Test
    public void shortcutCommaOpensTheSettings() {
        // Shortcut is Cmd on macOS and Ctrl elsewhere.
        boolean mac = System.getProperty("os.name").toLowerCase().contains("mac");
        press(KeyCode.COMMA, false, !mac, false, mac);

        assertEquals(List.of("settings"), done);
    }

    @Test
    public void typingOutsideATextFieldGoesToTheMessageBox() {
        type("h", false);

        assertEquals(List.of("typed h"), done);
    }

    @Test
    public void typingInATextFieldStaysThere() {
        textField.requestFocus();

        type("h", false);

        assertTrue(done.isEmpty());
    }

    @Test
    public void spacesAndShortcutsAreNotMoved() {
        type(" ", false);
        type("c", true);

        assertTrue(done.isEmpty());
    }

    @Test
    public void nothingHappensWhileBlocked() {
        blocked = true;

        press(KeyCode.TAB, false, true, false, false);
        type("h", false);

        assertTrue(done.isEmpty());
    }

    @Test
    public void aTypedKeyIsLeftAloneIfThereIsNowhereToWrite() {
        canWrite = false;
        KeyEvent event = typeEvent("h", false);

        button.fireEvent(event);

        assertTrue(done.isEmpty());
    }

    private void press(KeyCode key, boolean shift, boolean ctrl, boolean alt, boolean meta) {
        focused().fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", key, shift, ctrl, alt, meta));
    }

    private void type(String character, boolean ctrl) {
        focused().fireEvent(typeEvent(character, ctrl));
    }

    private static KeyEvent typeEvent(String character, boolean ctrl) {
        return new KeyEvent(KeyEvent.KEY_TYPED, character, "", KeyCode.UNDEFINED, false, ctrl, false, false);
    }

    private javafx.scene.Node focused() {
        return root.getScene().getFocusOwner() == null ? button : root.getScene().getFocusOwner();
    }
}
