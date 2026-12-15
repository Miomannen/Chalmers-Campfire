package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.*;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessage;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessageRegistry;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.AbstractHandlesProfiles;

import java.util.ArrayList;
import java.util.List;

public class Workspace extends AbstractHandlesProfiles implements HandlesChannelAccess {
    private final String id;
    private String name;

    private final List<String> allTitles = new ArrayList<>();
    private final HandlesChannels channels = new ChannelRegistry();
    private HandlesChannelAccess channelAccess = new ChannelAccess();
    private final DirectMessageRegistry directMessages = new DirectMessageRegistry();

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

        return channels.containsChannel(channelId) && channels.getStatus(channelId) == ChannelStatus.ACTIVE;
    }

    public Channel getChannel(String channelId) {
        return channels.getChannel(channelId);
    }

    public void addChannel(Channel channel) throws IllegalArgumentException{
        channels.addChannel(channel);
    }

    public boolean canPost(Profile profile, Channel channel){
        return  channelAccess.hasProfileAccess(profile, channel) && ((channels.getStatus(channel.getId()) == ChannelStatus.ACTIVE));
    }

    @Override
    public void addProfile(Profile profile) {
        super.addProfile(profile);
        channelAccess.addProfile(profile);
    }

    //when removing a profile you have to remove the access as well,
    //otherwise the saved Channels are stuck under a profile that does not exist
    //the channels are read first, since the profile has no access to look up once it is removed
    @Override
    public void removeProfile(Profile profile) {
        List<Channel> left = channelAccess.getProfileAccess(profile);
        super.removeProfile(profile);
        channelAccess.removeProfile(profile);
        for (Channel channel : left) {
            deleteIfAbandoned(channel);
        }
    }

    /**
     * Removes the profile's access to the channel. If it was the last member of a
     * private channel, the channel is deleted, since nobody can be invited to it again.
     * The channel and its chat log are kept so that the content can be read if it is reported.
     * Leaving a channel the profile has no access to does nothing.
     *
     * @throws IllegalArgumentException if the profile or channel is null, or the profile is not in this workspace
     */
    public void leaveChannel(Profile profile, Channel channel) throws IllegalArgumentException {
        boolean wasMember = hasProfileAccess(profile, channel);
        channelAccess.revokeAccess(profile, channel);
        if (wasMember) {
            deleteIfAbandoned(channel);
        }
    }

    /**
     * Tells if the profile is the only one with access to the channel, so that the
     * controller can warn before a private channel is deleted by leaving it.
     */
    public boolean isLastMember(Profile profile, Channel channel) {
        return hasProfileAccess(profile, channel) && getPermittedProfiles(channel).size() == 1;
    }

    /**
     * Returns the direct message between the two profiles, in either order, or starts one the first time.
     * Only the two profiles take part in it.
     *
     * @throws IllegalArgumentException if either profile is not in this workspace, or both are the same profile
     */
    public DirectMessage getOrCreateDirectMessage(Profile profile, Profile other) throws IllegalArgumentException {
        if (!isSameProfile(profile) || !isSameProfile(other)) {
            throw new IllegalArgumentException("Both profiles must be in this workspace");
        }
        return directMessages.getOrCreate(profile, other);
    }

    /** The direct messages the profile takes part in. Empty for a profile that is not in this workspace. */
    public List<DirectMessage> getDirectMessages(Profile profile) {
        if (!isSameProfile(profile)) {
            return List.of();
        }
        return directMessages.getDirectMessages(profile);
    }

    // Public channels are kept even when empty, since anyone in the workspace can join them again.
    private void deleteIfAbandoned(Channel channel) {
        if (!channel.isPublic()
                && channels.containsChannel(channel.getId())
                && channels.getStatus(channel.getId()) != ChannelStatus.DELETED
                && getPermittedProfiles(channel).isEmpty()) {
            channels.deleteChannel(channel.getId());
        }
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
        if (!containsChannel(channel.getId())) {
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
        if (!isSameProfile(profile)) {
            return false;
        }
        return channelAccess.hasProfileAccess(profile, channel);
    }

    @Override
    public boolean canSee(Profile profile, Channel channel) {
        return channelAccess.canSee(profile, channel);
    }

    // Goes through leaveChannel so that losing access follows the same rules as leaving.
    @Override
    public void revokeAccess(Profile profile, Channel channel) {
        leaveChannel(profile, channel);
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
