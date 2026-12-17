package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelListDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelSearchDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.channelView.ChannelSearchResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

public class ChannelSearchControllerTest {
    private final Account account = new MainAccount("1", "Account");
    private final Workspace workspace = new Workspace("w", "Workspace");
    private final Channel general;
    private final Channel games;
    private final Channel secret;
    private final FakeSearch search = new FakeSearch();
    private final FakeChannelList channelList = new FakeChannelList();
    private final Model model;
    private final Account CHANNEL_CREATOR = new MainAccount("2", "Creator");

    public ChannelSearchControllerTest() {
        CHANNEL_CREATOR.addWorkspace(workspace);
        general = workspace.createChannel(CHANNEL_CREATOR.getProfile(workspace), "general", true);
        games = workspace.createChannel(CHANNEL_CREATOR.getProfile(workspace), "games", true);
        secret = workspace.createChannel(CHANNEL_CREATOR.getProfile(workspace), "general secrets", false);
        account.addWorkspace(workspace);
        workspace.joinChannel(account.getProfile(workspace), general);
        model = new Model(account);
        new ChannelSearchController(model, search, channelList);
    }

    @Test
    public void searchShowsMatchingChannelsAndWhetherYouAreAMember() {
        // Also matches "general secrets", but that one is private and you have no access.
        search.onSearch.accept("g");

        assertEquals(List.of(new ChannelSearchResult(general, true), new ChannelSearchResult(games, false)),
                search.results);
    }

    @Test
    public void privateChannelsWithoutAccessAreNotFound() {
        search.onSearch.accept("secret");

        assertEquals(List.of(), search.results);
    }

    @Test
    public void clearingTheSearchShowsTheChannelListAgain() {
        search.onSearch.accept("ga");

        search.onSearch.accept("  ");

        assertTrue(search.showsChannelList);
        assertNull(search.results);
    }

    @Test
    public void joiningAChannelShowsItSelectedInTheChannelList() {
        search.onJoin.accept(games);

        assertTrue(model.getAccessibleChannels().contains(games));
        assertEquals(model.getAccessibleChannels(), channelList.channels);
        assertSame(games, channelList.selected);
    }

    @Test
    public void aRefusedJoinChangesNothing() {
        search.onJoin.accept(secret);

        assertFalse(model.getAccessibleChannels().contains(secret));
        assertNull(channelList.channels);
    }

    @Test
    public void openingAJoinedChannelSelectsIt() {
        search.onOpen.accept(general);

        assertSame(general, channelList.selected);
    }

    @Test
    public void clickingAChannelYouAreNotInDoesNotOpenIt() {
        search.onOpen.accept(games);

        assertNull(channelList.channels);
        assertFalse(model.getAccessibleChannels().contains(games));
    }

    private static class FakeSearch implements ChannelSearchDisplay {
        List<ChannelSearchResult> results;
        boolean showsChannelList;
        Consumer<String> onSearch;
        Consumer<Channel> onJoin;
        Consumer<Channel> onOpen;

        @Override
        public void showSearchResults(List<ChannelSearchResult> results) {
            this.results = results;
            showsChannelList = false;
        }

        @Override
        public void showChannelList() {
            results = null;
            showsChannelList = true;
        }

        @Override
        public void setOnSearch(Consumer<String> handler) {
            onSearch = handler;
        }

        @Override
        public void setOnJoin(Consumer<Channel> handler) {
            onJoin = handler;
        }

        @Override
        public void setOnOpen(Consumer<Channel> handler) {
            onOpen = handler;
        }
    }

    private static class FakeChannelList implements ChannelListDisplay {
        List<Channel> channels;
        Channel selected;

        @Override
        public void showChannels(List<Channel> channels, Channel selected) {
            this.channels = channels;
            this.selected = selected;
        }
    }
}
