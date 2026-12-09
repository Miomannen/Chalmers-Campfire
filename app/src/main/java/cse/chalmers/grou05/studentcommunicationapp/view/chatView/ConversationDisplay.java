package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;

// The only things ChannelController needs from the chat.
public interface ConversationDisplay {
    // Shows the channel's messages. channelName is only the name, e.g. "general": the display adds
    // the "#", or a lock if the channel is private.
    void showConversation(String channelName, boolean isPrivate, ObservableConversation conversation);
    void showNoConversation();
}
