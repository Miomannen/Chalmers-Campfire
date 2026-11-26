package cse.chalmers.grou05.studentcommunicationapp.view.cannelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Channel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

public class ChannelView extends VBox {
    private Label title = new Label("Channels");
    ObservableList<Channel> channels = FXCollections.observableArrayList();
    ListView<Channel> list = new ListView<>();

    public ChannelView(){
        list.setItems(channels);
        this.getChildren().addAll(title, list);
        list.getSelectionModel().

        placeHolderListMaker();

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

    public void addListListener()
}
