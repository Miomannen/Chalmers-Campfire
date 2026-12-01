package cse.chalmers.grou05.studentcommunicationapp.model.chatLog;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;

@FunctionalInterface
public interface ChatLogListener {
    void onMessageAdded(Message message);
}
