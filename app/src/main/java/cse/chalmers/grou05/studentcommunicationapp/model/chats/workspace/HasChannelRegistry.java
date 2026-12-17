package cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.List;

public interface HasChannelRegistry {
    public Channel createChannel(Profile creator, String name, boolean isPublic, List<Profile> invitees);
    public void removeChannel(Channel channel);
    public void archiveChannel(Channel channel);
    public List<Channel> getAllChannels();
    public List<Channel> searchChannels(Profile profile, String query);
    public boolean containsChannel(String channelId);
    public Channel getChannel(String channelId);
}
