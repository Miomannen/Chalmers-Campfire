package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.AbstractHandlesProfiles;

import java.util.*;

public class ChannelAccess extends AbstractHandlesProfiles implements HandlesChannelAccess{
    private final Map<Profile, Set<Channel>> profileTOChannels = new HashMap<>();

    @Override
    public void addProfile(Profile profile){
        super.addProfile(profile);
        profileTOChannels.put(profile, new HashSet<>());
    }

    @Override
    public void removeProfile(Profile profile){
        super.removeProfile(profile);
        profileTOChannels.remove(profile);
    }


    @Override
    public void removeChannel(Channel channel) {
        for (Set<Channel> channels : profileTOChannels.values()) {
            channels.remove(channel);
        }
    }

    @Override
    public List<Profile> getPermittedProfiles(Channel channel) {
        List<Profile> profiles = new ArrayList<>();
        for(Profile profile : profileTOChannels.keySet()){
            if(profileTOChannels.get(profile).contains(channel)){
                profiles.add(profile);
            }
        }
        return profiles;
    }

    public boolean hasProfileAccess(Profile profile, Channel channel) {
        if((profile == null) || channel == null){
            return false;
        }
        return profileTOChannels.getOrDefault(profile, Set.of()).contains(channel);
    }

    @Override
    public void revokeAccess(Profile profile, Channel channel) {
        if (profile == null) {
            throw new IllegalArgumentException("profile is null");
        } else if (channel == null) {
            throw new IllegalArgumentException("channel is null");
        } else if (!profileTOChannels.containsKey(profile)){
            throw new IllegalArgumentException("profile not in space");
        } else {
            profileTOChannels.get(profile).remove(channel);
        }
    }

    //getOrDfault so that we get an empty list instead of null if the profile has a few channels.
    //List.copOf so that no one can change access through the list they receive
    @Override
    public List<Channel> getProfileAccess(Profile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("profile is null");
        } else {
            return List.copyOf(profileTOChannels.getOrDefault(profile, Set.of()));
        }
    }


    //profile and the Channel must be in the current workspace
        /// Am not sure how best to check this. Could make a check for channels in Workspace and the rest here?
    //computeIfAbsent creates the profiles Set the first time you get a new Channek, then adds Channels only
    //obs: this does not check public/private, use joinChannel or inviteToChannel instead
    @Override
    public void addProfileAccess(Profile profile, Channel channel) throws IllegalArgumentException {
        if (profile == null || profiles.get(profile.getId()) != profile) {
            throw new IllegalArgumentException("ChannelAccess doesn't recognize profile");
        }
        profileTOChannels.computeIfAbsent(profile, p -> new HashSet<>()).add(channel);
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
}
