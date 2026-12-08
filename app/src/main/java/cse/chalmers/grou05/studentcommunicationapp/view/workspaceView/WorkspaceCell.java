package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.Initials;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.function.BiConsumer;

// A round workspace icon that can be clicked, or dragged to another place in the list (see WorkspaceDrag).
// How it looks (also when selected or when something is dragged over it) is in style.css.
class WorkspaceCell extends ListCell<Workspace> {
    // The workspace's initials in a circle.
    private final Label icon = new Label();
    // The small bar at the left edge that marks the selected workspace.
    private final Region indicator = new Region();
    private final StackPane content = new StackPane(indicator, icon);
    // The workspace's full name next to the icon, shown right away on hover.
    private final NameBubble nameBubble = new NameBubble();
    // Package-private so WorkspaceDrag can read which workspace a drag started from.
    final WorkspaceDrag drag;

    WorkspaceCell(BiConsumer<Workspace, Integer> onMove) {
        getStyleClass().add("workspace-cell");
        icon.getStyleClass().add("workspace-icon");
        indicator.getStyleClass().add("workspace-indicator");
        StackPane.setAlignment(indicator, Pos.CENTER_LEFT);
        // As wide as the cell (and so the rail), so the indicator ends up at the rail's left edge.
        // The rail's width is only set in style.css.
        content.prefWidthProperty().bind(widthProperty());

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
            nameBubble.hide();
        } else {
            icon.setText(Initials.forWorkspace(workspace.getName()));
            nameBubble.setText(workspace.getName());
            setGraphic(content);
        }
    }

    private void select(MouseEvent event) {
        if (isEmpty() || event.getButton() != MouseButton.PRIMARY || !event.isStillSincePress()) {
            return;
        }
        getListView().requestFocus();
        getListView().getSelectionModel().select(getIndex());
    }

    // Next to the rail's edge (the cell is as wide as the rail), centered on the icon.
    private void showNameBubble() {
        if (isEmpty() || drag.isDragging()) {
            return;
        }
        nameBubble.showBeside(this, icon);
    }
}
