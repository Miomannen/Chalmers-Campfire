package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;

import java.util.Objects;

/** One channel in the search results. Whether you are a member is decided by the controller,
 * so the view only shows it.*/
public record ChannelSearchResult(Channel channel, boolean isMember) {
    public ChannelSearchResult {
        Objects.requireNonNull(channel, "channel");
    }
}
