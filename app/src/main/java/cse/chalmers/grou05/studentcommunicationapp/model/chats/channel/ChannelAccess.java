package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.AbstractHandlesProfiles;

import java.util.*;

public class ChannelAccess extends AbstractHandlesProfiles implements HandlesChannelAccess{
    //a profile has access to exactly the channels it has a role in
    private final Map<Profile, Map<Channel, ChannelRole>> profileToRoles = new HashMap<>();

    @Override
    public void addProfile(Profile profile){
        super.addProfile(profile);
        profileToRoles.put(profile, new HashMap<>());
    }

    @Override
    public void removeProfile(Profile profile){
        if ((profile == null) || !profile.equals(profiles.get(profile.getId()))) {
            throw new IllegalArgumentException("ChannelAccess doesn't recognize profile");
        } else {
            super.removeProfile(profile);
            profileToRoles.remove(profile);
        }
    }


    @Override
    public void removeChannel(Channel channel) {
        for (Map<Channel, ChannelRole> roles : profileToRoles.values()) {
            roles.remove(channel);
        }
    }

    @Override
    public List<Profile> getPermittedProfiles(Channel channel) {
        List<Profile> profiles = new ArrayList<>();
        for(Profile profile : profileToRoles.keySet()){
            if(hasProfileAccess(profile, channel)){
                profiles.add(profile);
            }
        }
        return profiles;
    }

    public boolean hasProfileAccess(Profile profile, Channel channel) {
        if((profile == null) || channel == null){
            return false;
        }
        return profileToRoles.getOrDefault(profile, Map.of()).containsKey(channel);
    }

    /**
     * public-channels: every profile in the space can see them, so that they can find and join them<br>
     * private-channels: only profiles with access can see them
     * */
    @Override
    public boolean canSee(Profile profile, Channel channel) {
        if ((profile == null) || !profile.equals(profiles.get(profile.getId()))) {
            return false;
        }
        return channel.isPublic() || hasProfileAccess(profile, channel);
    }

    @Override
    public void revokeAccess(Profile profile, Channel channel) {
        if (profile == null) {
            throw new IllegalArgumentException("profile is null");
        } else if (channel == null) {
            throw new IllegalArgumentException("channel is null");
        } else if (!profileToRoles.containsKey(profile)){
            throw new IllegalArgumentException("profile not in space");
        } else {
            profileToRoles.get(profile).remove(channel);
        }
    }

    //getOrDfault so that we get an empty list instead of null if the profile has a few channels.
    //List.copOf so that no one can change access through the list they receive
    @Override
    public List<Channel> getProfileAccess(Profile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("profile is null");
        } else {
            return List.copyOf(profileToRoles.getOrDefault(profile, Map.of()).keySet());
        }
    }


    //profile and the Channel must be in the current workspace
        /// Am not sure how best to check this. Could make a check for channels in Workspace and the rest here?
    //putIfAbsent so that an admin who joins or is invited again does not become a member
    //obs: this does not check public/private, use joinChannel or inviteToChannel instead
    @Override
    public void addProfileAccess(Profile profile, Channel channel) throws IllegalArgumentException {
        if ((profile == null) || !profile.equals(profiles.get(profile.getId()))) {
            throw new IllegalArgumentException("ChannelAccess doesn't recognize profile");
        }
        profileToRoles.get(profile).putIfAbsent(channel, ChannelRole.MEMBER);
    }

    //public-channels: you search the channel and join yourself
    //private-channels: can not join by yourself, you have to have been invited
    @Override
    public void joinChannel(Profile profile, Channel channel) throws IllegalArgumentException {
        if (!channel.isPublic()) {
            throw new IllegalArgumentException("Private channels require an invite");
        }
        addProfileAccess(profile, channel);
    }

    //private-channels: someone who already has access invites another profile
    //works for public-channels aswell, it is not dangerous to invite someone there
    @Override
    public void inviteToChannel(Profile inviter, Profile invitee, Channel channel) throws IllegalArgumentException {
        if (invitee == null) {
            throw new IllegalArgumentException("profile is null");
        } else if (channel == null) {
            throw new IllegalArgumentException("channel is null");
        } else {
            if (!hasProfileAccess(inviter, channel)) {
                throw new IllegalArgumentException("Only profiles with access to the channel can invite others");
            }
        }
        addProfileAccess(invitee, channel);
    }

    @Override
    public boolean isAdmin(Profile profile, Channel channel) {
        return hasProfileAccess(profile, channel)
                && profileToRoles.get(profile).get(channel) == ChannelRole.ADMIN;
    }

    @Override
    public void promoteToAdmin(Profile admin, Profile member, Channel channel) throws IllegalArgumentException {
        if (!isAdmin(admin, channel)) {
            throw new IllegalArgumentException("Only admins of the channel can make others admin");
        }
        makeAdmin(member, channel);
    }

    //a new channel has no admin who can promote anyone, so the first one is set here
    //not in HandlesChannelAccess, otherwise anyone with a Workspace could make themselves admin
    public void addFirstAdmin(Profile member, Channel channel) throws IllegalArgumentException {
        for (Profile profile : getPermittedProfiles(channel)) {
            if (isAdmin(profile, channel)) {
                throw new IllegalArgumentException("Channel already has an admin");
            }
        }
        makeAdmin(member, channel);
    }

    private void makeAdmin(Profile member, Channel channel) {
        if (!hasProfileAccess(member, channel)) {
            throw new IllegalArgumentException("Only members of the channel can become admins");
        }
        profileToRoles.get(member).put(channel, ChannelRole.ADMIN);
    }
}
