package cse.chalmers.grou05.studentcommunicationapp.view.directMessageView;

import cse.chalmers.grou05.studentcommunicationapp.view.Avatar;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;

/** One person with direct messages: their avatar and name, styled like a channel.
 * Used both in the direct messages and under a workspace's channels. */
public class DirectMessageCell extends ListCell<DirectMessageRow> {
    private final Avatar avatar = new Avatar();
    private final Label name = new Label();
    private final HBox content = new HBox(avatar, name);

    public DirectMessageCell() {
        // The channel's classes, so a direct message looks and behaves like a channel in the list.
        getStyleClass().addAll("channel-cell", "direct-message-cell");
        avatar.getStyleClass().add("direct-message-avatar");
        name.getStyleClass().add("channel-name");
        content.getStyleClass().add("channel-cell-content");
    }

    @Override
    protected void updateItem(DirectMessageRow row, boolean empty) {
        super.updateItem(row, empty);
        setText(null);
        if (empty || row == null) {
            setGraphic(null);
            return;
        }
        avatar.showName(row.name());
        name.setText(row.name());
        setGraphic(content);
    }
}
