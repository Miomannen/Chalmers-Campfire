package cse.chalmers.grou05.studentcommunicationapp.view.userView;

import cse.chalmers.grou05.studentcommunicationapp.view.Avatar;
import javafx.scene.control.Label;
import javafx.scene.Cursor;
import javafx.scene.control.ListCell;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/** One person in the results: avatar, name and the workspaces you share. Clicking it opens their profile.*/
class UserSearchCell extends ListCell<UserSearchResult> {
    private final Avatar avatar = new Avatar();
    private final Label name = new Label();
    private final Label shared = new Label();
    private final HBox content;

    UserSearchCell(Consumer<String> onOpen) {
        getStyleClass().add("user-search-cell");
        setOnMouseClicked(event -> {
            if (!isEmpty() && event.getButton() == MouseButton.PRIMARY) {
                onOpen.accept(getItem().id());
            }
        });
        name.getStyleClass().add("user-search-name");
        shared.getStyleClass().add("user-search-shared");
        shared.setWrapText(true);
        VBox text = new VBox(name, shared);
        text.getStyleClass().add("user-search-text");
        text.setMinWidth(0);
        content = new HBox(avatar, text);
        content.getStyleClass().add("user-search-cell-content");
        // Lets the list decide the width, so long workspace lists wrap instead of widening the list.
        setPrefWidth(0);
    }

    @Override
    protected void updateItem(UserSearchResult result, boolean empty) {
        super.updateItem(result, empty);
        setText(null);
        if (empty || result == null) {
            setGraphic(null);
            setCursor(Cursor.DEFAULT);
            return;
        }
        avatar.showName(result.name());
        name.setText(result.name());
        shared.setText(result.sharedWorkspaces().isEmpty()
                ? "No shared workspaces"
                : "In " + String.join(", ", result.sharedWorkspaces()));
        setCursor(Cursor.HAND);
        setGraphic(content);
    }
}
