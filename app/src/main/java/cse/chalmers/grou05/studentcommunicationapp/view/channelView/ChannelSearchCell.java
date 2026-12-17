package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.util.function.Consumer;

/** One row in the search results: the channel like in the channel list, and a Join button
 * if you are not a member yet, otherwise "Joined".*/
class ChannelSearchCell extends ListCell<ChannelSearchResult> {
    private final ChannelSymbol symbol = new ChannelSymbol();
    private final Label name = new Label();
    private final Label joined = new Label("Joined");
    private final Button join = new Button("Join");
    private final HBox content;
    private Channel channel;

    ChannelSearchCell(Consumer<Channel> onJoin) {
        getStyleClass().addAll("channel-cell", "channel-search-cell");
        name.getStyleClass().add("channel-name");
        name.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(name, Priority.ALWAYS);
        joined.getStyleClass().add("channel-joined");
        join.getStyleClass().add("join-button");
        // Not focusable, so the button can't keep the focus from the search field.
        join.setFocusTraversable(false);
        join.setOnAction(e -> onJoin.accept(channel));
        content = new HBox(symbol, name);
        content.getStyleClass().add("channel-cell-content");
    }

    @Override
    protected void updateItem(ChannelSearchResult result, boolean empty) {
        super.updateItem(result, empty);
        setText(null);
        if (empty || result == null) {
            channel = null;
            setGraphic(null);
            return;
        }
        channel = result.channel();
        name.setText(channel.getName());
        symbol.show(!channel.isPublic());
        content.getChildren().setAll(symbol, name, result.isMember() ? joined : join);
        setGraphic(content);
    }
}
