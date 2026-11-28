package cse.chalmers.grou05.studentcommunicationapp.model.users;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;

import java.util.Map;

public interface Account {
    String getId();
    String getName();
    String getEmail();
    void setEmail(String newEmail);
    boolean hasWorkspace(String workspaceId);
    Profile getProfile(Workspace workspace);
    Map<Workspace, Profile> getAllWorkspaces();
    void addWorkspace(Workspace workspace);
    void removeWorkspace(Workspace workspace);
}
