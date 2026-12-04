package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.HasChatLogListeners;

// en konversation som man både kan läsa/skriva i och lyssna på.
// ChatLogWindow behöver båda delarna, så den tar emot den här i stället för ChatLog direkt.
public interface ObservableConversation extends Conversations, HasChatLogListeners {
}
