package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class WorkspaceView extends VBox {
    private Label title = new Label("Workspaces");
    ObservableList<String> workspaces = FXCollections.observableArrayList();
    ListView<String> list = new ListView<>();

    public WorkspaceView() {
        list.setItems(workspaces);
        VBox.setVgrow(list, Priority.ALWAYS);
        this.setMaxWidth(75);
        this.setMinWidth(75);
        this.setMaxHeight(Double.MAX_VALUE);
        this.getChildren().addAll(title, list);
        placeHolderListMaker();
    }

    // Needs Channel-class and Controlls interface
    // private void addChannel(Channel channel)

    // this is a placeholder
    private void addWorkspace(String workspace) {
        workspaces.add(workspace);
    }

    private void placeHolderListMaker(){
        for(int i = 0; i<5; i++){
            addWorkspace("workspace " + i);
        }
    }
}