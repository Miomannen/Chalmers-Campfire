package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

public class WorkspaceView extends VBox implements WorkspaceItemListener {
    private Label title = new Label("Workspaces");
    ObservableList<WorkspaceItem> workspaces = FXCollections.observableArrayList();
    VBox list = new VBox();
    ScrollPane scrollPane = new ScrollPane(list);


    public WorkspaceView() {
        list.getChildren().addAll(workspaces);
        scrollPane.setHmin(480-40); //from window size in scene
        scrollPane.setMinSize(100, 480-40);
        this.getChildren().addAll(title, scrollPane);
        placeHolderListMaker();
        this.setMinSize(100, 480-40);
    }

    // Needs Channel-class and Controlls interface
    // private void addChannel(Channel channel)

    // this is a placeholder
    private void addWorkspace(String workspace) {

        list.getChildren().add(new WorkspaceItem(workspace, this));
    }

    private void placeHolderListMaker(){
        for(int i = 0; i<2; i++){
            addWorkspace("workspace " + i);
        }
    }

    //for test purposes, the same goes for this being a WOrkspaceItemListener
    @Override
    public void update(String workspace) {
        addWorkspace(workspace);
    }
}