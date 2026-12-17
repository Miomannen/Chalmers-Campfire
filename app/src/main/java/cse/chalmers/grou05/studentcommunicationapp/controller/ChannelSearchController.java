package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelSearchDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelSearchResult;

import java.util.List;

/**
 * Controller for the channel search in the sidebar.<br>
 * Asks the {@link Model} which channels match, shows them in the {@link ChannelSearchDisplay},
 * and joins or opens a channel through the {@link ChannelListDisplay}, which opens it in the chat.
 */
public class ChannelSearchController {
    private final Model model;
    private final ChannelSearchDisplay search;
    private final ChannelListDisplay channelList;

    public ChannelSearchController(Model model, ChannelSearchDisplay search, ChannelListDisplay channelList) {
        this.model = model;
        this.search = search;
        this.channelList = channelList;

        search.setOnSearch(this::search);
        search.setOnJoin(this::join);
        search.setOnOpen(this::openResult);
    }

    /** An empty field shows the normal channel list again, not every channel in the workspace.*/
    private void search(String query) {
        if (query == null || query.isBlank()) {
            search.showChannelList();
            return;
        }
        List<Channel> joined = model.getAccessibleChannels();
        search.showSearchResults(model.searchChannels(query).stream()
                .map(channel -> new ChannelSearchResult(channel, joined.contains(channel)))
                .toList());
    }

    /** The model checks the rules. If the join is refused, the results stay so the user can try another one.*/
    private void join(Channel channel) {
        try {
            model.joinChannel(channel);
        } catch (IllegalArgumentException e) {
            return;
        }
        open(channel);
    }

    /** Only channels you are a member of can be opened. The others have to be joined with their button.*/
    private void openResult(Channel channel) {
        if (model.getAccessibleChannels().contains(channel)) {
            open(channel);
        }
    }

    /** showChannels ends the search and selects the channel, and ChannelController then opens it.*/
    private void open(Channel channel) {
        channelList.showChannels(model.getAccessibleChannels(), channel);
    }
}
