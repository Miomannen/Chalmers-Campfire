package cse.chalmers.grou05.studentcommunicationapp.view.cannelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;

public interface HasChannelViewListeners {
    public void addListener(ChannelViewListener listener);
    public void removeListener(ChannelViewListener listener);
    public void updateListeners(Channel channel);
}
