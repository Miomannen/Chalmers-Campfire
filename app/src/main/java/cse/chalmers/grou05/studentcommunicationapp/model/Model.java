package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;

import java.util.*;

public class Model{
    private Account activeAccount;
    private Workspace activeWorkspace;
    private Channel activeChannel;

    public Model(Account account){
        activeAccount = account;

        // getAllWorkspaces() is Map, needs a, probably unknown, existing Workspace
        activeWorkspace = (new ArrayList<Workspace>(activeAccount.getAllWorkspaces().keySet())).getFirst();
        activeChannel = null;
    }

    public List<Workspace> getWorkspaces(){
      return List.copyOf(activeAccount.getAllWorkspaces().keySet());
    }
    public Workspace getActiveWorkspace(){
        return activeWorkspace;
    }

    public void selectWorkspace(Workspace workspace) throws IllegalArgumentException {
        if(Objects.equals(activeWorkspace.getId(), workspace.getId())){
            return;
        } else if (activeAccount.getAllWorkspaces().containsKey(workspace)){  /// note: this will fail if we ever check against a copy of the object
            activeWorkspace = workspace;
            activeChannel = null;
        } else {
            throw new IllegalArgumentException("Account " + activeAccount.getId() + " isn't member of workspace " + workspace.getId());
        }
    }

    public void addWorkspace(Workspace workspace){
        activeAccount.addWorkspace(workspace);
    }

    public Account getActiveAccount(){
        return activeAccount;
    }

    public Channel getActiveChannel(){
        return activeChannel;
    }

    public List<Channel> getChannels(){
        return List.copyOf(activeWorkspace.getAllChannels());
    }

    public void selectChannel(Channel channel) throws IllegalArgumentException {
        if(
                activeWorkspace.hasProfileAccess(activeAccount.getProfile(activeWorkspace), channel)
        ){
            activeChannel = channel;
        } else {
            throw new IllegalArgumentException("Account " + activeAccount.getId() + " doesn't have access to channel " + channel.getId());
        }
    }
}