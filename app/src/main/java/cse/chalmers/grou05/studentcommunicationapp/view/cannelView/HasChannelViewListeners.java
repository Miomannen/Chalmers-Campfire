package cse.chalmers.grou05.studentcommunicationapp.view.cannelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;

public interface HasChannelViewListeners {
    public void addListener(ChannelViewListener l);
    public void removeListener(ChannelViewListener l);
    public void updateListeners(Channel c);
}
