package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

/** NOTE: Notifying listeners stays private in the implementing class.*/
public interface HasChannelViewListeners {
    public void addListener(ChannelViewListener listener);
    public void removeListener(ChannelViewListener listener);
}
