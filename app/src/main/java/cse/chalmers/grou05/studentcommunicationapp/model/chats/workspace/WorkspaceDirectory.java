package cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace;

import cse.chalmers.grou05.studentcommunicationapp.model.SearchText;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;

import java.util.*;

public class WorkspaceDirectory implements HandlesWorkspaces{
    Map<String, Workspace> idToWorkspace = new LinkedHashMap<>();


    /**
     * Stores all workspaces of the application, and allows the user to search for specific workspaces
     * Placeholder constructor that takes the placeholder Workspaces from Main
     * */
    public WorkspaceDirectory(List<Workspace> workspaces){
        for(Workspace w: workspaces){
            addWorkspace(w);
        }
    }

    /**
     * Stores all workspaces of the application, and allows the user to search for specific workspaces
     * */
    public WorkspaceDirectory(){
    }

    /**
     * Adds new Workspace to WorkspaceDirectory. Has to be NonNull and not already in WorkspaceDirectory
     * (Two Workspaces are considered the same if they have the same id)
     * */
    @Override
    public void addWorkspace(Workspace workspace) {
        //Implemented as such to mimic ChannelRegistry
        Objects.requireNonNull(workspace, "workspace");
        String id = Objects.requireNonNull(workspace.getId(), "workspace id");
        if (containsWorkspace(id)) {
            throw new IllegalArgumentException("Workspace id is already registered: " + id);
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
    public Workspace createWorkspace(Account creator, String workspaceName) {
        if(creator == null){
            throw new IllegalArgumentException("creator is null");
        }
        if(workspaceName == null || usedName(workspaceName)){
            throw new IllegalArgumentException("workspaceName is null or already exists");
        }
        Workspace workspace = new Workspace(workspaceName);
        addWorkspace(workspace);
        joinWorkspace(creator, workspace);
        return workspace;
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

    @Override
    public List<Workspace> searchWorkspaces(String query) {
        String wanted = SearchText.normalize(Objects.requireNonNull(query, "query"));
        return idToWorkspace.values().stream()
                .filter(workspace -> SearchText.normalize(workspace.getName()).contains(wanted))
                .toList();
    }

    @Override
    public void joinWorkspace(Account user, Workspace workspace) {
        if(user == null){
            throw new IllegalArgumentException("user is null");
        }
        if(workspace == null || !containsWorkspace(workspace.getId())){
            throw new IllegalArgumentException("workspace not in directory or null");
        }
        user.addWorkspace(workspace);
    }

    private boolean usedName(String name){
        String lower = name.toLowerCase();
        for(Workspace w : idToWorkspace.values()){
            if (w.getName().toLowerCase().equals(lower)){
                return true;
            }
        }
        return false;
    }
}
