package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.view.Initials;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.util.function.Consumer;

// One workspace in the results: its icon, its name, and a join button or that you are already in it.
class WorkspaceSearchCell extends ListCell<WorkspaceSearchResult> {
    private final Label icon = new Label();
    private final Label name = new Label();
    private final Button joinButton = new Button("Join");
    private final Label joined = new Label("Joined");
    private final HBox content;

    WorkspaceSearchCell(Consumer<String> onJoin) {
        getStyleClass().add("workspace-search-cell");
        icon.getStyleClass().add("workspace-search-icon");
        name.getStyleClass().add("workspace-search-name");
        joinButton.getStyleClass().add("workspace-join-button");
        joined.getStyleClass().add("workspace-search-joined");
        joinButton.setOnAction(e -> {
            if (getItem() != null) {
                onJoin.accept(getItem().id());
            }
        });

        // A long name is shortened with "...", but "Join" and "Joined" never are:
        // the name may shrink to nothing, the button and label never below their full text.
        name.setMinWidth(0);
        joinButton.setMinWidth(Region.USE_PREF_SIZE);
        joined.setMinWidth(Region.USE_PREF_SIZE);

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        content = new HBox(icon, name, space);
        content.getStyleClass().add("workspace-search-cell-content");
        // Lets the list decide the width, so a long name doesn't widen the list.
        setPrefWidth(0);
    }

    @Override
    protected void updateItem(WorkspaceSearchResult result, boolean empty) {
        super.updateItem(result, empty);
        setText(null);
        if (empty || result == null) {
            setGraphic(null);
            return;
        }
        icon.setText(Initials.forWorkspace(result.name()));
        name.setText(result.name());
        // Members get no join button.
        content.getChildren().removeAll(joinButton, joined);
        content.getChildren().add(result.member() ? joined : joinButton);
        setGraphic(content);
    }
}
