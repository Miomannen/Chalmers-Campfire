package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * A question with a Cancel and a red confirm button, for actions that are hard to undo.
 * Shown in a {@link ModalOverlay} like the other dialogs, see {@link View}.
 */
public class ConfirmDialog extends VBox {
    private final StackPane title = new StackPane();
    private final Label text = new Label();
    private final Button cancel = new Button("Cancel");
    private final Button confirm = new Button();
    private final Runnable close;

    /** @param close closes the dialog, after a button has been pressed */
    public ConfirmDialog(Runnable close) {
        this.close = close;
        getStyleClass().add("confirm-dialog");
        title.getStyleClass().add("confirm-title");
        text.getStyleClass().add("dialog-subtitle");
        text.setWrapText(true);
        VBox heading = new VBox(title, text);
        heading.getStyleClass().add("dialog-heading");

        confirm.getStyleClass().add("danger");
        cancel.setOnAction(event -> this.close.run());
        // Enter cancels, so the action is never confirmed by accident.
        cancel.setDefaultButton(true);

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox buttons = new HBox(space, cancel, confirm);
        buttons.getStyleClass().add("confirm-buttons");

        getChildren().addAll(heading, buttons);
    }

    // The text wraps, so its height depends on the width. Without a width JavaFX measures it as one
    // line, the card is made too low and the text has to be scrolled. So the dialog's own width is used.
    @Override
    protected double computePrefHeight(double width) {
        return super.computePrefHeight(width < 0 ? prefWidth(-1) : width);
    }

    /** Fills in the question. The dialog is closed before onConfirm is run. */
    public void show(Node titleNode, String bodyText, String confirmText, Runnable onConfirm) {
        title.getChildren().setAll(titleNode);
        text.setText(bodyText);
        confirm.setText(confirmText);
        confirm.setOnAction(event -> {
            close.run();
            onConfirm.run();
        });
    }

    /** Puts the focus on Cancel, the safe choice. */
    public void focusCancel() {
        cancel.requestFocus();
    }
}
