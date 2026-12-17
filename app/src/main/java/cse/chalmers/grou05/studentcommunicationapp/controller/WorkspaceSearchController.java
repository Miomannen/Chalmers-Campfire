package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceSearchDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceSearchResult;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceSelectDisplay;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for finding and joining workspaces.
 * Asks the {@link Model} which workspaces match the search and shows them in the {@link WorkspaceSearchDisplay}.
 * A joined workspace is added last in the rail and selected in the {@link WorkspaceSelectDisplay}.
 */
public class WorkspaceSearchController {
    private final Model model;
    private final WorkspaceSearchDisplay display;
    private final WorkspaceSelectDisplay rail;
    // The workspaces last shown, by id, so a join from the view can be found again.
    private final Map<String, Workspace> shown = new HashMap<>();

    public WorkspaceSearchController(Model model, WorkspaceSearchDisplay display, WorkspaceSelectDisplay rail) {
        this.model = model;
        this.display = display;
        this.rail = rail;
        display.setOnSearch(this::search);
        display.setOnJoin(this::join);
    }

    // An empty search shows every workspace, so there is something to browse.
    private void search(String query) {
        List<Workspace> found = model.searchWorkspaces(query == null ? "" : query);
        List<Workspace> mine = model.getWorkspaces();
        shown.clear();
        found.forEach(workspace -> shown.put(workspace.getId(), workspace));
        display.showResults(found.stream()
                .map(workspace -> new WorkspaceSearchResult(workspace.getId(), workspace.getName(), mine.contains(workspace)))
                .toList());
    }

    // Members get no join button, but a workspace you are already in is never joined twice.
    private void join(String workspaceId) {
        Workspace workspace = shown.get(workspaceId);
        if (workspace == null) {
            return;
        }
        if (!model.getWorkspaces().contains(workspace)) {
            // Adds it last in the rail, through the model's workspaces listeners.
            model.addWorkspace(workspace);
        }
        model.selectWorkspace(workspace);
        display.close();
        rail.selectWorkspace(workspace);
    }
}
