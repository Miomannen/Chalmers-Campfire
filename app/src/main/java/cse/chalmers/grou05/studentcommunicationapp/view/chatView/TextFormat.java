package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;

/**
 * The formats the message box has a button and a shortcut for. Each puts its markdown marker
 * around the selected text (see Markdown). SHORTCUT is Cmd on macOS and Ctrl elsewhere.
 */
enum TextFormat {
    BOLD("Bold", "**", new KeyCodeCombination(KeyCode.B, KeyCombination.SHORTCUT_DOWN)),
    ITALIC("Italic", "*", new KeyCodeCombination(KeyCode.I, KeyCombination.SHORTCUT_DOWN)),
    UNDERLINE("Underline", "__", new KeyCodeCombination(KeyCode.U, KeyCombination.SHORTCUT_DOWN)),
    // Shift, since Cmd + X is cut. The same as in Slack.
    STRIKETHROUGH("Strikethrough", "~~",
            new KeyCodeCombination(KeyCode.X, KeyCombination.SHORTCUT_DOWN, KeyCombination.SHIFT_DOWN));

    private final String name;
    private final String marker;
    private final KeyCombination shortcut;

    TextFormat(String name, String marker, KeyCombination shortcut) {
        this.name = name;
        this.marker = marker;
        this.shortcut = shortcut;
    }

    String marker() {
        return marker;
    }

    KeyCombination shortcut() {
        return shortcut;
    }

    // E.g. "Bold (⌘B)" on macOS and "Bold (Ctrl+B)" elsewhere, for the button's tooltip.
    String description() {
        return name + " (" + shortcut.getDisplayText() + ")";
    }
}
