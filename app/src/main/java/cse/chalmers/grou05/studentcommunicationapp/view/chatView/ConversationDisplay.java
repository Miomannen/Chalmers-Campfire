package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;

/**
 * The chat operations required by ChannelController.
 * Implementations display either an open conversation or the empty chat state.
 */
public interface ConversationDisplay {
    /**
     * Displays the selected channel's name and conversation.
     * {@code channelName} is provided without a leading "#"; the view adds the channel
     * icon or lock based on {@code isPrivate}.
     *
     * @param channelName the channel name to display
     * @param isPrivate whether the channel is private
     * @param conversation the messages and listener source for the open channel
     */
    void showConversation(String channelName, boolean isPrivate, ObservableConversation conversation);

    /**
     * Clears the open channel and disables message input.
     */
    void showNoConversation();
}
