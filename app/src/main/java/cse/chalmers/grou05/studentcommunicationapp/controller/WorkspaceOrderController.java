package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.WorkspacesListener;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceListDisplay;

import java.util.List;

/**
 * Controller for the order of the workspace list.
 * Moves dragged workspaces in the {@link Model} and shows the list again when the model has changed.
 */
public class WorkspaceOrderController implements WorkspacesListener {
    private final WorkspaceListDisplay display;

    public WorkspaceOrderController(Model model, WorkspaceListDisplay display) {
        this.display = display;
        display.setOnMoveWorkspace(model::moveWorkspace);
        model.addWorkspacesListener(this);
    }

    @Override
    public void onWorkspacesChanged(List<Workspace> workspaces) {
        display.showWorkspaces(workspaces);
    }
}
