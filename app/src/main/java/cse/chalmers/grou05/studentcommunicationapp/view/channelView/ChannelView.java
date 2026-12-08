package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.view.ListNavigation;
import cse.chalmers.grou05.studentcommunicationapp.view.Listeners;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

// The open workspace's channels. Placed in the sidebar, which decides the width through the stylesheet.
public class ChannelView extends VBox implements HasChannelViewListeners, ChannelListDisplay {
    // A section heading above the list, like the group names in the design.
    private static final String TITLE = "Channels";

    private final ObservableList<Channel> channels = FXCollections.observableArrayList();
    private final Listeners<ChannelViewListener> listeners = new Listeners<>();
    private final ListView<Channel> listView = new ListView<>(channels);

    public ChannelView(List<Channel> workspaceChannels){
        channels.addAll(workspaceChannels);
        listView.setCellFactory(list -> new ChannelCell());
        ListNavigation.disableKeyboardNavigation(listView);
        listView.setPlaceholder(new Label("No joined channels"));
        Label title = new Label(TITLE);
        title.getStyleClass().add("section-heading");
        getStyleClass().add("channel-view");

        VBox.setVgrow(listView, Priority.ALWAYS);
        this.setMaxHeight(Double.MAX_VALUE);
        this.getChildren().addAll(title, listView);

        listView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldChannel, newChannel) -> updateListeners(newChannel));
        listView.getSelectionModel().select(0);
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

    @Override
    public void showChannels(List<Channel> newChannels, Channel selected) {
        listView.getSelectionModel().clearSelection();
        channels.setAll(newChannels);
        if (selected == null) {
            listView.getSelectionModel().selectFirst();
        } else {
            listView.getSelectionModel().select(selected);
        }
    }

    // Selects the channel steps places down the list (up if negative), starting over at the other
    // end. Works like a click, so the listeners are told about it.
    public void selectRelative(int steps) {
        ListNavigation.selectRelative(listView, steps);
    }

    private void updateListeners(Channel channel) {
        listeners.forEach(listener -> listener.updateChannelChoice(channel));
    }
}
