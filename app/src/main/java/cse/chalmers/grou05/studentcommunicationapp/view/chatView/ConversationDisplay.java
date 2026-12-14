package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;

// The only things ChannelController needs from the chat.
public interface ConversationDisplay {
    // channelName without "#": the display adds it, or a lock if the channel is private.
    void showConversation(String channelName, boolean isPrivate, ObservableConversation conversation);
    void showNoConversation();
}
