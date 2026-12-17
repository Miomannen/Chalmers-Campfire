package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

import java.util.function.Consumer;

/** The only things LeaveWorkspaceController needs from the workspace rail. */
public interface WorkspaceLeaveDisplay {
    /** Called with the workspace when the user chooses to leave it. */
    void setOnLeave(Consumer<Workspace> handler);

    /** Turns the option to leave on or off, e.g. off when only one workspace is left. */
    void setLeaveEnabled(boolean enabled);

    /**
     * Asks the user to confirm leaving the workspace.
     * onConfirm is only run if the user confirms, cancelling does nothing.
     */
    void confirmLeave(String workspaceName, Runnable onConfirm);
}
