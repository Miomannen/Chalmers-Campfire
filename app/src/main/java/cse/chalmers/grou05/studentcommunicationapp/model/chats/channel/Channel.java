package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;

import java.util.NoSuchElementException;

public class Channel {
    private final String id;
    private String name;
    private final boolean isPublic;
    // Stored as the interface so the rest of the app never sees the concrete ChatLog (DIP).
    private final ObservableConversation chatlog;

    // The channel creates its own ChatLog, to make sure two channels never share the same log.
    public Channel(String id, String name, boolean isPublic) {
        this.id = id;
        this.name = name;
        this.isPublic = isPublic;
        this.chatlog = new ChatLog();
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public boolean isPublic() {
        return this.isPublic;
    }

    public ObservableConversation getChatlog() {
        return this.chatlog;
    }

    public boolean containsMessage(String messageId) {
        for (Message message : chatlog.getMessages()) {
            if (message.getId().equals(messageId)) {
                return true;
            }
        }
        return false;
    }

    public Message getMessage(String messageId) {
        for (Message message : chatlog.getMessages()) {
            if (message.getId().equals(messageId)) {
                return message;
            }
        }
        throw new NoSuchElementException("No message with id: " + messageId);
    }

    @Override
    public String toString() {
        return name;
    }
}
