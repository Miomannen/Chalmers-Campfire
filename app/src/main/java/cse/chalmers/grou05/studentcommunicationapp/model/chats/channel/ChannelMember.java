package cse.chalmers.grou05.studentcommunicationapp.model.chats.channel;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

/**
 * A profile together with its role in one channel.
 * Used so that a view can show a channel's member list, including who is admin,
 * without asking for every profile's role separately.
 */
public record ChannelMember(Profile profile, ChannelRole role) {
}
