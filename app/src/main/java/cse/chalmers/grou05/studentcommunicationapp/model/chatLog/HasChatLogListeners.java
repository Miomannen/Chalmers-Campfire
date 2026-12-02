package cse.chalmers.grou05.studentcommunicationapp.model.chatLog;

import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLogListener;

// Only add/remove are part of the interface. Notifying listeners stays private in the
// implementing class, so no other class can fire fake "message added" events.
public interface HasChatLogListeners {
    void addListener(ChatLogListener listener);
    void removeListener(ChatLogListener listener);
}
