package cse.chalmers.grou05.studentcommunicationapp.model;

import java.util.List;

/**
 * All callbacks to the ChatObserver are on the 
 * JavaFX-application thread
 * ChatObserver
 */

public interface ChatObserver {

    /**
     *
     * @param channelId AI-ÄNDRING (Claude Code): which channel the message belongs to (Channel.getId()),
     *                  added when main got several workspaces/channels, each with its own ChatLog
     * @param message
     */
    void onMessage(String channelId, Message message); // AI-ÄNDRING (Claude Code): was onMessage(Message message)

    /**
     *
     * @param allUsers
     */
    void onUsersChanged(List<String> allUsers); //Tar just nu namn, borde vara ett typ av ID

    /**
     * 
     * @param reasonForDisconnect
     */
    void onDisconnected(String reasonForDisconnect);

    // AI-ÄNDRING (Claude Code) start
    // Added so a refused request (for example changing to a name that is taken) can be reported
    // without disconnecting. A default method, so existing observers don't have to implement it.
    /**
     * Something the user asked for was refused, but the connection is still open.
     * @param message what went wrong, readable for the user
     */
    default void onError(String message) {
    }
    // AI-ÄNDRING (Claude Code) slut
}

