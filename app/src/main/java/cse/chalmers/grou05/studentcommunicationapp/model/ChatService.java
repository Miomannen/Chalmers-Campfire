package cse.chalmers.grou05.studentcommunicationapp.model;

/**
 * This is the ChatService commands
 * All callbacks to the ChatObserver are on the 
 * JavaFX-application thread
 * ChatService
 */

public interface ChatService {

    /**
     * Joins the chat with a userName
     * From now on, the attached Observer gets all events from the chat
     * Returns void, answers are coming through the Observer
     * If name is occupied, onDisconnect is called with a reason
     * @param userName Users name
     * @param observer
     */
    void join(String userName, ChatObserver observer);

    /**
     * Sends the message to the other in the chat
     * The message is not "sent" to the sender, but echoes back
     * through onMessage in the ChatObserver so they still receive it
     * Throws IllegalStateException if they have are not in the chat
     * @param text
     */
    void send(String text);

    /**
     * Leaves the chat, updates others with new userList in the chat
     * No more callbacks are received, not even from onDisconnected
     */
    void leave();
}

