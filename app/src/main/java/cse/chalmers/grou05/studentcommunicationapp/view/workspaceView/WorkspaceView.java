package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

public class WorkspaceView extends VBox {
    private Label title = new Label("Workspaces");
    ObservableList<WorkspaceItem> workspaces = FXCollections.observableArrayList();
    //ListView<String> list = new ListView<>();
    VBox list = new VBox();
    ScrollPane scrollPane = new ScrollPane(list);


    public WorkspaceView() {
        //list.setItems(workspaces);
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

        list.getChildren().add(new WorkspaceItem(workspace));
    }

    private void placeHolderListMaker(){
        for(int i = 0; i<20; i++){
            addWorkspace("workspace " + i);
        }
    }
}