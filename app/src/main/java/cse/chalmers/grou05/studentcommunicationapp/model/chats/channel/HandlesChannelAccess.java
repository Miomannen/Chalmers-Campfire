package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.List;

public interface HandlesChannelAccess {
    public List<Channel> getChannels();
    public List<Profile> getProfiles();
    public boolean hasAccess(Profile profile);
    public void grant(Profile profile);
    public void revoke(Profile profile);

}
