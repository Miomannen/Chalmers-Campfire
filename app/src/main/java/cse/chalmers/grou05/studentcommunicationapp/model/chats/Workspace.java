package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.HandlesChannelAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Set;

public class Workspace implements HandlesChannelAccess {
    private final String id;
    private String name;

    private final List<String> allTitles = new ArrayList<>();
    private final List<Profile> allProfiles = new ArrayList<>();
    private final List<Channel> allChannels = new ArrayList<>();
    //access = which channels are saved to every profile (the ones one joined or was invited to)
    //it is a Set and not one lone Channel, otherwise every new Channel would overwrite the older. 
    //all public Channels are in allChannels, so searching is there and not here

    private final HandlesChannelAccess channelAccess = new ChannelAccess();
    private final Map<Profile, Set<Channel>> access = new HashMap<>();

    public Workspace(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public List<Channel> getAllChannels() {
        return List.copyOf(allChannels);
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public boolean containsTitle(String title) {
        return allTitles.contains(title);
    }

    public List<String> getTitles() {
        return List.copyOf(allTitles);
    }

    public boolean containsProfile(String profileId) {
        for (Profile profile : allProfiles) {
            if (profile.getId().equals(profileId)) {
                return true;
            }
        }
        return false;
    }

    public boolean containsChannel(String channelId) {
        for (Channel channel : allChannels) {
            if (channel.getId().equals(channelId)) {
                return true;
            }
        }
        return false;
    }

    public Profile getProfile(String profileId) {
        for (Profile profile : allProfiles) {
            if (profile.getId().equals(profileId)) {
                return profile;
            }
        }
        throw new NoSuchElementException("No profile with id: " + profileId);
    }

    public Channel getChannel(String channelId) {
        for (Channel channel : allChannels) {
            if (channel.getId().equals(channelId)) {
                return channel;
            }
        }
        throw new NoSuchElementException("No channel with id: " + channelId);
    }

    public void addProfile(Profile profile) {
        if (containsProfile(profile.getId())) {
            throw new IllegalArgumentException("Profile is already in this workspace");
        }
        allProfiles.add(profile);
        channelAccess.addProfile(profile);
    }

    public void addChannel(Channel channel) {
        if (containsChannel(channel.getId())) {
            throw new IllegalArgumentException("Channel is already in this workspace");
        }
        allChannels.add(channel);
    }

    //when removing a profile you have to remove the access aswell,
    //otherwise the saved Channels are stuck under a profile that does not exist
    public void removeProfile(Profile profile) {
        if (this.containsProfile(profile.getId())) {
            allProfiles.remove(profile);
            remove(profile);
        } else {
            throw new IllegalArgumentException("Profile does not exist in this Workspace");
        }
    }

    //same thing the other way: channel needs to be removed before profiles that had it saved
    public void removeChannel(Channel channel) {
        if (this.containsChannel(channel.getId())) {
            allChannels.remove(channel);
            for (Set<Channel> channels : access.values()) {
                channels.remove(channel);
            }
        } else {
            throw new IllegalArgumentException("Channel does not exist in this Workspace");
        }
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




    @Override
    public List<Channel> getAccessibleChannels(Profile profile) {
        return channelAccess.getAccessibleChannels();
    }

    @Override
    public List<Profile> getPermittedProfiles(Channel channel) {
        return channelAccess.getPermittedProfiles(channel);
    }

    @Override
    public boolean hasAccessToChannel(Profile profile, Channel channel) {
        return channelAccess.hasAccessToChannel(profile, channel);
    }

    @Override
    public void grantAccess(Profile profile, Channel channel) {
        channelAccess.grantAccess(profile, channel);
    }

    @Override
    public void revokeAccess(Profile profile, Channel channel) {
        channelAccess.revokeAccess(profile, channel);
    }

    @Override
    public String toString(){
        return name;
    }
}
