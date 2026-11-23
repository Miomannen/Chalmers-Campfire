package cse.chalmers.grou05.studentcommunicationapp.model.users;

public interface Account {
    void setId(String newId);
    void setName(String newName);

    String getId();
    String getName();
    boolean hasWorkspace(String workspaceId);
    String getWorkspace(Workspace workspace);
    Map<Workspace, Profile> getAllWorkspaces();
    void addWorkspace(Workspace workspace);
    void removeWorkspace(Workspace workspace);
}
