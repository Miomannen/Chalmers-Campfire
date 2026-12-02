package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelView;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelViewListener;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

public class WorkspaceView extends VBox implements HasWorkspaceViewListeners, WorkspaceListDisplay {
    ObservableList<Workspace> workspaces = FXCollections.observableArrayList();
    List<WorkspaceViewListener> listeners = new ArrayList<>();

    ListView<Workspace> listView = new ListView<>();

    String viewTitle = "Workspaces";

    // Does nothing until a controller registers a real handler
    private BiConsumer<Workspace, Integer> onMoveWorkspace = (workspace, index) -> {};
    // Reordering the list makes the selection jump around, which isn't a choice by the user.
    private boolean isUpdatingList = false;

    public WorkspaceView(List<Workspace> modelWorkspaces) {
        workspaces.addAll(modelWorkspaces);
        listView.setItems(workspaces);
        listView.setCellFactory(list -> new WorkspaceCell((workspace, index) -> onMoveWorkspace.accept(workspace, index)));
        listView.setPlaceholder(new Label("No workspaces"));
        Label title = new Label(viewTitle);
        this.getChildren().addAll(title, listView);
        listView.getSelectionModel().selectedItemProperty().addListener(
                new ChangeListener<Workspace>() {
                    @Override
                    public void changed(ObservableValue<? extends Workspace> observableValue, Workspace oldVal, Workspace newVal) {
                        if (!isUpdatingList) {
                            updateListeners(newVal);
                        }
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

    private void updateListeners(Workspace workspace) {
        for (WorkspaceViewListener l : listeners){
            l.updateWorkspaceChoice(workspace);
        }
    }
}