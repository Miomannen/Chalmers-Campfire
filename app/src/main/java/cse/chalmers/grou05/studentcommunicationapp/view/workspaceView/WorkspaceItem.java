package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import java.util.ArrayList;
import java.util.List;

public class WorkspaceItem {
    Workspace workspace;
    List<WorkspaceItemListener> listeners = new ArrayList<>();

    public WorkspaceItem(Workspace workspace){
        this.workspace = workspace;
    }
    public WorkspaceItem(Workspace workspace, WorkspaceItemListener listener){
        this.workspace = workspace;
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
