package cse.chalmers.grou05.studentcommunicationapp.model;

// AI-ÄNDRING (Claude Code) start
import java.util.List;
// AI-ÄNDRING (Claude Code) slut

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
     * @param channelId AI-ÄNDRING (Claude Code): which channel the message is for (Channel.getId()),
     *                  added when main got several workspaces/channels, each with its own ChatLog
     * @param text
     */
    void send(String channelId, String text); // AI-ÄNDRING (Claude Code): was send(String text)

    // AI-ÄNDRING (Claude Code) start
    // Added so that changes in the profile settings (name, titles) reach the others while chatting.
    /**
     * Changes the name and titles that others see. Messages sent after this carry the new name
     * and titles; old messages keep the ones they were sent with.
     * A name change shows up as a new user list through onUsersChanged. If the new name is not
     * allowed (for example taken), onError is called and the old name and titles are kept.
     * Throws IllegalStateException if they are not in the chat
     * @param userName the new name (may be the same as before)
     * @param titles   all titles the user has now
     */
    void updateProfile(String userName, List<String> titles);
    // AI-ÄNDRING (Claude Code) slut

    /**
     * Leaves the chat, updates others with new userList in the chat
     * No more callbacks are received, not even from onDisconnected
     */
    void leave();
}

