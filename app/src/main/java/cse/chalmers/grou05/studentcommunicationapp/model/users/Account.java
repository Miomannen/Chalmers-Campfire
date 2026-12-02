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
    // Moves the workspace so that it ends up at newIndex in the order of getAllWorkspaces().
    void moveWorkspace(Workspace workspace, int newIndex);
    void removeWorkspace(Workspace workspace);
}
