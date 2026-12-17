package cse.chalmers.grou05.studentcommunicationapp.model.chatLog;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
/**A channels list of messages they hold in "storage".*/
public class ChatLog implements ObservableConversation {

    private final List<Message> messages;

    /** CopyOnWriteArrayList lets a listener remove itself while being notified without crashing.*/
    private final List<ChatLogListener> listeners = new CopyOnWriteArrayList<>();

    public ChatLog() {
        this.messages = new ArrayList<>();
    }

    @Override
    public List<Message> getMessages() {
        return List.copyOf(this.messages);
    }

    @Override
    public void addMessage(Message message) {
        this.messages.add(Objects.requireNonNull(message));
        notifyMessageAdded(message);
    }

    @Override
    public boolean containsMessage(String messageId) {
        for (Message message : messages) {
            if (message.getId().equals(messageId)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Message getMessage(String messageId) {
        for (Message message : messages) {
            if (message.getId().equals(messageId)) {
                return message;
            }
        }
        throw new NoSuchElementException("No message with id: " + messageId);
    }

    @Override
    public void addListener(ChatLogListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    @Override
    public void removeListener(ChatLogListener listener) {
        listeners.remove(listener);
    }

    private void notifyMessageAdded(Message message) {
        for (ChatLogListener listener : listeners) {
            listener.onMessageAdded(message);
        }
    }
}
