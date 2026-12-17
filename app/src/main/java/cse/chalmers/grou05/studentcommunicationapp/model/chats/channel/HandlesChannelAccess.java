package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.HandlesProfiles;

import java.util.List;

public interface HandlesChannelAccess extends HandlesProfiles {
    public void removeChannel(Channel channel);
    public List<Profile> getPermittedProfiles(Channel channel);
    public boolean hasProfileAccess(Profile profile, Channel channel);
    public boolean canSee(Profile profile, Channel channel);
    public void revokeAccess(Profile profile, Channel channel);
    public List<Channel> getProfileAccess(Profile profile);
    public void addProfileAccess(Profile profile, Channel channel);
    public void joinChannel(Profile profile, Channel channel);
    public void inviteToChannel(Profile inviter, Profile invitee, Channel channel);
    public boolean isAdmin(Profile profile, Channel channel);
    public void promoteToAdmin(Profile admin, Profile member, Channel channel);
    public void addFirstAdmin(Profile member, Channel channel);
}
