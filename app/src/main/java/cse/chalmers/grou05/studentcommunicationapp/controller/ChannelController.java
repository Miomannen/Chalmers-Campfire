package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileListener;
import cse.chalmers.grou05.studentcommunicationapp.view.cannelView.ChannelViewListener;
import cse.chalmers.grou05.studentcommunicationapp.view.chatView.ConversationDisplay;

/**
 * Controller for the channel list.
 * Selects the clicked channel in the {@link Model} and opens its conversation in the {@link ConversationDisplay}.
 */
public class ChannelController implements ChannelViewListener, ProfileListener {
    private final Model model;
    private final ConversationDisplay display;

    public ChannelController(Model model, ConversationDisplay display) {
        this.model = model;
        this.display = display;
    }

    @Override
    public void updateChannelChoice(Channel channel) {
        // null while switching workspace, or if there are no channels to show.
        if (channel == null) {
            display.showNoConversation();
            return;
        }
        model.selectChannel(channel);
        display.showConversation(model.getActiveWorkspace().getName() + " / " + channel.getName(), channel.getChatlog());
    }

    @Override
    public void updateOnProfileChange() {
        Channel channel = model.getActiveChannel();
        display.showConversation(model.getActiveWorkspace().getName() + " / " + channel.getName(), channel.getChatlog());
    }
}
