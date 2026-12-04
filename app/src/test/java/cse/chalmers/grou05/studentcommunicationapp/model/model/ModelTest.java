package cse.chalmers.grou05.studentcommunicationapp.model.model;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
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

        assertThrows(IllegalArgumentException.class, () -> {
            model.selectWorkspace(unauthorized);
        });
    }

    @Test
    public void selectingUnauthorizedChannelThrowsError (){
        Channel unauthorized = new Channel("u", "Un Authorized", false);
        model.getActiveWorkspace().addChannel(unauthorized);

        assertThrows(IllegalArgumentException.class, () -> {
            model.selectChannel(unauthorized);
        });
    }

    @Test
    public void selectingNewWorkspaceChangesActiveChannelToNull() throws IllegalArgumentException {
        try {
            model.selectWorkspace((new ArrayList<Workspace>(account.getAllWorkspaces().keySet())).get(0));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(e);
        }
        model.getActiveWorkspace().joinChannel(account.getProfile(model.getActiveWorkspace()),model.getChannels().getFirst());
        model.selectChannel(model.getChannels().getFirst());
        try {
            model.selectWorkspace((new ArrayList<Workspace>(account.getAllWorkspaces().keySet())).get(1));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(e);
        }

        assertNull(model.getActiveChannel());
    }

    @Test
    public void canSelectJoinedChannel(){
        Channel c = new Channel("t", "test", true);
        model.getActiveWorkspace().addChannel(c);

        model.getActiveWorkspace().joinChannel(account.getProfile(model.getActiveWorkspace()), c);
        model.selectChannel(c);

        assertNotNull(model.getActiveChannel());
    }

    @Test
    public void canSelectPrivateChannelIfHasAccess(){
        Channel c = new Channel("t", "test", false);
        Account inviter = new MainAccount("i", "Inviter");
        inviter.addWorkspace(model.getActiveWorkspace());

        model.getActiveWorkspace().addChannel(c);

        model.getActiveWorkspace().addProfileAccess(inviter.getProfile(model.getActiveWorkspace()), c);

        model.getActiveWorkspace().inviteToChannel(inviter.getProfile(
                model.getActiveWorkspace()),
                account.getProfile(model.getActiveWorkspace()),
                c
        );
        model.selectChannel(c);

        assertNotNull(model.getActiveChannel());
    }

    @Test
    public void canNotSelectPublicChannelNotJoined(){
        Channel c = new Channel("t", "test", true);
        model.getActiveWorkspace().addChannel(c);

        assertThrows(IllegalArgumentException.class, () -> {
            model.selectChannel(c);;
        });



    }



    @Test
    public void accessibleChannelsAreOnlyTheJoinedOnes(){
        Workspace workspace = model.getActiveWorkspace();
        Channel joined = new Channel("j", "joined", true);
        Channel notJoined = new Channel("n", "not joined", true);
        Channel privateChannel = new Channel("p", "private", false);
        workspace.addChannel(joined);
        workspace.addChannel(notJoined);
        workspace.addChannel(privateChannel);

        workspace.joinChannel(account.getProfile(workspace), joined);

        assertEquals(List.of(joined), model.getAccessibleChannels());
    }

    @Test
    public void accessibleChannelsFollowTheActiveWorkspace(){
        Workspace first = model.getActiveWorkspace();
        first.joinChannel(account.getProfile(first), first.getAllChannels().getFirst());
        Workspace other = model.getWorkspaces().get(1);
        Channel otherChannel = other.getAllChannels().getFirst();
        other.joinChannel(account.getProfile(other), otherChannel);

        model.selectWorkspace(other);

        assertEquals(List.of(otherChannel), model.getAccessibleChannels());
    }

    ////////////////////////////////////////////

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
