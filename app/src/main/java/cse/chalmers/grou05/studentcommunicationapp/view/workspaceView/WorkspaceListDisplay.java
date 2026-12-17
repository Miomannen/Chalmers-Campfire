package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

import java.util.List;
import java.util.function.BiConsumer;

/** The only things WorkspaceOrderController needs from the workspace list.*/
public interface WorkspaceListDisplay {
    /** Shows the workspaces in the given order and keeps the selected one.*/
    void showWorkspaces(List<Workspace> workspaces);
    /** The handler gets the dragged workspace and the index it should end up at.*/
    void setOnMoveWorkspace(BiConsumer<Workspace, Integer> handler);
}
