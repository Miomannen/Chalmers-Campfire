package cse.chalmers.grou05.studentcommunicationapp.view.cannelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceItemListener;
import cse.chalmers.grou05.studentcommunicationapp.view.workspaceView.WorkspaceViewListener;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class ChannelView extends VBox implements HasChannelViewListeners, WorkspaceViewListener, WorkspaceItemListener {
    ObservableList<Channel> channels = FXCollections.observableArrayList();
    private final List<ChannelViewListener> listeners = new ArrayList<>();

    ListView<Channel> listView = new ListView<>();

    String viewTitle = "Channels";

    public ChannelView(List<Channel> workspaceChannels){
        channels.addAll(workspaceChannels);
        listView.setItems(channels);
        Label title = new Label(viewTitle);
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

    // this is a placeholder
    private void addChannel(Channel channel){
        channels.add(channel);
    }

    private void placeHolderListMaker(){
        for(int i = 0; i<5; i++){
            addChannel(new Channel(""+i, "channel " + i, true));
        }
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

    @Override
    public void updateListeners(Channel channel) {
        for(ChannelViewListener l: listeners){
            System.out.println("is here");
            l.updateChannelChoice(channel);
        }
    }

    @Override
    public void update(Workspace workspace) {
        channels.clear();
        channels.addAll(workspace.getAllChannels());
        listView.getSelectionModel().select(0);
    }

    @Override
    public void updateWorkspaceChoice(Workspace workspace) {
        channels.clear();
        channels.addAll(workspace.getAllChannels());
        listView.getSelectionModel().select(0);
        updateListeners(listView.getSelectionModel().getSelectedItem());
    }
}
