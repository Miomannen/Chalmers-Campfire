package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.Initials;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableBooleanValue;
import javafx.geometry.Pos;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * A round workspace icon that can be clicked, or dragged to another place in the list (see WorkspaceDrag).
 * Right-clicking it shows a menu for leaving the workspace.
 */
class WorkspaceCell extends ListCell<Workspace> {
    private final Label icon = new Label();
    /** The small bar at the left edge that marks the selected workspace.*/
    private final Region indicator = new Region();
    private final StackPane content = new StackPane(indicator, icon);
    private final NameBubble nameBubble = new NameBubble();
    private final ContextMenu menu = new ContextMenu();
    /** Package-private so WorkspaceDrag can read which workspace a drag started from.*/
    final WorkspaceDrag drag;

    // leaveEnabled turns "Leave workspace" off, e.g. for the last workspace.
    WorkspaceCell(BiConsumer<Workspace, Integer> onMove, Consumer<Workspace> onLeave, ObservableBooleanValue leaveEnabled) {
        getStyleClass().add("workspace-cell");
        icon.getStyleClass().add("workspace-icon");
        indicator.getStyleClass().add("workspace-indicator");
        StackPane.setAlignment(indicator, Pos.CENTER_LEFT);
        // As wide as the rail, so the indicator ends up at its left edge.
        content.prefWidthProperty().bind(widthProperty());

        menu.getStyleClass().add("app-menu");
        MenuItem leave = new MenuItem("Leave workspace");
        leave.getStyleClass().add("danger-item");
        leave.disableProperty().bind(Bindings.not(leaveEnabled));
        leave.setOnAction(event -> onLeave.accept(getItem()));
        menu.getItems().add(leave);
        // The name bubble would cover the menu.
        menu.setOnShowing(event -> nameBubble.hide());

        // The bubble would stay in place while the icon follows the mouse.
        drag = new WorkspaceDrag(this, icon, onMove, nameBubble::hide);

        hoverProperty().addListener((obs, wasHovered, isHovered) -> {
            if (isHovered) {
                showNameBubble();
            } else {
                nameBubble.hide();
            }
        });

        // A ListCell normally selects when the mouse is pressed, which would open a workspace
        // as soon as you start to drag it. So it's selected when the click is finished instead.
        addEventFilter(MouseEvent.MOUSE_PRESSED, MouseEvent::consume);
        setOnMouseClicked(this::select);
    }

    @Override
    protected void updateItem(Workspace workspace, boolean empty) {
        super.updateItem(workspace, empty);
        setText(null);
        drag.clearDropPosition();
        if (empty || workspace == null) {
            setGraphic(null);
            setContextMenu(null);
            nameBubble.hide();
        } else {
            icon.setText(Initials.forWorkspace(workspace.getName()));
            nameBubble.setText(workspace.getName());
            setGraphic(content);
            setContextMenu(menu);
        }
    }

    private void select(MouseEvent event) {
        if (isEmpty() || event.getButton() != MouseButton.PRIMARY || !event.isStillSincePress()) {
            return;
        }
        getListView().requestFocus();
        getListView().getSelectionModel().select(getIndex());
    }

    private void showNameBubble() {
        if (isEmpty() || drag.isDragging()) {
            return;
        }
        nameBubble.showBeside(this, icon);
    }
}
