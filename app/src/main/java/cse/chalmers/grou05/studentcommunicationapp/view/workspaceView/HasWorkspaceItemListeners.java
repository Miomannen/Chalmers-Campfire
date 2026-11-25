package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

public interface HasWorkspaceItemListeners {
    public void addListener(WorkspaceItemListener listener);
    public void removeListener(WorkspaceItemListener listener);
    public void updateListeners();
}
