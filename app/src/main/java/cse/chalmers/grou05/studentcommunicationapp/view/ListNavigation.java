package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.Set;

/**
 * Keyboard rules for the workspace and channel lists. The arrow keys alone don't move in them, so
 * they never switch channel or workspace by accident. Instead View has shortcuts (Ctrl+Tab for
 * workspaces, Alt+Up/Down for channels) that step through them with selectRelative.
 */
public final class ListNavigation {
    private static final Set<KeyCode> NAVIGATION_KEYS = Set.of(
            KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT,
            KeyCode.KP_UP, KeyCode.KP_DOWN, KeyCode.KP_LEFT, KeyCode.KP_RIGHT,
            KeyCode.HOME, KeyCode.END, KeyCode.PAGE_UP, KeyCode.PAGE_DOWN);

    private ListNavigation() {}

    // Selects the item steps places down the list (up if negative), starting over at the other end.
    // Works like a click, so whoever listens to the selection is told about it.
    public static void selectRelative(ListView<?> listView, int steps) {
        int size = listView.getItems().size();
        if (size == 0) {
            return;
        }
        int current = Math.max(0, listView.getSelectionModel().getSelectedIndex());
        int next = Math.floorMod(current + steps, size);
        listView.getSelectionModel().select(next);
        listView.scrollTo(next);
    }

    public static void disableKeyboardNavigation(ListView<?> listView) {
        // A filter, so the key is stopped before the list's own key handling sees it.
        listView.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (NAVIGATION_KEYS.contains(event.getCode())) {
                event.consume();
            }
        });
    }
}
