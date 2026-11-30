package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;

import java.util.ArrayList;
import java.util.List;

public class Model{
    List<Workspace> workspaces = new ArrayList<>();
    List<Account> accounts = new ArrayList<>();
    Account activeAccount;
    Workspace activeWorkspace;
    Channel activeChannel;


    public Model(){
        createPlaceHolderModel();
    }

    public List<Workspace> getWorkspaces(){
      return List.copyOf(workspaces);
    }

    public List<Account> getAccounts(){
        return List.copyOf(accounts);
    }

    public Account getActiveAccount(){
        return activeAccount;
    }

    public Workspace getActiveWorkspace(){
        return activeWorkspace;
    }

    public Channel getActiveChannel(){
        return activeChannel;
    }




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
        workspace.addChannel( new Channel("" + i, workspace.getId() + ": Channel " + i, true));
      }
      return workspace;
    }
}