package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

public interface HasWorkspaceViewListeners {
    public void addListener(WorkspaceViewListener listener);
    public void removeListener(WorkspaceViewListener listener);
    public void updateListeners(Workspace workspace);
}
