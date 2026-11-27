package cse.chalmers.grou05.studentcommunicationapp.controller;

// AI-ÄNDRING (Claude Code) start
// Imports of Message, ChatLog and Profile removed: the controller no longer builds the Message itself.
import cse.chalmers.grou05.studentcommunicationapp.model.ChatService;
// AI-ÄNDRING (Claude Code) slut
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.TextWritingWindow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;


public class MessageInputController {
    // AI-ÄNDRING (Claude Code) start
    // Before: the controller wrote straight into ChatLog (log.addMessage(new Message(...))).
    // Now it hands the text to a ChatService instead. Why: then the same controller works both
    // offline (LocalChatService) and over the network (NetworkChatService). The message reaches
    // ChatLog when the service gives it back through ChatObserver.onMessage (see ChatSetup), so
    // everyone, the sender included, sees the messages in the order the server decides.
    // The sender's name and titles are now handled by the service, which is why the Profile
    // parameter is gone.
    private final ChatService chat;
    private final TextWritingWindow writingWindow;

    public MessageInputController(ChatService chat, TextWritingWindow writingWindow) {
        this.chat = chat;
        this.writingWindow = writingWindow;
        // AI-ÄNDRING (Claude Code) slut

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
            // AI-ÄNDRING (Claude Code) start: was log.addMessage(new Message(text, sender.getName(), sender.getTitles()))
            chat.send(text);
            // AI-ÄNDRING (Claude Code) slut
            writingWindow.clearText();
        }
    }

}
