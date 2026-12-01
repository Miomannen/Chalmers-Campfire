package cse.chalmers.grou05.studentcommunicationapp.model.chatLog;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

interface Conversations {
    List<Message> getMessages();
    void addMessage(Message message);
}

public class ChatLog implements Conversations {

    private final List<Message> messages;

    // CopyOnWriteArrayList lets a listener remove itself while being notified without crashing.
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

    public void addListener(ChatLogListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public void removeListener(ChatLogListener listener) {
        listeners.remove(listener);
    }

    private void notifyMessageAdded(Message message) {
        for (ChatLogListener listener : listeners) {
            listener.onMessageAdded(message);
        }
    }
}
