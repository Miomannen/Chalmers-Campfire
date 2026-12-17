package cse.chalmers.grou05.studentcommunicationapp.model;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelMember;

import java.util.List;

/** Told when the members of the open channel may have changed, e.g. another channel was opened or someone left. */
public interface ChannelMembersListener {
    /** @param members the open channel's members, admins first and then by name. Empty if no channel is open. */
    void onChannelMembersChanged(List<ChannelMember> members);
}
