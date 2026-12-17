package cse.chalmers.grou05.studentcommunicationapp.model;

import java.util.List;

/** The part of a conversation you can read and write to, without listening for changes.
 * Classes that only need to send messages (like
 * {@link cse.chalmers.grou05.studentcommunicationapp.controller.MessageInputController}) depend on this.*/
public interface Conversations {
    List<Message> getMessages();
    void addMessage(Message message);
    boolean containsMessage(String messageId);
    // Throws NoSuchElementException if no message has the given id.
    Message getMessage(String messageId);
}
