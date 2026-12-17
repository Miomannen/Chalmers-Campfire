package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLog;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.AbstractHasIdName;

public class Channel extends AbstractHasIdName {
    private final boolean isPublic;
    // Stored as the interface so the rest of the app never sees the concrete ChatLog (DIP).
    private final ObservableConversation chatlog;

    /** The channel creates its own ChatLog, to make sure two channels never share the same log.*/
    public Channel(String name, boolean isPublic) {
        super(name);
        this.isPublic = isPublic;
        this.chatlog = new ChatLog();
    }

    /** For creating object from database*/
    public Channel(String id, String name, boolean isPublic) {
        super(id, name);
        this.isPublic = isPublic;
        chatlog= new ChatLog();
    }

    public boolean isPublic() {
        return this.isPublic;
    }

    public ObservableConversation getChatlog() {
        return this.chatlog;
    }

    /** The ChatLog owns the messages, so it does the lookup for that message*/
    public boolean containsMessage(String messageId) {
        return chatlog.containsMessage(messageId);
    }

    public Message getMessage(String messageId) {
        return chatlog.getMessage(messageId);
    }

    @Override
    public String toString() {
        return getName();
    }
}
