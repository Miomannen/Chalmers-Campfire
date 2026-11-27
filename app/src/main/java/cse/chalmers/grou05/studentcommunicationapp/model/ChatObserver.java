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
     * @param message
     */
    void onMessage(Message message);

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
}

