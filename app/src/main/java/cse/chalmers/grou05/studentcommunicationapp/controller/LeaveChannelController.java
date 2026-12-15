package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelLeaveDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelListDisplay;

/**
 * Controller for leaving a channel.
 * Asks the {@link ChannelLeaveDisplay} to confirm first if the channel is private,
 * leaves through the {@link Model} and then shows the remaining channels in the {@link ChannelListDisplay}.
 */
public class LeaveChannelController {
    private final Model model;
    private final ChannelLeaveDisplay display;
    private final ChannelListDisplay channelList;

    public LeaveChannelController(Model model, ChannelLeaveDisplay display, ChannelListDisplay channelList) {
        this.model = model;
        this.display = display;
        this.channelList = channelList;

        display.setOnLeave(this::leave);
    }

    // A private channel can only be joined again with an invite, so leaving one is confirmed first.
    // Only the last member deletes it by leaving, public channels are kept when empty.
    private void leave(Channel channel) {
        if (channel.isPublic()) {
            leaveNow(channel);
        } else {
            display.confirmLeave(channel.getName(), model.isLastMember(channel), () -> leaveNow(channel));
        }
    }

    // The open channel stays open. If it was the one you left it is null, and the first channel opens instead.
    private void leaveNow(Channel channel) {
        model.leaveChannel(channel);
        channelList.showChannels(model.getAccessibleChannels(), model.getActiveChannel());
    }
}
