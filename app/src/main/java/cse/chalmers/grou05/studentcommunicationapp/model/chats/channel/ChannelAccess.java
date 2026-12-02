package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.*;

public class ChannelAccess implements HandlesChannelAccess{
    private Map<Profile, Set<Channel>> channelToProfiles = new HashMap<>();

    @Override
    public void addProfile(Profile profile){
        channelToProfiles.put(profile, new HashSet<>());
    }

    @Override
    public List<Channel> getAccessibleChannels(Profile profile) {
        return List.copyOf(channelToProfiles.get(profile));
    }

    @Override
    public List<Profile> getPermittedProfiles(Channel channel) {
        List<Profile> profiles = new ArrayList<>();
        for(Profile profile : channelToProfiles.keySet()){
            if(channelToProfiles.get(profile).contains(channel)){
                profiles.add(profile);
            }
        }
        return profiles;
    }

    @Override
    public boolean hasAccessToChannel(Profile profile, Channel channel) {
        return channelToProfiles.get(channel).contains(profile);
    }

    @Override
    public void grantAccess(Profile profile, Channel channel) {
        channelToProfiles.get(profile).add(channel);
    }

    @Override
    public void revokeAccess(Profile profile, Channel channel) {
        channelToProfiles.get(profile).remove(channel);
    }

    //getOrDfault so that we get an empty list instead of null if the profile has a few channels.
    //List.copOf so that no one can change acess through the list they receive
    public List<Channel> getProfileAccess(Profile profile) {
        return List.copyOf(access.getOrDefault(profile, Set.of()));
    }

    //Both profile and the Channel must be in the current workspace
    //computeIfAbsent creates the profiles Set the first time you get a new Channek, then adds Channels only
    //obs: this does not check public/private, use joinChannel or inviteToChannel instead
    public void addProfileAccess(Profile profile, Channel channel) {
        if (!allProfiles.contains(profile)) {
            throw new IllegalArgumentException("Profile is not in this workspace");
        }
        if (!allChannels.contains(channel)) {
            throw new IllegalArgumentException("Channel is not in this workspace");
        }
        access.computeIfAbsent(profile, p -> new HashSet<>()).add(channel);
    }

    //public-channels: you search the channel and join yourself
    //private-channels: can not join by yourself, you have to have been invited
    public void joinChannel(Profile profile, Channel channel) {
        if (!channel.isPublic()) {
            throw new IllegalArgumentException("Private channels require an invite");
        }
        addProfileAccess(profile, channel);
    }

    //private-channels: someone who already has access invites another profile
    //works for public-channels aswell, it is not dangerous to invite someone there
    public void inviteToChannel(Profile inviter, Profile invitee, Channel channel) {
        if (!hasAccessToChannel(inviter, channel)) {
            throw new IllegalArgumentException("Only profiles with access to the channel can invite others");
        }
        addProfileAccess(invitee, channel);
    }
}
