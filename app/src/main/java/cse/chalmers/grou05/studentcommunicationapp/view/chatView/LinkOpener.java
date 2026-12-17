package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

/**
 * Opens a link from a message, e.g. in the computer's web browser.
 * An interface so the chat doesn't depend on JavaFX's HostServices, and can be tested without a browser.
 */
@FunctionalInterface
public interface LinkOpener {
    /** Only gets http and https addresses, see Links.*/
    void open(String address);
}
