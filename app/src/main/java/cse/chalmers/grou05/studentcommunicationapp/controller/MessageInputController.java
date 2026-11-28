package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.TextWritingWindow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;


public class MessageInputController {
    private final Channel channel;
    private final TextWritingWindow writingWindow;
    private final Profile sender;

    public MessageInputController(Channel channel, TextWritingWindow writingWindow, Profile sender) {
        this.channel = channel;
        this.sender = sender;
        this.writingWindow = writingWindow;

        writingWindow.getSendButton().setOnAction(e -> sendMessage());
        writingWindow.getTextArea().addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
    }

    public void onKeyPressed(KeyEvent event) {
        if (event.getCode() != KeyCode.ENTER) return;
        if (event.isShiftDown()) writingWindow.insertLineBreak();
        else sendMessage();

        event.consume();
    }

    private void sendMessage() {
        String text = writingWindow.getText();
        if (!text.isEmpty()) {
            channel.getChatlog().addMessage(new Message(text, sender.getName(), sender.getTitles()));
            writingWindow.clearText();
        }
    }

}