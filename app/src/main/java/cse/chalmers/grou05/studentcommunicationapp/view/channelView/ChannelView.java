package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

// The open workspace's channels. Placed in the sidebar, which decides the width through the stylesheet.
public class ChannelView extends VBox implements HasChannelViewListeners, ChannelListDisplay {
    // A section heading above the list, like the group names in the design.
    private static final String TITLE = "Channels";

    private final ObservableList<Channel> channels = FXCollections.observableArrayList();
    private final List<ChannelViewListener> listeners = new ArrayList<>();
    private final ListView<Channel> listView = new ListView<>(channels);

    public ChannelView(List<Channel> workspaceChannels){
        channels.addAll(workspaceChannels);
        listView.setCellFactory(list -> new ChannelCell());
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

    private void updateListeners(Channel channel) {
        for(ChannelViewListener l: listeners){
            l.updateChannelChoice(channel);
        }
    }
}
