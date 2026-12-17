package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

/** Notifying listeners stays private in the implementing class.*/
public interface HasWorkspaceViewListeners {
    public void addListener(WorkspaceViewListener listener);
    public void removeListener(WorkspaceViewListener listener);
}
