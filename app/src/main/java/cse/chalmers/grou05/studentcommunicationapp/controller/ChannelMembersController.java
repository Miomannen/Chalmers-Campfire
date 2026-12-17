package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelMember;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelRole;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.memberView.ChannelMemberRow;
import cse.chalmers.grou05.studentcommunicationapp.view.memberView.ChannelMembersDisplay;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Controller for the member list.
 * Shows the members of the {@link Model}'s open channel in the {@link ChannelMembersDisplay},
 * and shows them again every time the model says they may have changed.
 * A clicked member's profile is opened with openProfile.
 */
public class ChannelMembersController {
    private final ChannelMembersDisplay display;
    private final Consumer<Profile> openProfile;
    // The members last shown, by id, so a click in the view can be found again.
    private final Map<String, Profile> shown = new HashMap<>();

    /**
     * @param openProfile opens a profile in the profile panel, e.g. {@link ProfileViewController#open}
     */
    public ChannelMembersController(Model model, ChannelMembersDisplay display, Consumer<Profile> openProfile) {
        this.display = display;
        this.openProfile = openProfile;
        display.setOnOpenMember(this::open);
        model.addChannelMembersListener(this::show);
        show(model.getActiveChannelMembers());
    }

    // Keeps the model's order: admins first, then by name.
    private void show(List<ChannelMember> members) {
        shown.clear();
        members.forEach(member -> shown.put(member.profile().getId(), member.profile()));
        display.showMembers(members.stream()
                .map(member -> new ChannelMemberRow(
                        member.profile().getId(),
                        member.profile().getName(),
                        member.profile().getTitles(),
                        member.role() == ChannelRole.ADMIN))
                .toList());
    }

    private void open(String profileId) {
        Profile profile = shown.get(profileId);
        if (profile != null) {
            openProfile.accept(profile);
        }
    }
}
