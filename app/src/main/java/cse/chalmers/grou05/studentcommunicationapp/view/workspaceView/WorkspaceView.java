package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.ListNavigation;
import cse.chalmers.grou05.studentcommunicationapp.view.Listeners;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

/** The rail of workspace icons on the far left.*/
public class WorkspaceView extends VBox implements HasWorkspaceViewListeners, WorkspaceListDisplay {
    private final ObservableList<Workspace> workspaces = FXCollections.observableArrayList();
    private final Listeners<WorkspaceViewListener> listeners = new Listeners<>();
    private final ListView<Workspace> listView = new ListView<>(workspaces);

    /** Does nothing until a controller registers a real handler*/
    private BiConsumer<Workspace, Integer> onMoveWorkspace = (workspace, index) -> {};
    /** Reordering the list makes the selection jump around, which isn't a choice by the user.*/
    private boolean isUpdatingList = false;

    public WorkspaceView(List<Workspace> modelWorkspaces) {
        workspaces.addAll(modelWorkspaces);
        listView.setCellFactory(list -> new WorkspaceCell((workspace, index) -> onMoveWorkspace.accept(workspace, index)));
        new DragAutoScroller(listView);
        ListNavigation.disableKeyboardNavigation(listView);
        listView.setPlaceholder(new Label("None"));
        VBox.setVgrow(listView, Priority.ALWAYS);
        getStyleClass().add("workspace-rail");
        this.setMaxHeight(Double.MAX_VALUE);
        // No title: the icons show their full name on hover.
        this.getChildren().add(listView);

        listView.getSelectionModel().selectedItemProperty().addListener((observable, oldWorkspace, newWorkspace) -> {
            if (!isUpdatingList) {
                updateListeners(newWorkspace);
            }
        });
        listView.getSelectionModel().select(0);
    }

    @Override
    public void addListener(WorkspaceViewListener listener) {
        listeners.add(listener);
        listener.updateWorkspaceChoice(listView.getSelectionModel().getSelectedItem());
    }

    @Override
    public void removeListener(WorkspaceViewListener listener) {
        listeners.remove(listener);
    }

    @Override
    public void setOnMoveWorkspace(BiConsumer<Workspace, Integer> handler) {
        this.onMoveWorkspace = Objects.requireNonNull(handler);
    }

    @Override
    public void showWorkspaces(List<Workspace> newWorkspaces) {
        Workspace selected = listView.getSelectionModel().getSelectedItem();
        isUpdatingList = true;
        try {
            listView.getSelectionModel().clearSelection();
            workspaces.setAll(newWorkspaces);
            if (newWorkspaces.contains(selected)) {
                listView.getSelectionModel().select(selected);
            }
        } finally {
            isUpdatingList = false;
        }
    }

    public void selectRelative(int steps) {
        ListNavigation.selectRelative(listView, steps);
    }

    private void updateListeners(Workspace workspace) {
        listeners.forEach(listener -> listener.updateWorkspaceChoice(workspace));
    }
}
