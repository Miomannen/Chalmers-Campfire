package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;

import java.util.function.Consumer;

/** The only things LeaveChannelController needs from the channel list. */
public interface ChannelLeaveDisplay {
    /** Called when the user chooses to leave a channel. */
    void setOnLeave(Consumer<Channel> handler);

    /**
     * Asks the user to confirm leaving a private channel, which they can only join again if invited.
     * deletesChannel tells if they are the last member, so that leaving also deletes the channel.
     * onConfirm is only run if the user confirms, cancelling does nothing.
     */
    void confirmLeave(String channelName, boolean deletesChannel, Runnable onConfirm);
}
