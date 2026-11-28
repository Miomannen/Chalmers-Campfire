package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class WorkspaceView extends HBox implements WorkspaceItemListener {
    ObservableList<WorkspaceItem> workspaces = FXCollections.observableArrayList();
    VBox list = new VBox();
    ScrollPane scrollPane = new ScrollPane(list);
    VBox workspaceColumn;
    ChannelView channelView;
    String title = "Workspaces";


    public WorkspaceView(List<Workspace> modelWorkspaces) {
        createWorkspaceColumn();
        this.channelView = new ChannelView(modelWorkspaces.getFirst().getAllChannels());
        for(Workspace w: modelWorkspaces){
            addWorkspace(w);
        }
        //placeHolderListMaker();

        this.getChildren().addAll(workspaceColumn, this.channelView);

        System.out.println("got here");
    }

    // Needs Channel-class and Controlls interface
    // private void addChannel(Channel channel)

    // this is a placeholder
    private void addWorkspace(Workspace workspace) {

        list.getChildren().add(new WorkspaceItem(workspace, this));
    }

    /*private void placeHolderListMaker(){
        for(int i = 0; i<2; i++){
            addWorkspace("workspace " + i);
        }
    }*/

    public ChannelView getChannelView(){
        return channelView;
    }

    private void createWorkspaceColumn(){
        workspaceColumn = new VBox();
        list.getChildren().addAll(workspaces);
        Label titleBox = new Label(title);
        workspaceColumn.getChildren().addAll(titleBox, scrollPane);

        scrollPane.setHmin(480-40); //from window size in scene
        scrollPane.setMinSize(100, 480-40);

        workspaceColumn.setMinSize(100, 480-40);
    }


    @Override
    public void update(Workspace workspace) {
        addWorkspace(workspace);
    }
}