package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.HandlesChannelAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.AbstractHandlesProfiles;

import java.util.ArrayList;
import java.util.List;

public class Workspace extends AbstractHandlesProfiles implements HandlesChannelAccess {
    private final String id;
    private String name;

    private final List<String> allTitles = new ArrayList<>();
    private final List<Channel> allChannels = new ArrayList<>();
    //access = which channels are saved to every profile (the ones one joined or was invited to)
    //it is a Set and not one lone Channel, otherwise every new Channel would overwrite the older. 
    //all public Channels are in allChannels, so searching is there and not here

    private final HandlesChannelAccess channelAccess;

    public Workspace(String id, String name) {
        this(id, name, new ChannelAccess());
    }

    //package-private so that tests can prepare the access
    Workspace(String id, String name, HandlesChannelAccess channelAccess) {
        this.id = id;
        this.name = name;
        this.channelAccess = channelAccess;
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

    public boolean containsChannel(String channelId) {
        for (Channel channel : allChannels) {
            if (channel.getId().equals(channelId)) {
                return true;
            }
        }
        return false;
    }

    public Channel getChannel(String channelId) throws IllegalArgumentException{
        for (Channel channel : allChannels) {
            if (channel.getId().equals(channelId)) {
                return channel;
            }
        }
        throw new IllegalArgumentException("No channel with id: " + channelId);
    }

    public void addChannel(Channel channel) throws IllegalArgumentException{
        if (containsChannel(channel.getId())) {
            throw new IllegalArgumentException("Channel is already in this workspace");
        }
        allChannels.add(channel);
    }

    @Override
    public void addProfile(Profile profile) {
        super.addProfile(profile);
        channelAccess.addProfile(profile);
    }

    //when removing a profile you have to remove the access as well,
    //otherwise the saved Channels are stuck under a profile that does not exist
    @Override
    public void removeProfile(Profile profile) {
        super.removeProfile(profile);
        channelAccess.removeProfile(profile);
    }

    //same thing the other way: channel needs to be removed before profiles that had it saved
    public void removeChannel(Channel channel) throws IllegalArgumentException {
        if (containsChannel(channel.getId())) {
            allChannels.remove(channel);
            channelAccess.removeChannel(channel);
        } else {
            throw new IllegalArgumentException("Channel does not exist in this Workspace");
        }
    }

    @Override
    public List<Channel> getProfileAccess(Profile profile) {
        return channelAccess.getProfileAccess(profile);
    }

    //Both profile and the Channel must be in the current workspace
    //obs: this does not check public/private, use joinChannel or inviteToChannel instead
    @Override
    public void addProfileAccess(Profile profile, Channel channel) throws IllegalArgumentException {
        if (containsChannel(channel.getId()) && containsProfile(profile.getId())) {
            channelAccess.addProfileAccess(profile, channel);
        } else if (!containsProfile(profile.getId())) {
            throw new IllegalArgumentException("Profile does not exist in this Workspace");
        } else {
            throw new IllegalArgumentException("Channel does not exist in this Workspace");
        }
    }

    @Override
    public void joinChannel(Profile profile, Channel channel) throws IllegalArgumentException {
        if (!containsChannel(channel.getId()) && containsProfile(profile.getId())) {
            throw new IllegalArgumentException("Channel does not exist in this Workspace");
        }
        channelAccess.joinChannel(profile, channel);
    }

    @Override
    public void inviteToChannel(Profile inviter, Profile invitee, Channel channel) {
        channelAccess.inviteToChannel(inviter, invitee, channel);
    }

    @Override
    public List<Profile> getPermittedProfiles(Channel channel) {
        return channelAccess.getPermittedProfiles(channel);
    }

    @Override
    public boolean hasProfileAccess(Profile profile, Channel channel) {
        if(!profiles.contains(profile)){
            return false;
        }
        return channelAccess.hasProfileAccess(profile, channel);
    }

    @Override
    public void revokeAccess(Profile profile, Channel channel) {
        channelAccess.revokeAccess(profile, channel);
    }

    @Override
    public boolean isAdmin(Profile profile, Channel channel) {
        return channelAccess.isAdmin(profile, channel);
    }

    @Override
    public void promoteToAdmin(Profile admin, Profile member, Channel channel) {
        channelAccess.promoteToAdmin(admin, member, channel);
    }

    @Override
    public String toString(){
        return name;
    }
}
