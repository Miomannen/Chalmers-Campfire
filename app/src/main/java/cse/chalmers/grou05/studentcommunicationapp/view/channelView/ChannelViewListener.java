package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;

/**
 * Receives channel-selection changes from the channel list.
 * Controllers implement this to open the selected channel or clear the chat.
 */
public interface ChannelViewListener {
    /**
     * Reports the newly selected channel, or {@code null} if no channel is selected.
     *
     * @param channel the selected channel
     */
    public void updateChannelChoice(Channel channel);
}
