package cse.chalmers.grou05.studentcommunicationapp.view.userView;

import cse.chalmers.grou05.studentcommunicationapp.view.Avatar;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** One person in the results: avatar, name and the workspaces you share.*/
class UserSearchCell extends ListCell<UserSearchResult> {
    private final Avatar avatar = new Avatar();
    private final Label name = new Label();
    private final Label shared = new Label();
    private final HBox content;

    UserSearchCell() {
        getStyleClass().add("user-search-cell");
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
            return;
        }
        avatar.showName(result.name());
        name.setText(result.name());
        shared.setText(result.sharedWorkspaces().isEmpty()
                ? "No shared workspaces"
                : "In " + String.join(", ", result.sharedWorkspaces()));
        setGraphic(content);
    }
}
