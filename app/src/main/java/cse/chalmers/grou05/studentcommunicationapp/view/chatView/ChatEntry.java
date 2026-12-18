package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.model.Message;

/** One row in the chat list: the intro at the top of a {@link cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel}, or a message.*/
sealed interface ChatEntry {
    record Intro(String channelName, boolean isPrivate) implements ChatEntry {}

    /** The start of a direct message, with the name of the other person in it.*/
    record DirectIntro(String otherName) implements ChatEntry {}

    /** Only the first message of a group shows the sender (see {@link MessageView}).*/
    record Text(Message message, boolean startsGroup) implements ChatEntry {}
}
