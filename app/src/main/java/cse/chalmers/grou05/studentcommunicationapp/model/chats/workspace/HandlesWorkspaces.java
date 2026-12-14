package cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

import java.util.List;

public interface HandlesWorkspaces {
    public void addWorkspace(Workspace workspace);
    public void removeWorkspace(Workspace workspace);
    public boolean containsWorkspace(String workspaceId);
    public Workspace getWorkspace(String workspaceId);
    public List<Workspace> getWorkspaces();

}
