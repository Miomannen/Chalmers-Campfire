package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

/** Lets a controller select a workspace in the rail, as if the user had clicked it. */
public interface WorkspaceSelectDisplay {
    /** Selects the workspace and tells the rail's listeners, so its channels are shown. */
    void selectWorkspace(Workspace workspace);
}
