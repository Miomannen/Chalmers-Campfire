package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.StyleGuide;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.image.Image;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class WorkspaceItem extends Button implements HasWorkspaceItemListeners {
    List<WorkspaceItemListener> listeners = new ArrayList<>();
    
    ///////////////////////////////////////////////

    /*
    // remove once Workspace-class is implemented
    String workspace;
    //Remove the two placeholder instances once Workspace-class is implemented
    public WorkspaceItem(String workspace){
        this.workspace = workspace;
        this.setText(workspace);
        this.setMinSize(StyleGuide.itemSizeX, StyleGuide.itemSizeY);
        this.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                updateListeners();
            }
        });
    }

    public WorkspaceItem(String workspace, WorkspaceItemListener listener){
        this.workspace = workspace;
        this.setText(workspace);
        this.setMinSize(StyleGuide.itemSizeX, StyleGuide.itemSizeY);
        this.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                updateListeners();
            }
        });
        listeners.add(listener);
    }
    /*
    public WorkspaceItem(String workspace, WorkspaceItemListener listener){
        this.workspace = workspace;
        this.setText(workspace);
        listeners.add(listener);
    }*/
    /////////////////////////////////////////////



    Workspace workspace;

    public WorkspaceItem(Workspace workspace){
        this.workspace = workspace;
        this.setText(workspace.getName());
        this.setMinSize(StyleGuide.itemSizeX, StyleGuide.itemSizeY);
        this.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                updateListeners();
            }
        });

    }
    public WorkspaceItem(Workspace workspace, WorkspaceItemListener listener){
        this.workspace = workspace;
        this.setText(workspace.getName());
        this.setMinSize(StyleGuide.itemSizeX, StyleGuide.itemSizeY);
        this.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                updateListeners();
            }
        });
        listeners.add(listener);
    }

     public Workspace getWorkspace(){
     return workspace;
     }
     public String getName(){
     return workspace.getName();
     }

    public void addListener(WorkspaceItemListener listener){
        listeners.add(listener);
    }
    public void removeListener(WorkspaceItemListener listener){
        listeners.remove(listener);
    }
    public void updateListeners(){
        for (WorkspaceItemListener l : listeners){
            l.update(workspace);
        }
    }

}
