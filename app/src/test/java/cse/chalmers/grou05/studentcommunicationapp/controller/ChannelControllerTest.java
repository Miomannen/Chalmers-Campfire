package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ConversationDisplay;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ChannelControllerTest {
    private final Account account = new MainAccount("Account");
    private final Workspace workspace = new Workspace("Workspace");
    private final Channel channel = new Channel("Channel", true);
    private final Profile profile = new Profile("Profile");
    private final FakeDisplay display = new FakeDisplay();
    private final Model model;
    private final ChannelController controller;

    public ChannelControllerTest() {
        workspace.createChannel(profile, "new channel", true, List.of());
        account.addWorkspace(workspace);
        model = new Model(account);
        controller = new ChannelController(model, display);
    }

    @Test
    public void choosingChannelSelectsAndShowsIt() {
        workspace.joinChannel(account.getProfile(workspace), channel);

        controller.updateChannelChoice(channel);

        assertSame(channel, model.getActiveChannel());
        assertSame(channel.getChatlog(), display.conversation);
        assertEquals("Workspace / Channel", display.title);
    }

    @Test
    public void noChoiceShowsNoConversation() {
        workspace.joinChannel(account.getProfile(workspace), channel);
        controller.updateChannelChoice(channel);

        controller.updateChannelChoice(null);

        assertNull(display.conversation);
    }

    @Test
    public void channelWithoutAccessIsNotShown() {
        assertThrows(IllegalArgumentException.class, () -> controller.updateChannelChoice(channel));

        assertNull(display.conversation);
        assertNull(model.getActiveChannel());
    }

    private static class FakeDisplay implements ConversationDisplay {
        String title;
        ObservableConversation conversation;

        @Override
        public void showConversation(String title, ObservableConversation conversation) {
            this.title = title;
            this.conversation = conversation;
        }

        @Override
        public void showNoConversation() {
            title = null;
            conversation = null;
        }
    }
}
