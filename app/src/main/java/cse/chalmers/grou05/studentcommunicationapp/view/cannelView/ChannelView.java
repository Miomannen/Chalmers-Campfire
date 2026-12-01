package cse.chalmers.grou05.studentcommunicationapp.view.cannelView;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ChannelView extends VBox {
    private Label title = new Label("Channels");
    ObservableList<String> channels = FXCollections.observableArrayList();
    ListView<String> list = new ListView<>();

    public ChannelView(){
        list.setItems(channels);
        VBox.setVgrow(list, Priority.ALWAYS);
        this.setMaxWidth(500);
        this.setMinWidth(150);
        this.setPrefHeight(450);
        this.setMaxHeight(Double.MAX_VALUE);
        this.getChildren().addAll(title, list);
        placeHolderListMaker();
    }

    // Needs Channel-class and Controlls interface
    // private void addChannel(Channel channel)

    // this is a placeholder
    private void addChannel(String channel){
        channels.add(channel);
    }

    private void placeHolderListMaker(){
        for(int i = 0; i<5; i++){
            addChannel("channel " + i);
        }
    }
}
