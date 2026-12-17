package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.*;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessage;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.direct.DirectMessageRegistry;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.HasChannelRegistry;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.UseChannelAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.hasIdName.AbstractHasIdName;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.HandlesProfiles;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileRegistry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import java.util.List;
import java.util.Optional;

public class Workspace extends AbstractHasIdName implements HasChannelRegistry, HandlesProfiles, UseChannelAccess {
    private final HandlesProfiles profiles = new ProfileRegistry();
    private final HandlesChannels channels = new ChannelRegistry();
    private HandlesChannelAccess channelAccess = new ChannelAccess();
    private final DirectMessageRegistry directMessages = new DirectMessageRegistry();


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

    public Channel createChannel(Profile creator, String name, boolean isPublic, List<Profile> invitees){
        if(!containsProfile(creator.getId())){
            throw new IllegalArgumentException("Creator not in workspace");
        }
        Channel channel = new Channel(AbstractHasIdName.checkName(name), isPublic);
        addChannel(channel);
        addProfileAccess(creator, channel);
        channelAccess.addFirstAdmin(creator, channel);
        for(Profile invitee: invitees){
            if(!containsProfile(invitee.getId())){
                throw new IllegalArgumentException("Invitee "+ invitee +" not in workspace");
            }
            inviteToChannel(creator, invitee, channel);
        }
        return channel;
    }

    public Channel createChannel(Profile creator, String name, boolean isPublic){
        return createChannel(creator, name, isPublic, List.of());
    }

    /** protected, not private for test purposes.
     * use creatChannel to add new Channel
     * */
    protected void addChannel(Channel channel) throws IllegalArgumentException{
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
    //the channels are read first, since the profile has no access to look up once it is removed
    @Override
    public void removeProfile(Profile profile) {
        profiles.removeProfile(profile);
        List<Channel> left = channelAccess.getProfileAccess(profile);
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
     *
     * @throws IllegalArgumentException if either profile is not in this workspace, or both are the same profile
     */
    public DirectMessage getOrCreateDirectMessage(Profile profile, Profile other) throws IllegalArgumentException {
        Optional<DirectMessage> existing = getDirectMessage(profile, other);
        if (existing.isPresent()) {
            return existing.get();
        } else {
            return createDirectMessage(profile, other);
        }
    }

    /**
     * Returns the direct message between the two profiles, in either order, if one has been started.
     * Empty if either profile is not in this workspace.
     */
    public Optional<DirectMessage> getDirectMessage(Profile profile, Profile other) {
        if (!isInWorkspace(profile) || !isInWorkspace(other)) {
            return Optional.empty();
        }
        return directMessages.get(profile, other);
    }

    /**
     * Starts a direct message between the two profiles. Only the two profiles take part in it.
     *
     * @throws IllegalArgumentException if either profile is not in this workspace, both are the same profile,
     *                                  or the two already have a direct message
     */
    public DirectMessage createDirectMessage(Profile profile, Profile other) throws IllegalArgumentException {
        if (!isInWorkspace(profile) || !isInWorkspace(other)) {
            throw new IllegalArgumentException("Both profiles must be in this workspace");
        }
        return directMessages.create(profile, other);
    }

    /** The direct messages the profile takes part in. Empty for a profile that is not in this workspace. */
    public List<DirectMessage> getDirectMessages(Profile profile) {
        if (!isInWorkspace(profile)) {
            return List.of();
        }
        return directMessages.getDirectMessages(profile);
    }

    // Profiles are equal when their ids are, and every profile has its own id.
    private boolean isInWorkspace(Profile profile) {
        return profile != null && profiles.containsProfile(profile.getId());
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

    public Profile getProfile(String profileId) {
        return profiles.getProfile(profileId);
    }

    public List<Profile> getProfiles() {
        return profiles.getProfiles();
    }
/**
 * Returns the members of a channel together with their roles.
 * Admins come first, then members.
 */
    public List<ChannelMember> getMembers(Channel channel) {
        List<ChannelMember> members = new ArrayList<>();
        for (Profile profile : channelAccess.getPermittedProfiles(channel)) {
            ChannelRole role = channelAccess.isAdmin(profile, channel)
                    ? ChannelRole.ADMIN
                    : ChannelRole.MEMBER;
            members.add(new ChannelMember(profile, role));
        }
        members.sort(Comparator
                .comparing((ChannelMember m) -> m.role() != ChannelRole.ADMIN)
                .thenComparing(m -> m.profile().getName(), String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(members);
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
    /** protected, not private for test purposes.
     * use inviteToChannel, or joinChannel to get access
     * */
    protected void addProfileAccess(Profile profile, Channel channel) throws IllegalArgumentException {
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
        if (!isInWorkspace(profile)) {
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
    public boolean canPost(Profile profile, Channel channel){
        return  channelAccess.hasProfileAccess(profile, channel) && (
                (channels.getStatus(channel.getId()) == ChannelStatus.ACTIVE)
        );
    }

    @Override
    public String toString(){
        return getName();
    }
}
