package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import java.util.function.Consumer;

/** One row in the channel list: a "#" (or a lock for a private channel) and the channel's name.
 * Right-clicking it shows a menu for leaving the channel.*/
class ChannelCell extends ListCell<Channel> {
    private final ChannelSymbol symbol = new ChannelSymbol();
    private final Label name = new Label();
    private final HBox content;
    private final ContextMenu menu = new ContextMenu();

    ChannelCell(Consumer<Channel> onLeave) {
        getStyleClass().add("channel-cell");
        name.getStyleClass().add("channel-name");
        content = new HBox(symbol, name);
        content.getStyleClass().add("channel-cell-content");
        menu.getStyleClass().add("app-menu");

        MenuItem leave = new MenuItem("Leave channel");
        leave.getStyleClass().add("danger-item");
        leave.setOnAction(event -> onLeave.accept(getItem()));
        menu.getItems().add(leave);
    }

    @Override
    protected void updateItem(Channel channel, boolean empty) {
        super.updateItem(channel, empty);
        setText(null);
        if (empty || channel == null) {
            setGraphic(null);
            setContextMenu(null);
        } else {
            name.setText(channel.getName());
            symbol.show(!channel.isPublic());
            setGraphic(content);
            setContextMenu(menu);
        }
    }
}
