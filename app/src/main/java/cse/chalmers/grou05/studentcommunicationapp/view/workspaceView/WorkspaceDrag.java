package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.paint.Color;

import java.util.function.BiConsumer;

/**
 * Lets a workspace be dragged to another place in the rail. Installed on every WorkspaceCell, which is
 * both where a drag starts and where it can be dropped. The line showing where it will land is
 * drawn by style.css (:drop-above and :drop-below).
 */
class WorkspaceDrag {
    private static final PseudoClass DROP_ABOVE = PseudoClass.getPseudoClass("drop-above");
    private static final PseudoClass DROP_BELOW = PseudoClass.getPseudoClass("drop-below");

    private final WorkspaceCell cell;
    // Follows the mouse during the drag.
    private final Node dragImage;
    private final BiConsumer<Workspace, Integer> onMove;
    private final Runnable onDragStarted;
    // Stored when the drag starts, since the cell can get another workspace if the list is scrolled during the drag.
    private Workspace dragged;

    WorkspaceDrag(WorkspaceCell cell, Node dragImage, BiConsumer<Workspace, Integer> onMove, Runnable onDragStarted) {
        this.cell = cell;
        this.dragImage = dragImage;
        this.onMove = onMove;
        this.onDragStarted = onDragStarted;

        cell.setOnDragDetected(this::startDrag);
        cell.setOnDragOver(this::showDropPosition);
        cell.setOnDragExited(event -> clearDropPosition());
        cell.setOnDragDropped(this::drop);
        cell.setOnDragDone(event -> dragged = null);
    }

    boolean isDragging() {
        return dragged != null;
    }

    void clearDropPosition() {
        cell.pseudoClassStateChanged(DROP_ABOVE, false);
        cell.pseudoClassStateChanged(DROP_BELOW, false);
    }

    /**
     * Where a workspace dragged from index from ends up when it's dropped.
     * @param size         how many workspaces there are
     * @param targetIndex  the index of the cell it's dropped on, or -1 for the empty space below the icons
     * @param inUpperHalf  if it's dropped on the upper half of that cell (then it goes above it)
     */
    static int dropIndex(int size, int targetIndex, boolean inUpperHalf, int from) {
        int gap = targetIndex < 0 ? size : targetIndex + (inUpperHalf ? 0 : 1);
        // The workspace leaves its old place first, so everything after it moves up one step.
        return gap > from ? gap - 1 : gap;
    }

    private void startDrag(MouseEvent event) {
        if (cell.isEmpty() || event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        dragged = cell.getItem();
        onDragStarted.run();
        Dragboard dragboard = cell.startDragAndDrop(TransferMode.MOVE);
        // A drag needs some content to start. The moved workspace is read from the cell where the drag started.
        ClipboardContent content = new ClipboardContent();
        content.putString(dragged.getName());
        dragboard.setContent(content);
        // Only the icon follows the mouse, without the cell's background around it.
        SnapshotParameters transparent = new SnapshotParameters();
        transparent.setFill(Color.TRANSPARENT);
        dragboard.setDragView(dragImage.snapshot(transparent, null));
        event.consume();
    }

    private void showDropPosition(DragEvent event) {
        if (draggedFromThisList(event) == null) {
            return;
        }
        event.acceptTransferModes(TransferMode.MOVE);
        if (!cell.isEmpty()) {
            boolean above = isInUpperHalf(event);
            cell.pseudoClassStateChanged(DROP_ABOVE, above);
            cell.pseudoClassStateChanged(DROP_BELOW, !above);
        }
        event.consume();
    }

    private void drop(DragEvent event) {
        Workspace workspace = draggedFromThisList(event);
        if (workspace == null) {
            return;
        }
        int size = cell.getListView().getItems().size();
        int from = cell.getListView().getItems().indexOf(workspace);
        int to = dropIndex(size, cell.isEmpty() ? -1 : cell.getIndex(), isInUpperHalf(event), from);
        event.setDropCompleted(true);
        event.consume();
        if (to != from) {
            onMove.accept(workspace, to);
        }
    }

    private boolean isInUpperHalf(DragEvent event) {
        return event.getY() < cell.getHeight() / 2;
    }

    // The workspace being dragged, if the drag started in a cell of the same list. Otherwise null.
    private Workspace draggedFromThisList(DragEvent event) {
        if (event.getGestureSource() instanceof WorkspaceCell source && source.getListView() == cell.getListView()) {
            return source.drag.dragged;
        }
        return null;
    }
}
