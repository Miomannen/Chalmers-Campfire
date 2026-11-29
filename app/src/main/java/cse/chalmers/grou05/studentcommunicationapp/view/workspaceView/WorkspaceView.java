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

public class WorkspaceView extends VBox implements WorkspaceItemListener, HasWorkspaceViewListeners {
    ObservableList<Workspace> workspaces = FXCollections.observableArrayList();
    List<WorkspaceViewListener> listeners = new ArrayList<>();

    ListView<Workspace> listView = new ListView<>();

    String viewTitle = "Workspaces";


    ChannelView channelView;


    VBox list = new VBox();
    ScrollPane scrollPane = new ScrollPane(list);
    VBox workspaceColumn;




    public WorkspaceView(List<Workspace> modelWorkspaces) {
        workspaces.addAll(modelWorkspaces);
        listView.setItems(workspaces);
        Label title = new Label(viewTitle);
        this.getChildren().addAll(title, listView);
        listView.getSelectionModel().selectedItemProperty().addListener(
                new ChangeListener<Workspace>() {
                    @Override
                    public void changed(ObservableValue<? extends Workspace> observableValue, Workspace oldVal, Workspace newVal) {
                        updateListeners(newVal);
                    }
                });
        listView.getSelectionModel().select(0);



        /*createWorkspaceColumn();
        this.channelView = new ChannelView(modelWorkspaces.getFirst().getAllChannels());
        for(Workspace w: modelWorkspaces){
            addWorkspace(w);
        }
        //placeHolderListMaker();
        this.getChildren().addAll(workspaceColumn, this.channelView);*/
    }

    private void addWorkspace(Workspace workspace) {
        list.getChildren().add(new WorkspaceItem(workspace, this));
    }

    public ChannelView getChannelView(){
        return channelView;
    }

    /*
    private void createWorkspaceColumn(){
        workspaceColumn = new VBox();
        list.getChildren().addAll(workspaces);
        Label titleBox = new Label(title);
        workspaceColumn.getChildren().addAll(titleBox, scrollPane);

        scrollPane.setHmin(480-40); //from window size in scene
        scrollPane.setMinSize(100, 480-40);

        workspaceColumn.setMinSize(100, 480-40);
    }*/


    @Override
    public void update(Workspace workspace) {
        System.out.println("item pressed (called from WorkspaceView");;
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