package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageTab;

import java.util.List;
import java.util.function.Consumer;

/** The only things DirectMessageController needs from the chat. */
public interface DirectMessageChatDisplay {
    /**
     * Shows a direct message in the chat, like a channel but with "@" and the other person's name,
     * and with a tab for every workspace where you can have direct messages with them.
     *
     * @param otherName the name of the other person in it
     * @param conversation its messages, which new ones are sent to
     * @param tabs one per workspace you share with them, or none to show no tabs
     * @param selectedTabId the id of the tab whose direct message is shown
     */
    void showDirectMessage(String otherName, ObservableConversation conversation,
                           List<DirectMessageTab> tabs, String selectedTabId);

    /** Called with a tab's id when the user clicks another tab. */
    void setOnSwitchDirectMessageTab(Consumer<String> handler);

    /** Shows that nothing is open, e.g. before someone is chosen in the direct messages. */
    void showNoConversation();
}
