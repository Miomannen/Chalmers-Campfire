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
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class WorkspaceView extends VBox implements HasWorkspaceViewListeners {
    ObservableList<Workspace> workspaces = FXCollections.observableArrayList();
    List<WorkspaceViewListener> listeners = new ArrayList<>();

    ListView<Workspace> listView = new ListView<>();

    String viewTitle = "Workspaces";

    public WorkspaceView(List<Workspace> modelWorkspaces) {
        workspaces.addAll(modelWorkspaces);
        listView.setItems(workspaces);
        Label title = new Label(viewTitle);
        VBox.setVgrow(listView, Priority.ALWAYS);
        this.setMaxWidth(75);
        this.setMinWidth(75);
        this.setMaxHeight(Double.MAX_VALUE);
        this.getChildren().addAll(title, listView);
        listView.getSelectionModel().selectedItemProperty().addListener(
                new ChangeListener<Workspace>() {
                    @Override
                    public void changed(ObservableValue<? extends Workspace> observableValue, Workspace oldVal, Workspace newVal) {
                        updateListeners(newVal);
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

    }

    @Override
    public void updateListeners(Workspace workspace) {
        for (WorkspaceViewListener l : listeners){
            l.updateWorkspaceChoice(workspace);
        }
    }
}