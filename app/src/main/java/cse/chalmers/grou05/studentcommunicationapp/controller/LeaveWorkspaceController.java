package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceLeaveDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceSelectDisplay;

/**
 * Controller for leaving a workspace.
 * Asks the {@link WorkspaceLeaveDisplay} to confirm first, leaves through the {@link Model}
 * and then selects the model's active workspace in the {@link WorkspaceSelectDisplay}.
 * The option is turned off while the {@link Model} says the last workspace is left.
 */
public class LeaveWorkspaceController {
    private final Model model;
    private final WorkspaceLeaveDisplay display;
    private final WorkspaceSelectDisplay rail;

    public LeaveWorkspaceController(Model model, WorkspaceLeaveDisplay display, WorkspaceSelectDisplay rail) {
        this.model = model;
        this.display = display;
        this.rail = rail;

        display.setOnLeave(this::leave);
        display.setLeaveEnabled(model.canLeaveWorkspace());
        // Joining and leaving changes whether there is more than one workspace.
        model.addWorkspacesListener(workspaces -> display.setLeaveEnabled(model.canLeaveWorkspace()));
    }

    // The option is turned off for the last workspace, but the model's rule is checked again here.
    private void leave(Workspace workspace) {
        if (!model.canLeaveWorkspace()) {
            return;
        }
        display.confirmLeave(workspace.getName(), () -> leaveNow(workspace));
    }

    // If the active workspace was left, the model has chosen a new one, which the rail selects so its channels are shown.
    private void leaveNow(Workspace workspace) {
        model.leaveWorkspace(workspace);
        rail.selectWorkspace(model.getActiveWorkspace());
    }
}
