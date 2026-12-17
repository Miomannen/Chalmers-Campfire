package cse.chalmers.grou05.studentcommunicationapp.view.channelView;



import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;

import java.util.List;

/** The only thing WorkspaceController needs from the channel list.*/
public interface ChannelListDisplay {
    /** Shows the channels and selects the given one, or the first one if selected is null.*/
    void showChannels(List<Channel> channels, Channel selected);
}
