package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;

import java.util.*;

import static java.util.Collections.list;

public class Model{
    private List<Workspace> workspaces = new ArrayList<>();
    private List<Account> accounts = new ArrayList<>();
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
    public void selectWorkspace(Workspace workspace) throws IllegalAccessException {
        if(Objects.equals(activeWorkspace.getId(), workspace.getId())){
            return;
        } else if (activeAccount.hasWorkspace(workspace.getId())){
            activeWorkspace = workspace;
            activeChannel = null;
        } else {
            throw new IllegalAccessException("Account " + activeAccount.getId() + " isn't member of workspace " + workspace.getId());
        }
    }
    public void addWorkspace(Workspace workspace){
        workspaces.add(workspace);
    }

    public List<Account> getAccounts(){
        return List.copyOf(accounts);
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

    public void selectChannel(Channel channel) throws IllegalAccessException {
        if(
                channel.isPublic() || activeWorkspace.hasProfileAccess(activeAccount.getProfile(activeWorkspace), channel)
        ){
            activeChannel = channel;
        } else {
            throw new IllegalAccessException("Account " + activeAccount.getId() + " doesn't have access to channel " + channel.getId());
        }
    }

    public void addAccount(Account account){
        accounts.add(account);
    }
}