package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

/**
 * One workspace in the workspace search: its id, so that it can be joined, its name,
 * and whether you are already a member. Decided by the controller, so the view only shows it.
 */
public record WorkspaceSearchResult(String id, String name, boolean member) {
}
