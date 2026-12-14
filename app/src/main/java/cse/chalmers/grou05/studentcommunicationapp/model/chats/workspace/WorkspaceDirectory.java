package cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

import java.util.*;

public class WorkspaceDirectory implements HandlesWorkspaces{
    Map<String, Workspace> idToWorkspace = new LinkedHashMap<>();

    private static void createPlaceHolderWorkspaces(){

    }

    @Override
    public void addWorkspace(Workspace workspace) {
        Objects.requireNonNull(workspace, "workspace");
        String id = Objects.requireNonNull(workspace.getId(), "workspace id");
        if (containsWorkspace(id)) {
            throw new IllegalArgumentException("Channel id is already registered: " + id);
        }
        idToWorkspace.put(id, workspace);
    }

    @Override
    public void removeWorkspace(String workspaceId) {
        if(idToWorkspace.get(workspaceId) == null){
            throw new IllegalArgumentException("No workspace with id: " + workspaceId);
        }
        idToWorkspace.remove(workspaceId);
    }

    @Override
    public boolean containsWorkspace(String workspaceId) {
        return idToWorkspace.containsKey(workspaceId);
    }

    @Override
    public Workspace getWorkspace(String workspaceId) {
        return idToWorkspace.get(workspaceId);
    }

    @Override
    public List<Workspace> getWorkspaces() {
        return new ArrayList<>(idToWorkspace.values());
    }
}
