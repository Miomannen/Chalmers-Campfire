// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-12-10.
// Syfte: Skickar meddelanden från textrutan via en ChatService (Offline/Join/Host) i stället för
// direkt in i kanalens ChatLog. Ersätter nätverksgrenens tidigare ändring i MessageInputController,
// så att main:s MessageInputController kan lämnas helt orörd.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatService;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput;

import java.util.Objects;

/**
 * The network version of {@link MessageInputController}: the checks are the same, but the message
 * is sent through a {@link ChatService} instead of being added to the channel directly.
 *
 * <p>The message reaches the channel's ChatLog when the service gives it back (see ChatSetup),
 * so everyone, the sender included, sees the messages in the order the server decides. Offline,
 * the LocalChatService gives it back at once, so the result is the same as with
 * MessageInputController.
 *
 * <p>Why a separate class: MessageInputController comes from main and must not be changed, and its
 * send method is private, so it can't be extended. Main uses this class instead of it.
 */
public class NetworkMessageInputController {
    private final Model model;
    private final ChatService chat;

    public NetworkMessageInputController(Model model, MessageInput input, ChatService chat) {
        this.model = Objects.requireNonNull(model, "model");
        this.chat = Objects.requireNonNull(chat, "chat");
        input.setOnSend(this::sendMessage);
    }

    // Same rules as MessageInputController.sendMessage on main, so the app behaves the same:
    // nothing happens without an open channel, and a channel the profile can't post in
    // (for example an archived one, see Workspace.canPost) throws instead of sending.
    private void sendMessage(String text) throws IllegalArgumentException {
        // The input is disabled when no channel is open, so there is normally always one.
        if (model.getActiveChannel() == null) {
            return;
        }
        Profile sender = model.getActiveProfile();
        if (!model.getActiveWorkspace().canPost(sender, model.getActiveChannel())) {
            throw new IllegalArgumentException("Can't post to channel");
        }
        // The only difference from MessageInputController: the same message (the active profile's
        // name and titles) goes through the service, together with the channel's id, so the
        // receivers know which channel it belongs to.
        chat.send(model.getActiveChannel().getId(), new Message(text, sender.getName(), sender.getTitles()));
    }
}
