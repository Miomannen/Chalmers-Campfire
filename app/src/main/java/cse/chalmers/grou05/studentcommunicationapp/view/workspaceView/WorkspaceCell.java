package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.Initials;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.util.function.BiConsumer;

// A round workspace icon that can be clicked, or dragged to another place in the list.
// How it looks (also when selected or when something is dragged over it) is in style.css.
class WorkspaceCell extends ListCell<Workspace> {
    // Shows a line above or below the cell where the dragged workspace would land.
    private static final PseudoClass DROP_ABOVE = PseudoClass.getPseudoClass("drop-above");
    private static final PseudoClass DROP_BELOW = PseudoClass.getPseudoClass("drop-below");

    // The workspace's initials in a circle.
    private final Label icon = new Label();
    // The small bar at the left edge that marks the selected workspace.
    private final Region indicator = new Region();
    private final StackPane content = new StackPane(indicator, icon);
    // The workspace's full name next to the icon, shown right away on hover.
    private final NameBubble nameBubble = new NameBubble();

    private final BiConsumer<Workspace, Integer> onMove;
    // Stored when the drag starts, since the cell can get another workspace if the list is scrolled during the drag.
    private Workspace dragged;

    WorkspaceCell(BiConsumer<Workspace, Integer> onMove) {
        this.onMove = onMove;

        getStyleClass().add("workspace-cell");
        icon.getStyleClass().add("workspace-icon");
        indicator.getStyleClass().add("workspace-indicator");
        StackPane.setAlignment(indicator, Pos.CENTER_LEFT);
        // As wide as the cell (and so the rail), so the indicator ends up at the rail's left edge.
        // The rail's width is only set in style.css.
        content.prefWidthProperty().bind(widthProperty());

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

        setOnDragDetected(this::startDrag);
        setOnDragOver(this::showDropPosition);
        setOnDragExited(e -> clearDropPosition());
        setOnDragDropped(this::drop);
        setOnDragDone(e -> dragged = null);
    }

    @Override
    protected void updateItem(Workspace workspace, boolean empty) {
        super.updateItem(workspace, empty);
        setText(null);
        clearDropPosition();
        if (empty || workspace == null) {
            setGraphic(null);
            nameBubble.hide();
        } else {
            icon.setText(Initials.of(workspace.getName()));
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

    private void startDrag(MouseEvent event) {
        if (isEmpty() || event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        dragged = getItem();
        // The bubble would stay in place while the icon follows the mouse.
        nameBubble.hide();
        Dragboard dragboard = startDragAndDrop(TransferMode.MOVE);
        // A drag needs some content to start. The moved workspace is read from the cell where the drag started.
        ClipboardContent content = new ClipboardContent();
        content.putString(dragged.getName());
        dragboard.setContent(content);
        // Only the icon follows the mouse, without the cell's background around it.
        SnapshotParameters transparent = new SnapshotParameters();
        transparent.setFill(Color.TRANSPARENT);
        dragboard.setDragView(icon.snapshot(transparent, null));
        event.consume();
    }

    private void showDropPosition(DragEvent event) {
        if (!isWorkspaceFromThisList(event)) {
            return;
        }
        event.acceptTransferModes(TransferMode.MOVE);
        if (!isEmpty()) {
            boolean above = isInUpperHalf(event);
            pseudoClassStateChanged(DROP_ABOVE, above);
            pseudoClassStateChanged(DROP_BELOW, !above);
        }
        event.consume();
    }

    private void drop(DragEvent event) {
        if (!isWorkspaceFromThisList(event)) {
            return;
        }
        Workspace workspace = ((WorkspaceCell) event.getGestureSource()).dragged;
        int from = getListView().getItems().indexOf(workspace);
        int to = dropIndex(event, from);
        event.setDropCompleted(true);
        event.consume();
        if (to != from) {
            onMove.accept(workspace, to);
        }
    }

    // Dropping on the empty space below the icons means last in the list.
    private int dropIndex(DragEvent event, int from) {
        int size = getListView().getItems().size();
        int gap = isEmpty() ? size : getIndex() + (isInUpperHalf(event) ? 0 : 1);
        // The workspace leaves its old place first, so everything after it moves up one step.
        return gap > from ? gap - 1 : gap;
    }

    // Next to the rail's edge (the cell is as wide as the rail), centered on the icon.
    private void showNameBubble() {
        if (isEmpty() || dragged != null) {
            return;
        }
        nameBubble.showBeside(this, icon);
    }

    private void clearDropPosition() {
        pseudoClassStateChanged(DROP_ABOVE, false);
        pseudoClassStateChanged(DROP_BELOW, false);
    }

    private boolean isInUpperHalf(DragEvent event) {
        return event.getY() < getHeight() / 2;
    }

    private boolean isWorkspaceFromThisList(DragEvent event) {
        return event.getGestureSource() instanceof WorkspaceCell source
                && source.getListView() == getListView() && source.dragged != null;
    }
}
