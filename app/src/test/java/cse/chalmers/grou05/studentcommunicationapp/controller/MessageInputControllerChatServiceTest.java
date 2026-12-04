// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-12-04.
// Syfte: Testar att MessageInputController med en ChatService skickar via tjänsten med aktiv kanals id.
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
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageInputControllerChatServiceTest {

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

    @Test
    void sendsTheActiveProfilesMessageThroughTheServiceWithTheChannelsId() {
        Account account = new MainAccount("1", "Account");
        Workspace workspace = new Workspace("w", "W");
        Channel channel = new Channel("w0", "Channel", true);
        account.addWorkspace(workspace);
        workspace.addChannel(channel);
        workspace.joinChannel(account.getProfile(workspace), channel);
        account.getProfile(workspace).setName("Display name");
        account.getProfile(workspace).addTitle("TA");
        Model model = new Model(account);
        model.selectChannel(channel);

        AtomicReference<Consumer<String>> onSend = new AtomicReference<>();
        new MessageInputController(model, onSend::set, fakeService);
        onSend.get().accept("hej");

        assertEquals(List.of("w0:Display name[TA]:hej"), sent);
        // The message is not added directly; it arrives when the service gives it back.
        assertTrue(channel.getChatlog().getMessages().isEmpty());
    }
}
