package cse.chalmers.grou05.studentcommunicationapp.view.memberView;

import java.util.List;
import java.util.function.Consumer;

/** The only things ChannelMembersController needs from the member list. */
public interface ChannelMembersDisplay {
    /** Shows the members in the given order, or that there are none if the list is empty. */
    void showMembers(List<ChannelMemberRow> members);

    /** Called with the member's id when a member is clicked, to open their profile. */
    void setOnOpenMember(Consumer<String> handler);
}
