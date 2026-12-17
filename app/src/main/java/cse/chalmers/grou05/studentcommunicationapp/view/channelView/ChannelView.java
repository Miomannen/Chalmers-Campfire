package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.ListNavigation;
import cse.chalmers.grou05.studentcommunicationapp.view.Listeners;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

/** The open workspace's channels, and a search field that shows other channels in their place.*/
public class ChannelView extends VBox implements HasChannelViewListeners, ChannelListDisplay, ChannelSearchDisplay {
    private static final String TITLE = "Channels";
    private static final String RESULTS_TITLE = "Search results";

    private final ObservableList<Channel> channels = FXCollections.observableArrayList();
    private final Listeners<ChannelViewListener> listeners = new Listeners<>();
    private final ListView<Channel> listView = new ListView<>(channels);

    private final TextField searchField = new TextField();
    private final Label title = new Label(TITLE);
    private final ObservableList<ChannelSearchResult> results = FXCollections.observableArrayList();
    private final ListView<ChannelSearchResult> resultsView = new ListView<>(results);
    // Do nothing until a controller sets them.
    private Consumer<String> onSearch = query -> {};
    private Consumer<Channel> onJoin = channel -> {};
    private Consumer<Channel> onOpen = channel -> {};

    public ChannelView(List<Channel> workspaceChannels){
        channels.addAll(workspaceChannels);
        listView.setCellFactory(list -> new ChannelCell());
        ListNavigation.disableKeyboardNavigation(listView);
        listView.setPlaceholder(new Label("No joined channels"));
        title.getStyleClass().add("section-heading");
        getStyleClass().add("channel-view");

        setUpSearch();

        VBox.setVgrow(listView, Priority.ALWAYS);
        VBox.setVgrow(resultsView, Priority.ALWAYS);
        this.setMaxHeight(Double.MAX_VALUE);
        this.getChildren().addAll(searchField, title, listView, resultsView);
        showList(true);

        listView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldChannel, newChannel) -> updateListeners(newChannel));
        listView.getSelectionModel().select(0);
    }

    private void setUpSearch() {
        searchField.setPromptText("Search channels");
        searchField.getStyleClass().add("channel-search");
        // Escape clears the search, like in Slack.
        searchField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                searchField.clear();
                event.consume();
            }
        });
        searchField.textProperty().addListener((observable, oldText, newText) -> onSearch.accept(newText));

        resultsView.setCellFactory(list -> new ChannelSearchCell(channel -> onJoin.accept(channel)));
        resultsView.setPlaceholder(new Label("No channels found"));
        ListNavigation.disableKeyboardNavigation(resultsView);
        // Every click is reported, the controller decides if the channel can be opened.
        resultsView.getSelectionModel().selectedItemProperty().addListener((observable, oldResult, newResult) -> {
            if (newResult != null) {
                onOpen.accept(newResult.channel());
            }
        });
    }

    @Override
    public void addListener(ChannelViewListener listener) {
        listeners.add(listener);
        listener.updateChannelChoice(listView.getSelectionModel().getSelectedItem());
    }

    @Override
    public void removeListener(ChannelViewListener listener) {
        listeners.remove(listener);
    }

    /** NOTE: Also ends a search, e.g. when the workspace changes or a channel has been joined.*/
    @Override
    public void showChannels(List<Channel> newChannels, Channel selected) {
        searchField.clear();
        showChannelList();
        listView.getSelectionModel().clearSelection();
        channels.setAll(newChannels);
        if (selected == null) {
            listView.getSelectionModel().selectFirst();
        } else {
            listView.getSelectionModel().select(selected);
        }
    }

    @Override
    public void showSearchResults(List<ChannelSearchResult> newResults) {
        results.setAll(newResults);
        showList(false);
    }

    @Override
    public void showChannelList() {
        results.clear();
        showList(true);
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

    public void selectRelative(int steps) {
        ListNavigation.selectRelative(listView, steps);
    }

    /** Only one of the lists is shown. managed=false so the hidden one doesn't take up space.*/
    private void showList(boolean channelList) {
        listView.setVisible(channelList);
        listView.setManaged(channelList);
        resultsView.setVisible(!channelList);
        resultsView.setManaged(!channelList);
        title.setText(channelList ? TITLE : RESULTS_TITLE);
    }

    private void updateListeners(Channel channel) {
        listeners.forEach(listener -> listener.updateChannelChoice(channel));
    }
}
