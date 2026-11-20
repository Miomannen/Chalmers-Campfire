package cse.chalmers.grou05.studentcommunicationapp.model;

/**
 * further implementation of the observer-pattern for ChatLog.
 * ChatLog inherits from this interface and adds a List<ChatLogListener>
 * change addMessage() -> ChatLog.addMessage(){ [...]  this.updateListeners()}
 * updateListeners(){
 *      for(listener : listeners){
 *          listener.onMessageAdded()
 *          }
 *     }
 * Right now only ChatLogWindow is a ChatLogListener, but with this
 * implementation we can also add, for instance, User as listener.
**/
public interface HasChatLogListeners {
    public void addListener(ChatLogListener listener);
    public void removeListener(ChatLogListener listener);
    public void updateListeners();
}
