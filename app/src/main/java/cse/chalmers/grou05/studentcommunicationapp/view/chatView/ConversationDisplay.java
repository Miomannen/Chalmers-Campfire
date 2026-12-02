package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.ObservableConversation;

// The only things ChannelController needs from the chat.
public interface ConversationDisplay {
    void showConversation(String title, ObservableConversation conversation);
    void showNoConversation();
}
