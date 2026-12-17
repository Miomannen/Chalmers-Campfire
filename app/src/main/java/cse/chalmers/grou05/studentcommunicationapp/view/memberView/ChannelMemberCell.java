package cse.chalmers.grou05.studentcommunicationapp.view.memberView;

import cse.chalmers.grou05.studentcommunicationapp.view.Avatar;
import javafx.scene.control.Label;
import javafx.scene.Cursor;
import javafx.scene.control.ListCell;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/** One member in the list: avatar, name, an admin badge and the titles below the name. Clicking it opens their profile. */
class ChannelMemberCell extends ListCell<ChannelMemberRow> {
    private final Avatar avatar = new Avatar();
    private final Label name = new Label();
    private final Label adminBadge = new Label("Admin");
    private final FlowPane titles = new FlowPane();
    private final HBox content;

    ChannelMemberCell(Consumer<String> onOpen) {
        getStyleClass().add("member-cell");
        setOnMouseClicked(event -> {
            if (!isEmpty() && event.getButton() == MouseButton.PRIMARY) {
                onOpen.accept(getItem().id());
            }
        });
        avatar.getStyleClass().add("member-avatar");
        name.getStyleClass().add("member-name");
        adminBadge.getStyleClass().add("member-admin-badge");
        titles.getStyleClass().add("member-titles");

        // A long name is shortened with "...", the admin badge never is.
        name.setMinWidth(0);
        adminBadge.setMinWidth(Region.USE_PREF_SIZE);
        HBox nameRow = new HBox(name, adminBadge);
        nameRow.getStyleClass().add("member-name-row");

        VBox text = new VBox(nameRow, titles);
        text.getStyleClass().add("member-text");
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        content = new HBox(avatar, text);
        content.getStyleClass().add("member-cell-content");
        // Lets the list decide the width, so many titles wrap instead of widening the list.
        setPrefWidth(0);
    }

    @Override
    protected void updateItem(ChannelMemberRow member, boolean empty) {
        super.updateItem(member, empty);
        setText(null);
        if (empty || member == null) {
            setGraphic(null);
            setCursor(Cursor.DEFAULT);
            return;
        }
        setCursor(Cursor.HAND);
        avatar.showName(member.name());
        name.setText(member.name());
        adminBadge.setVisible(member.admin());
        adminBadge.setManaged(member.admin());

        titles.getChildren().clear();
        for (String title : member.titles()) {
            Label badge = new Label(title);
            badge.getStyleClass().add("title-badge");
            titles.getChildren().add(badge);
        }
        titles.setVisible(!member.titles().isEmpty());
        titles.setManaged(!member.titles().isEmpty());
        setGraphic(content);
    }
}
