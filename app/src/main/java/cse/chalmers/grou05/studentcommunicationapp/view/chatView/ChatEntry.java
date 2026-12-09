package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;

// One row in the chat list: the intro at the top of a channel, or a message.
sealed interface ChatEntry {
    // "This is the beginning of #channel", above the first message.
    record Intro(String channelName, boolean isPrivate) implements ChatEntry {}

    // startsGroup: the first message of a group shows the sender's name and avatar (see MessageView).
    record Text(Message message, boolean startsGroup) implements ChatEntry {}
}
