package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;

import java.util.List;

public interface HandlesChannels {
    void addChannel(Channel channel);

    // True for deleted channels as well, since they are kept.
    boolean containsChannel(String channelId);

    Channel getChannel(String channelId);

    ChannelStatus getStatus(String channelId);

    void archiveChannel(String channelId);

    void deleteChannel(String channelId);

    List<Channel> getActiveChannels();

    List<Channel> getArchivedChannels();

    // Ignores case and surrounding spaces. Names of deleted channels are free.
    boolean isNameTaken(String name);

    // Active channels whose name contains the query, ignoring case and surrounding spaces.
    // An empty query matches every active channel.
    List<Channel> searchActiveChannels(String query);
}
