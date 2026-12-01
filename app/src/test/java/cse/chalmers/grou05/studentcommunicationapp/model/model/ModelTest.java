package cse.chalmers.grou05.studentcommunicationapp.model.model;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ModelTest {
    Model model;
    Account account;
    List<Workspace> workspaces = new ArrayList<>();

    public ModelTest(){
        generateTestWorkspaces(3);
        createAccount();
        model = new Model(account);
    }

    @Test
    public void getActiveAccountReturnsAccount(){
        Account activeAccount = model.getActiveAccount();

        assertEquals(activeAccount.getId(), account.getId());
    }

    @Test
    public void selectingUnauthorizedWorkspaceThrowsError (){
        Workspace unauthorized = new Workspace("u", "Un Authorized");
        model.addWorkspace(unauthorized);

        assertThrows(IllegalAccessException.class, () -> {
            model.selectWorkspace(unauthorized);
        });
    }

    @Test
    public void selectingUnauthorizedChannelThrowsError (){
        Channel unauthorized = new Channel("u", "Un Authorized", false);
        model.getActiveWorkspace().addChannel(unauthorized);

        assertThrows(IllegalAccessException.class, () -> {
            model.selectChannel(unauthorized);
        });
    }

    @Test
    public void selectingNewWorkspaceChangesActiveChannel() throws IllegalAccessException {
        try {
            model.selectWorkspace((new ArrayList<Workspace>(account.getAllWorkspaces().keySet())).get(0));
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        model.selectChannel(model.getChannels().getFirst());
        Channel oldChannel = model.getActiveChannel();
        try {
            model.selectWorkspace((new ArrayList<Workspace>(account.getAllWorkspaces().keySet())).get(1));
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        model.selectChannel(model.getChannels().getFirst());
        Channel newChannel = model.getActiveChannel();

        assertNotEquals(oldChannel.getId(), newChannel.getId());
    }

    private void createAccount(){
        account = new MainAccount("1", "Account 1");
        for(Workspace w : workspaces){
            account.addWorkspace(w);
        }
    }

    public void generateTestWorkspaces(int amount){
        for (int i = 0; i < amount; i++) {
            workspaces.add(generateTestWorkspace("" + i, "workspace " + i, 5- i));
        }
    }

    public Workspace generateTestWorkspace(String id, String name, int channelAmount){
        Workspace workspace = new Workspace(id, name);
        for (int i = 0; i < channelAmount; i++) {
            Channel channel = new Channel(id + i, workspace.getId() + ": Channel " + i, true);
            workspace.addChannel(channel);
        }
        return workspace;
    }
}
