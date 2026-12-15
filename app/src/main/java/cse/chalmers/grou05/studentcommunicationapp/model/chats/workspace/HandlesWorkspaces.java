package cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;

import java.util.List;

public interface HandlesWorkspaces {
    public void addWorkspace(Workspace workspace);
    public void removeWorkspace(String workspaceId);
    public boolean containsWorkspace(String workspaceId);
    public Workspace getWorkspace(String workspaceId);
    public List<Workspace> getWorkspaces();
    public List<Workspace> searchActiveChannels(String query);
}
