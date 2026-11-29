package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.TextWritingWindow;

/**
 * Controller for sending messages from the text input to the chat.
 * Registers a send handler on the {@link TextWritingWindow}.
 * @author Alfred
 */
public class MessageInputController {
    private final ChatLog log;
    private final Profile sender;

    public MessageInputController(ChatLog log, TextWritingWindow writingWindow, Profile sender) {
        this.log = log;
        this.sender = sender;
        writingWindow.setOnSend(this::sendMessage);
    }

    private void sendMessage(String text) {
        log.addMessage(new Message(text, sender.getName(), sender.getTitles()));
    }
}