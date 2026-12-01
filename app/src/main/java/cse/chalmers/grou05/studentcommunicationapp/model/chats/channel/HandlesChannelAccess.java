package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.List;

public interface HandlesChannelAccess {
    public List<Channel> getChannels();
    public List<Profile> getProfiles(Channel channel);
    public boolean hasAccess(Channel channel, Profile profile);
    public void grant(Channel channel, Profile profile);
    public void revoke(Channel channel, Profile profile);

}
