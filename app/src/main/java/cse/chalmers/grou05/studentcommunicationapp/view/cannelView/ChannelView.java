package cse.chalmers.grou05.studentcommunicationapp.view.cannelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class ChannelView extends VBox implements HasChannelViewListeners, ChannelListDisplay{
    ObservableList<Channel> channels = FXCollections.observableArrayList();
    private final List<ChannelViewListener> listeners = new ArrayList<>();

    ListView<Channel> listView = new ListView<>();

    String viewTitle = "Channels";

    public ChannelView(List<Channel> workspaceChannels){
        channels.addAll(workspaceChannels);
        listView.setItems(channels);
        listView.setPlaceholder(new Label("No joined channels"));
        Label title = new Label(viewTitle);

        VBox.setVgrow(listView, Priority.ALWAYS);
        this.setMaxWidth(500);
        this.setMinWidth(150);
        this.setPrefHeight(450);
        this.setMaxHeight(Double.MAX_VALUE);

        this.getChildren().addAll(title, listView);
        listView.getSelectionModel().selectedItemProperty().addListener(
                new ChangeListener<Channel>() {
                    @Override
                    public void changed(ObservableValue<? extends Channel> observableValue, Channel oldVal, Channel newVal) {
                        updateListeners(newVal);
                    }
                });
        listView.getSelectionModel().select(0);
    }

    public Channel getCurrentChannel(){
        return listView.getSelectionModel().getSelectedItem();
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

    public void updateListeners(Channel channel) {
        for(ChannelViewListener l: listeners){
            l.updateChannelChoice(channel);
        }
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
}
