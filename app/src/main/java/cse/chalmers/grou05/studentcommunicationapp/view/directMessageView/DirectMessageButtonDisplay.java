package cse.chalmers.grou05.studentcommunicationapp.view.directMessageView;

/** The only things DirectMessageController needs from the direct messages button at the top of the workspace rail. */
public interface DirectMessageButtonDisplay {
    /** Called when the direct messages button is clicked. */
    void setOnOpenDirectMessages(Runnable handler);

    /**
     * Marks the button as chosen, or not. While it is, no workspace is selected in the rail,
     * and clicking any workspace chooses it again.
     */
    void setDirectMessagesSelected(boolean selected);
}
