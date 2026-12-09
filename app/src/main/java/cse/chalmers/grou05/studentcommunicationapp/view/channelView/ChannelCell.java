package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;

// One row in the channel list: a "#" (or a lock for a private channel) and the channel's name.
// Looks are in style.css (.channel-cell).
class ChannelCell extends ListCell<Channel> {
    private final ChannelSymbol symbol = new ChannelSymbol();
    private final Label name = new Label();
    private final HBox content;

    ChannelCell() {
        getStyleClass().add("channel-cell");
        name.getStyleClass().add("channel-name");
        content = new HBox(symbol, name);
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
            symbol.show(!channel.isPublic());
            setGraphic(content);
        }
    }
}
