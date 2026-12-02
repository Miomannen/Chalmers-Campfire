package cse.chalmers.grou05.studentcommunicationapp.controller;

// AI-ÄNDRING (Claude Code) start
// Imports of Conversations, Message and Profile removed: the controller no longer builds the Message itself.
import cse.chalmers.grou05.studentcommunicationapp.model.ChatService;
// AI-ÄNDRING (Claude Code) slut
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelViewListener;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.TextWritingWindow;

/**
        * Controller for sending messages from the text input to the chat.
 * Registers a send handler on the {@link TextWritingWindow}.
        * @author Alfred
 */

public class MessageInputController implements ChannelViewListener {
    // AI-ÄNDRING (Claude Code) start
    // Before: the controller wrote straight into the channel's conversation
    // (conversation.addMessage(new Message(text, sender.getName(), sender.getTitles()))).
    // Now it hands the text and the channel's id to a ChatService instead. Why: then the same
    // controller works both offline (LocalChatService) and over the network (NetworkChatService).
    // The message reaches the channel's ChatLog when the service gives it back through
    // ChatObserver.onMessage (see ChatSetup), so everyone, the sender included, sees the messages
    // in the order the server decides. The sender's name and titles are handled by the service,
    // which is why the Profile parameter is gone.
    private final ChatService chat;
    private Channel channel;

    public MessageInputController(TextWritingWindow writingWindow, ChatService chat) {
        this.chat = chat;
        writingWindow.setOnSend(this::sendMessage);
    }

    private void sendMessage(String text) {
        // The input is disabled when no channel is open, but check anyway.
        if (channel == null) {
            return;
        }
        chat.send(channel.getId(), text);
    }
    // AI-ÄNDRING (Claude Code) slut

    @Override
    public void updateChannelChoice(Channel channel) {
        // The channel list is briefly empty (null) when switching workspace.
        this.channel = channel; // AI-ÄNDRING (Claude Code): keeps the Channel (for its id) instead of its chat log
    }
}
