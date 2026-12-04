package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput;
// AI-ÄNDRING (Claude Code) start
import cse.chalmers.grou05.studentcommunicationapp.model.ChatService;
// AI-ÄNDRING (Claude Code) slut

/**
 * Controller for sending messages from the text input to the chat.
 * Registers a send handler on the {@link MessageInput}. The channel and the sender are read from
 * the {@link Model} on each send, so they always belong to the active workspace.
 * @author Alfred
 */
public class MessageInputController {
    private final Model model;
    // AI-ÄNDRING (Claude Code) start
    // When set, messages are sent through the ChatService (offline, or over the network) instead of
    // being added to the channel directly. The message then reaches the channel's ChatLog when the
    // service gives it back (see ChatSetup), so everyone, the sender included, sees the messages in
    // the order the server decides. null = the original behaviour (used by the group's tests).
    private final ChatService chat;
    // AI-ÄNDRING (Claude Code) slut

    public MessageInputController(Model model, MessageInput input) {
        // AI-ÄNDRING (Claude Code) start: was the constructor body, moved to the one below
        this(model, input, null);
    }

    public MessageInputController(Model model, MessageInput input, ChatService chat) {
        this.chat = chat;
        // AI-ÄNDRING (Claude Code) slut
        this.model = model;
        input.setOnSend(this::sendMessage);
    }

    private void sendMessage(String text) {
        // The input is disabled when no channel is open, so there is normally always one.
        if (model.getActiveChannel() == null) {
            return;
        }
        Profile sender = model.getActiveProfile();
        // AI-ÄNDRING (Claude Code) start: the same message (the active profile's name and titles)
        // is sent through the service instead, together with the channel's id
        if (chat != null) {
            chat.send(model.getActiveChannel().getId(), new Message(text, sender.getName(), sender.getTitles()));
            return;
        }
        // AI-ÄNDRING (Claude Code) slut
        model.getActiveChannel().getChatlog().addMessage(new Message(text, sender.getName(), sender.getTitles()));
    }
}
