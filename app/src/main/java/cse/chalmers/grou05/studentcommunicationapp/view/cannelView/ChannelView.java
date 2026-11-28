package cse.chalmers.grou05.studentcommunicationapp.view.cannelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class ChannelView extends VBox implements HasChannelViewListeners {
    private Label title = new Label("Channels");
    private List<ChannelViewListener> listeners = new ArrayList<>();
    ObservableList<Channel> channels = FXCollections.observableArrayList();
    ListView<Channel> list = new ListView<>();

    public ChannelView(Channel c){
        channels.add(c);
        list.setItems(channels);
        this.getChildren().addAll(title, list);
        list.getSelectionModel().selectedItemProperty().addListener(
                new ChangeListener<Channel>() {
                    @Override
                    public void changed(ObservableValue<? extends Channel> observableValue, Channel oldVal, Channel newVal) {
                        updateListeners(newVal);
                    }
                });
    }

    // Needs Channel-class and Controlls interface
    // private void addChannel(Channel channel)

    // this is a placeholder
    private void addChannel(Channel channel){
        channels.add(channel);
    }

    private void placeHolderListMaker(){
        for(int i = 0; i<5; i++){
            addChannel(new Channel(""+i, "channel " + i, true));
        }
    }



    @Override
    public void addListener(ChannelViewListener l) {
        listeners.add(l);
    }

    @Override
    public void removeListener(ChannelViewListener l) {
        listeners.remove(l);
    }

    @Override
    public void updateListeners(Channel c) {
        for(ChannelViewListener l: listeners){
            l.updateChannelChoice(c);
        }
    }
}
