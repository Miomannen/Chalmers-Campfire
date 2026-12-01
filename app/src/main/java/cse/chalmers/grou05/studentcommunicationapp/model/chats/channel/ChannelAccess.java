package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.*;

public class ChannelAccess implements HandlesChannelAccess{
    private Map<Channel, Set<Profile>> channelToProfiles = new HashMap<>();

    @Override
    public List<Channel> getChannels() {
        return List.copyOf(channelToProfiles.keySet());
    }

    @Override
    public List<Profile> getProfiles(Channel channel) {
        return List.copyOf(channelToProfiles.get(channel));
    }

    @Override
    public boolean hasAccess(Channel channel, Profile profile) {
        return channelToProfiles.get(channel).contains(profile);
    }

    @Override
    public void grant(Channel channel, Profile profile) {
        channelToProfiles.get(channel).add(profile);
    }

    @Override
    public void revoke(Channel channel, Profile profile) {
        channelToProfiles.get(channel).remove(profile);
    }
}
