package cse.chalmers.grou05.studentcommunicationapp.view.directMessageView;

import java.util.List;
import java.util.function.Consumer;

/** The only things DirectMessageController needs from the list of people with direct messages. */
public interface DirectMessageListDisplay {
    /**
     * Shows the people in the given order.
     *
     * @param selectedId the person whose direct messages are open, or null if none are
     */
    void showDirectMessages(List<DirectMessageRow> people, String selectedId);

    /** Called with the person's id when the user clicks someone in the list. */
    void setOnOpenDirectMessage(Consumer<String> handler);
}
