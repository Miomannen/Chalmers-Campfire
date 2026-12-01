package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Conversations;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelView;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelViewListener;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.TextWritingWindow;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
        * Controller for sending messages from the text input to the chat.
 * Registers a send handler on the {@link TextWritingWindow}.
        * @author Alfred
 */

public class MessageInputController implements ChannelViewListener {
    // Only needs to add messages, so it depends on the smallest interface that allows that.
    private Conversations conversation;
    private final TextWritingWindow writingWindow;
    private Profile sender;
    private ChannelView channelView;

    public MessageInputController(TextWritingWindow writingWindow, Profile sender) {
        this.writingWindow = writingWindow;
        this.sender = sender;
        writingWindow.setOnSend(this::sendMessage);
    }

    private void sendMessage(String text) {
        conversation.addMessage(new Message(text, sender.getName(), sender.getTitles()));
    }

    @Override
    public void updateChannelChoice(Channel channel) {
        // The channel list is briefly empty (null) when switching workspace.
        this.conversation = (channel == null) ? null : channel.getChatlog();
    }
}