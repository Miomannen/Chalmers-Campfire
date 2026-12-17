package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.chatLog.HasChatLogListeners;

/**A {@link Conversations} that can both be read and written while it is listened to
 * {@link cse.chalmers.grou05.studentcommunicationapp.view.chatView.ChatLogWindow} needs both, so we use the
 * {@link ObservableConversation} instead of {@link cse.chalmers.grou05.studentcommunicationapp.model.chatLog.ChatLog}
 * directly.*/
public interface ObservableConversation extends Conversations, HasChatLogListeners {
}
