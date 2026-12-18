package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.Node;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Predicate;

/**
 * The app's keyboard shortcuts, like in Slack and Discord where they have one.
 * Gets what to do as functions, so it doesn't depend on the views and can be tested on its own.
 */
public class KeyboardShortcuts {
    // SHORTCUT means Cmd on macOS and Ctrl on Windows/Linux.
    public static final KeyCombination OPEN_SETTINGS =
            new KeyCodeCombination(KeyCode.COMMA, KeyCombination.SHORTCUT_DOWN);
    // Ctrl also on macOS, like switching tabs in a browser. In the direct messages it switches the open
    // direct message's tabs instead (see View).
    static final KeyCombination NEXT_WORKSPACE =
            new KeyCodeCombination(KeyCode.TAB, KeyCombination.CONTROL_DOWN);
    static final KeyCombination PREVIOUS_WORKSPACE =
            new KeyCodeCombination(KeyCode.TAB, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN);
    static final KeyCombination NEXT_CHANNEL = new KeyCodeCombination(KeyCode.DOWN, KeyCombination.ALT_DOWN);
    static final KeyCombination PREVIOUS_CHANNEL = new KeyCodeCombination(KeyCode.UP, KeyCombination.ALT_DOWN);

    private final BooleanSupplier isBlocked;
    private final Runnable openSettings;
    private final IntConsumer stepWorkspace;
    private final IntConsumer stepChannel;
    private final Predicate<String> typeIntoMessageBox;

    /** The steps are 1 for down and -1 for up. typeIntoMessageBox returns false if there is nowhere to write.*/
    public KeyboardShortcuts(BooleanSupplier isBlocked, Runnable openSettings, IntConsumer stepWorkspace,
                             IntConsumer stepChannel, Predicate<String> typeIntoMessageBox) {
        this.isBlocked = isBlocked;
        this.openSettings = openSettings;
        this.stepWorkspace = stepWorkspace;
        this.stepChannel = stepChannel;
        this.typeIntoMessageBox = typeIntoMessageBox;
    }

    /** Filters on the root, so they run before the focused control. Otherwise, the message box
     * would use Ctrl+Tab itself to move the focus.*/
    public void installOn(Node root) {
        root.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
        root.addEventFilter(KeyEvent.KEY_TYPED, this::onKeyTyped);
    }

    private void onKeyPressed(KeyEvent event) {
        if (isBlocked.getAsBoolean()) {
            return;
        }
        if (OPEN_SETTINGS.match(event)) {
            openSettings.run();
        } else if (NEXT_WORKSPACE.match(event)) {
            stepWorkspace.accept(1);
        } else if (PREVIOUS_WORKSPACE.match(event)) {
            stepWorkspace.accept(-1);
        } else if (NEXT_CHANNEL.match(event)) {
            stepChannel.accept(1);
        } else if (PREVIOUS_CHANNEL.match(event)) {
            stepChannel.accept(-1);
        } else {
            return;
        }
        event.consume();
    }

    /** Typing when no text field has the focus writes in the message box, like in Discord.
     * Not for shortcuts (Ctrl/Cmd), and not for space and Enter, which press the focused button.*/
    private void onKeyTyped(KeyEvent event) {
        if (isBlocked.getAsBoolean()) {
            return;
        }
        String typed = event.getCharacter();
        boolean isText = !typed.isEmpty() && !typed.equals(KeyEvent.CHAR_UNDEFINED)
                && !typed.isBlank() && !Character.isISOControl(typed.codePointAt(0));
        boolean isShortcut = event.isControlDown() || event.isMetaDown();
        Node target = event.getTarget() instanceof Node node ? node : null;
        boolean isInTextField = target != null && target.getScene() != null
                && target.getScene().getFocusOwner() instanceof TextInputControl;
        if (isText && !isShortcut && !isInTextField && typeIntoMessageBox.test(typed)) {
            event.consume();
        }
    }
}
