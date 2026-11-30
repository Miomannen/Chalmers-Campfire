package cse.chalmers.grou05.studentcommunicationapp.controller;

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
    private Channel channel;
    private final TextWritingWindow writingWindow;
    private Profile sender;
    private ChannelView channelView;

    public MessageInputController(TextWritingWindow writingWindow, Profile sender) {
        this.writingWindow = writingWindow;
        this.sender = sender;
        writingWindow.setOnSend(this::sendMessage);
    }

    private void sendMessage(String text) {
        channel.getChatlog().addMessage(new Message(text, sender.getName(), sender.getTitles()));
    }

    @Override
    public void updateChannelChoice(Channel channel) {
        this.channel = channel;
    }
}