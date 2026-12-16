package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.Node;

/**
 * Asks the user to confirm something before it is done, e.g. leaving a channel.
 * Kept as an interface so that views can ask without knowing how the question is shown.
 */
@FunctionalInterface
public interface Confirmation {
    /**
     * Shows the question. onConfirm is only run if the user presses the confirm button,
     * cancelling or closing the question does nothing.
     *
     * @param title a node, so that it can hold more than text, e.g. a channel's lock
     * @param confirmText the text on the confirm button, e.g. "Leave"
     */
    void ask(Node title, String text, String confirmText, Runnable onConfirm);
}
