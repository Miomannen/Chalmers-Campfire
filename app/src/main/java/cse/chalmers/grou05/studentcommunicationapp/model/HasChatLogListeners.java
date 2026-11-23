package cse.chalmers.grou05.studentcommunicationapp.model;


public interface HasChatLogListeners {
    public void addListener(ChatLogListener listener);
    public void removeListener(ChatLogListener listener);
    public void notifyMessageAdded(Message message);
}
