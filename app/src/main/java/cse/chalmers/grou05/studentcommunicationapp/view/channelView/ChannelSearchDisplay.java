package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;

import java.util.List;
import java.util.function.Consumer;

/** The only things ChannelSearchController needs from the channel search.*/
public interface ChannelSearchDisplay {
    /** Shows the results in place of the channel list.*/
    void showSearchResults(List<ChannelSearchResult> results);
    /** Goes back to the channel list, e.g. when the search field is cleared.*/
    void showChannelList();
    /** Called with the text every time the search field changes.*/
    void setOnSearch(Consumer<String> handler);
    /** Called when the user presses Join on a channel they are not a member of.*/
    void setOnJoin(Consumer<Channel> handler);
    /** Called when the user clicks a channel in the results.*/
    void setOnOpen(Consumer<Channel> handler);
}
