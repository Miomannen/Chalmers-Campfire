package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.List;

public interface HandlesChannelAccess {
    public void addProfile(Profile profile);
    public List<Channel> getAccessibleChannels(Profile profile);
    public List<Profile> getPermittedProfiles(Channel channel);
    public boolean hasAccessToChannel(Profile profile, Channel channel);
    public void grantAccess(Profile profile, Channel channel);
    public void revokeAccess(Profile profile, Channel channel);

}
