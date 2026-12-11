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

    // AI-ÄNDRING (Claude Code) start
    // Was send(String text). Changed when main got several workspaces/channels (each with its own
    // ChatLog) and one profile per workspace: the channel says where the message belongs, and the
    // Message carries the sender's display name and titles from the active workspace's profile.
    // The userName from join stays the user's identity in the user list; it doesn't change when
    // switching workspace.
    /**
     * Sends the message to the other in the chat
     * The message is not "sent" to the sender, but echoes back
     * through onMessage in the ChatObserver so they still receive it
     * Throws IllegalStateException if they have are not in the chat
     * @param channelId which channel the message is for (Channel.getId())
     * @param message   the text, the sender's display name and titles; id and time are set
     *                  again by each receiver
     */
    void send(String channelId, Message message);
    // AI-ÄNDRING (Claude Code) slut

    /**
     * Leaves the chat, updates others with new userList in the chat
     * No more callbacks are received, not even from onDisconnected
     */
    void leave();
}
