package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;

// One row in the channel list: a "#" and the channel's name. Looks are in style.css (.channel-cell).
class ChannelCell extends ListCell<Channel> {
    private final Label name = new Label();
    private final HBox content;

    ChannelCell() {
        getStyleClass().add("channel-cell");
        Label hash = new Label("#");
        hash.getStyleClass().add("channel-hash");
        name.getStyleClass().add("channel-name");
        content = new HBox(hash, name);
        content.getStyleClass().add("channel-cell-content");
    }

    @Override
    protected void updateItem(Channel channel, boolean empty) {
        super.updateItem(channel, empty);
        setText(null);
        if (empty || channel == null) {
            setGraphic(null);
        } else {
            name.setText(channel.getName());
            setGraphic(content);
        }
    }
}
