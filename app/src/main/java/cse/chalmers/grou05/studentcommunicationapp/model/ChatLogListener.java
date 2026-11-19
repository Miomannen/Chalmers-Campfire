package cse.chalmers.grou05.studentcommunicationapp.model;

@FunctionalInterface
public interface ChatLogListener {
    void onMessageAdded(Message message);
}
