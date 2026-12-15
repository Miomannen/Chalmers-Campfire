package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.*;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.HasChannelRegistry;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.HasProfileRegistry;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.UseChannelAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.AbstractHasIdName;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.HandlesProfiles;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileRegistry;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.MessageInput;

import java.util.ArrayList;
import java.util.List;

public class Workspace extends AbstractHasIdName implements HasChannelRegistry, HasProfileRegistry, UseChannelAccess {
    private final HandlesProfiles profiles = new ProfileRegistry();
    private final HandlesChannels channels = new ChannelRegistry();
    private HandlesChannelAccess channelAccess = new ChannelAccess();


    public Workspace(String name) {
        super(name);
    }

    // for creating object from database
    public Workspace(String id, String name) {
        this(id, name, new ChannelAccess());
    }

    //package-private so that tests can prepare the access
    Workspace(String id, String name, HandlesChannelAccess channelAccess) {
        super(id, name);

        this.channelAccess = channelAccess;
    }

    /** ChannelRegistry methods  **/

    public void addChannel(Channel channel) throws IllegalArgumentException{
        channels.addChannel(channel);
    }

    //same thing the other way: channel needs to be removed before profiles that had it saved
    public void removeChannel(Channel channel) throws IllegalArgumentException {
        if(!channels.containsChannel(channel.getId())){
            throw new IllegalArgumentException("Channel not in workspace");
        } else {
            channels.deleteChannel(channel.getId());
            channelAccess.removeChannel(channel);
        }
    }

    public void archiveChannel(Channel channel) throws IllegalArgumentException {
        if(!channels.containsChannel(channel.getId())){
            throw new IllegalArgumentException("Channel not in workspace");
        } else {
            channels.archiveChannel(channel.getId());
        }
    }


    public List<Channel> getAllChannels() {
        return channels.getActiveChannels();
    }

    public List<Channel> getArchivedChannels(){
        return channels.getArchivedChannels();
    }

    // The registry matches the names and the access decides what the profile may see.
    public List<Channel> searchChannels(Profile profile, String query) {
        return channels.searchActiveChannels(query).stream()
                .filter(channel -> canSee(profile, channel))
                .toList();
    }

    public boolean containsChannel(String channelId) {
        return channels.containsChannel(channelId) && channels.getStatus(channelId) == ChannelStatus.ACTIVE;
    }

    public Channel getChannel(String channelId) {
        return channels.getChannel(channelId);
    }

    /** ProfileRegistry methods  **/

    public void addProfile(Profile profile) {
        profiles.addProfile(profile);
        channelAccess.addProfile(profile);
    }

    //when removing a profile you have to remove the access as well,
    //otherwise the saved Channels are stuck under a profile that does not exist
    public void removeProfile(Profile profile) {
        profiles.removeProfile(profile);
        channelAccess.removeProfile(profile);
    }

    public Profile getProfile(String profileId) {
        return profiles.getProfile(profileId);
    }

    public List<Profile> getProfiles() {
        return profiles.getProfiles();
    }

    public List<String> getTitles() {
        return profiles.getTitles();
    }

    public boolean containsProfile(String profile) {
        return profiles.containsProfile(profile);
    }

    public boolean containsTitle(String title) {
        return profiles.containsTitle(title);
    }


    /** ChannelAccess methods  **/

    public List<Channel> getProfileAccess(Profile profile) {
        return channelAccess.getProfileAccess(profile);
    }

    //Both profile and the Channel must be in the current workspace
    //obs: this does not check public/private, use joinChannel or inviteToChannel instead
    public void addProfileAccess(Profile profile, Channel channel) throws IllegalArgumentException {
        if (containsChannel(channel.getId()) && containsProfile(profile.getId())) {
            channelAccess.addProfileAccess(profile, channel);
        } else if (!containsProfile(profile.getId())) {
            throw new IllegalArgumentException("Profile does not exist in this Workspace");
        } else {
            throw new IllegalArgumentException("Channel does not exist in this Workspace");
        }
    }

    public void joinChannel(Profile profile, Channel channel) throws IllegalArgumentException {
        if (!containsChannel(channel.getId())) {
            throw new IllegalArgumentException("Channel does not exist in this Workspace");
        }
        channelAccess.joinChannel(profile, channel);
    }

    public void inviteToChannel(Profile inviter, Profile invitee, Channel channel) {
        channelAccess.inviteToChannel(inviter, invitee, channel);
    }

    public List<Profile> getPermittedProfiles(Channel channel) {
        return channelAccess.getPermittedProfiles(channel);
    }

    public boolean hasProfileAccess(Profile profile, Channel channel) {
        if (!profiles.isSameProfile(profile)) {
            return false;
        }
        return channelAccess.hasProfileAccess(profile, channel);
    }

    public boolean canSee(Profile profile, Channel channel) {
        return channelAccess.canSee(profile, channel);
    }

    public void revokeAccess(Profile profile, Channel channel) {
        channelAccess.revokeAccess(profile, channel);}

    public boolean canPost(Profile profile, Channel channel){
        return  channelAccess.hasProfileAccess(profile, channel) && ((channels.getStatus(channel.getId()) == ChannelStatus.ACTIVE));
    }

    public boolean isAdmin(Profile profile, Channel channel) {
        return channelAccess.isAdmin(profile, channel);
    }

    public void promoteToAdmin(Profile admin, Profile member, Channel channel) {
        channelAccess.promoteToAdmin(admin, member, channel);
    }

    @Override
    public String toString(){
        return name;
    }
}
