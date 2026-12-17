package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

/**
 * Receives workspace-selection changes from the workspace rail.
 * Controllers use this callback to replace the channel list for the selected workspace.
 */
public interface WorkspaceViewListener {
    /**
     * Reports the newly selected workspace, or {@code null} if no workspace is selected.
     *
     * @param workspace the selected workspace
     */
    public void updateWorkspaceChoice(Workspace workspace);
}
