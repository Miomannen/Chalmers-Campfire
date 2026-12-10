// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-12-04. Ändrad: 2026-12-10.
// Syfte: Testar att NetworkMessageInputController skickar via ChatService med aktiv kanals id,
// och att den följer samma regler som main:s MessageInputController (öppen kanal, canPost).
// 2026-12-10: hette MessageInputControllerChatServiceTest och testade en extra konstruktor i
// MessageInputController. Den konstruktorn finns inte på main, så testet flyttades hit.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatObserver;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatService;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetworkMessageInputControllerTest {

    // Records what would have been sent over the network, instead of sending it.
    private final List<String> sent = new ArrayList<>();
    private final ChatService fakeService = new ChatService() {
        @Override
        public void join(String userName, ChatObserver observer) {
        }

        @Override
        public void send(String channelId, Message message) {
            sent.add(channelId + ":" + message.getSender() + message.getSenderTitles() + ":" + message.getText());
        }

        @Override
        public void leave() {
        }
    };

    private Account account;
    private Workspace workspace;
    private Channel channel;
    private Model model;
    // The send handler the controller registers on the input (stands in for the text box).
    private final AtomicReference<Consumer<String>> onSend = new AtomicReference<>();

    @BeforeEach
    void setUp() {
        account = new MainAccount("1", "Account");
        workspace = new Workspace("w", "W");
        channel = new Channel("w0", "Channel", true);
        account.addWorkspace(workspace);
        workspace.addChannel(channel);
        workspace.joinChannel(account.getProfile(workspace), channel);
        model = new Model(account);
        new NetworkMessageInputController(model, onSend::set, fakeService);
    }

    @Test
    void sendsTheActiveProfilesMessageThroughTheServiceWithTheChannelsId() {
        account.getProfile(workspace).setName("Display name");
        account.getProfile(workspace).addTitle("TA");
        model.selectChannel(channel);

        onSend.get().accept("hej");

        assertEquals(List.of("w0:Display name[TA]:hej"), sent);
        // The message is not added directly; it arrives when the service gives it back.
        assertTrue(channel.getChatlog().getMessages().isEmpty());
    }

    // Same as MessageInputController: without an open channel nothing happens.
    @Test
    void sendsNothingWithoutAnOpenChannel() {
        onSend.get().accept("hej");

        assertTrue(sent.isEmpty());
    }

    // Same as MessageInputController: a channel the profile can't post in (here archived) throws,
    // and nothing is sent to the others.
    @Test
    void throwsAndSendsNothingIfTheProfileCantPost() {
        model.selectChannel(channel);
        workspace.archiveChannel(channel);

        assertThrows(IllegalArgumentException.class, () -> onSend.get().accept("hej"));
        assertTrue(sent.isEmpty());
    }
}
