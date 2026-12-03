package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import javafx.scene.control.ListCell;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;

import java.util.function.BiConsumer;

// A workspace title that can be clicked, or dragged to another place in the list.
class WorkspaceCell extends ListCell<Workspace> {
    private static final String DROP_ABOVE_STYLE = "-fx-border-color: #1a73e8 transparent transparent transparent; -fx-border-width: 2;";
    private static final String DROP_BELOW_STYLE = "-fx-border-color: transparent transparent #1a73e8 transparent; -fx-border-width: 2;";

    private final BiConsumer<Workspace, Integer> onMove;
    // Stored when the drag starts, since the cell can get another workspace if the list is scrolled during the drag.
    private Workspace dragged;

    WorkspaceCell(BiConsumer<Workspace, Integer> onMove) {
        this.onMove = onMove;

        // A ListCell normally selects when the mouse is pressed, which would open a workspace
        // as soon as you start to drag it. So it's selected when the click is finished instead.
        addEventFilter(MouseEvent.MOUSE_PRESSED, MouseEvent::consume);
        setOnMouseClicked(this::select);

        setOnDragDetected(this::startDrag);
        setOnDragOver(this::showDropPosition);
        setOnDragExited(e -> setStyle(null));
        setOnDragDropped(this::drop);
        setOnDragDone(e -> dragged = null);
    }

    @Override
    protected void updateItem(Workspace workspace, boolean empty) {
        super.updateItem(workspace, empty);
        setText(empty || workspace == null ? null : workspace.toString());
        setStyle(null);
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
        Dragboard dragboard = startDragAndDrop(TransferMode.MOVE);
        // A drag needs some content to start. The moved workspace is read from the cell where the drag started.
        ClipboardContent content = new ClipboardContent();
        content.putString(dragged.getName());
        dragboard.setContent(content);
        dragboard.setDragView(snapshot(null, null));
        event.consume();
    }

    private void showDropPosition(DragEvent event) {
        if (!isWorkspaceFromThisList(event)) {
            return;
        }
        event.acceptTransferModes(TransferMode.MOVE);
        if (!isEmpty()) {
            setStyle(isInUpperHalf(event) ? DROP_ABOVE_STYLE : DROP_BELOW_STYLE);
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

    // Dropping on the empty space below the titles means last in the list.
    private int dropIndex(DragEvent event, int from) {
        int size = getListView().getItems().size();
        int gap = isEmpty() ? size : getIndex() + (isInUpperHalf(event) ? 0 : 1);
        // The workspace leaves its old place first, so everything after it moves up one step.
        return gap > from ? gap - 1 : gap;
    }

    private boolean isInUpperHalf(DragEvent event) {
        return event.getY() < getHeight() / 2;
    }

    private boolean isWorkspaceFromThisList(DragEvent event) {
        return event.getGestureSource() instanceof WorkspaceCell source
                && source.getListView() == getListView() && source.dragged != null;
    }
}
