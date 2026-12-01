package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;

import java.util.*;

import static java.util.Collections.list;

public class Model{
    Set<Workspace> workspaces = new HashSet<>();
    Set<Account> accounts = new HashSet<>();
    Account activeAccount;
    Workspace activeWorkspace;
    Channel activeChannel;

    // Placeholder
    public Model(){
        createPlaceHolderModel();
    }

    public Model(Account account){
        activeAccount = account;

        // getAllWorkspaces() is Map, needs a, probably unknown, existing Workspace
        activeWorkspace = (new ArrayList<Workspace>(activeAccount.getAllWorkspaces().keySet())).getFirst();
        activeChannel = activeWorkspace.getAllChannels().getFirst();
    }

    public List<Workspace> getWorkspaces(){
      return List.copyOf(workspaces);
    }
    public Workspace getActiveWorkspace(){
        return activeWorkspace;
    }
    public void selectWorkspace(Workspace workspace){
        if(Objects.equals(activeWorkspace.getId(), workspace.getId())){
            return;
        } else if (activeAccount.hasWorkspace(workspace.getId())){
            activeWorkspace = workspace;
            activeChannel = workspace.getAllChannels().getFirst(); // maybe should be tracked
        } else {
            throw new IllegalAccessError("Account " + activeAccount.getId() + " isn't member of workspace " + workspace.getId());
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

    //There is no way to be invited to a nonPublic Channel.
    //We could make a check for if Channel is in activeWorkspace,
    // but I've decided not to for now, in case we want a person
    // to be able to access a channel from outside the workspace
    public void selectChannel(Channel channel){
        if(
                channel.isPublic() || activeWorkspace.hasProfileAccess(activeAccount.getProfile(activeWorkspace), channel)
        ){
            activeChannel = channel;
        } else {
            throw new IllegalAccessError("Account " + activeAccount.getId() + " doesn't have access to channel " + channel.getId());
        }
    }

    public void addAccount(Account account){
        accounts.add(account);
    }




    /**
     * Placeholders to simulate the model
     * */
    public void createPlaceHolderModel(){
        createPlaceHolderWorkspaces(5);
    }

    public void createPlaceHolderWorkspaces(int amount){
      for (int i = 0; i < amount; i++) {
          workspaces.add(getPlaceHolderWorkspace("" + i, "workspace " + i, 5- i));
      }
    }

    public Workspace getPlaceHolderWorkspace(String id, String name, int channelAmount){
      Workspace workspace = new Workspace(id, name);
      for (int i = 0; i < channelAmount; i++) {
        workspace.addChannel( new Channel(id + i, workspace.getId() + ": Channel " + i, true));
      }
      return workspace;
    }
}