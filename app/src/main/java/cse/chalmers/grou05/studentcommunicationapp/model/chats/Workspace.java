package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.*;
import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.AbstractHasIdName;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.HandlesProfiles;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileRegistry;

import java.util.ArrayList;
import java.util.List;

public class Workspace extends AbstractHasIdName implements HandlesProfiles {
    private final HandlesProfiles profiles = new ProfileRegistry();
    private final HandlesChannels channels = new ChannelRegistry();
    private final HandlesChannelAccess channelAccess = new ChannelAccess();

    public Workspace(String name) {
        super(name);
    }

    /** Profile methods  **/

    @Override
    public void addProfile(Profile profile) {
        profiles.addProfile(profile);
        channelAccess.addProfile(profile);
    }

    //when removing a profile you have to remove the access as well,
    //otherwise the saved Channels are stuck under a profile that does not exist
    @Override
    public void removeProfile(Profile profile) {
        profiles.removeProfile(profile);
        channelAccess.removeProfile(profile);
    }

    @Override
    public Profile getProfile(String profileId) {
        return profiles.getProfile(profileId);
    }

    @Override
    public List<Profile> getProfiles() {
        return profiles.getProfiles();
    }

    @Override
    public List<String> getTitles() {
        return profiles.getTitles();
    }

    @Override
    public boolean containsProfile(String profile) {
        return profiles.containsProfile(profile);
    }

    @Override
    public boolean containsTitle(String title) {
        return profiles.containsTitle(title);
    }

    /** Channel methods  **/

    public Channel createChannel(Profile creator, String name, boolean isPublic, List<Profile> invitees){
        Channel channel = new Channel(name, isPublic);
        addChannel(channel);
        addProfileAccess(creator, channel);
        for(Profile invitee: invitees){
            inviteToChannel(creator, invitee, channel);
        }
        return channel;
    }

    private void addChannel(Channel channel) throws IllegalArgumentException{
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

    public Channel getChannel(String channelId) {
        return channels.getChannel(channelId);
    }

    public List<Channel> getAllChannels() {
        return channels.getActiveChannels();
    }

    public List<Channel> getArchivedChannels(){
        return channels.getArchivedChannels();
    }

    public boolean containsChannel(String channelId) {
        return channels.containsChannel(channelId) && channels.getStatus(channelId) == ChannelStatus.ACTIVE;
    }

    /** Channel access methods **/

    //Both profile and the Channel must be in the current workspace
    //obs: this does not check public/private, use joinChannel or inviteToChannel instead

    private void addProfileAccess(Profile profile, Channel channel) throws IllegalArgumentException {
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

    public void revokeAccess(Profile profile, Channel channel) {
        channelAccess.revokeAccess(profile, channel);
    }


    public List<Channel> getProfileAccess(Profile profile) {
        return channelAccess.getProfileAccess(profile);
    }

    public List<Profile> getPermittedProfiles(Channel channel) {
        return channelAccess.getPermittedProfiles(channel);
    }

    public boolean hasProfileAccess(Profile profile, Channel channel) {
        if(!containsProfile(profile.getId())){
            return false;
        }
        return channelAccess.hasProfileAccess(profile, channel);
    }

    public boolean canPost(Profile profile, Channel channel){
        return  channelAccess.hasProfileAccess(profile, channel) && ((channels.getStatus(channel.getId()) == ChannelStatus.ACTIVE));
    }

    @Override
    public String toString(){
        return name;
    }
}
