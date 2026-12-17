package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.view.ListNavigation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Finding workspaces and joining them. Shown in a card on top of the app (see View).
 * An empty search shows every workspace, so there is something to browse.
 */
public class WorkspaceSearchView extends VBox implements WorkspaceSearchDisplay {
    private static final String NO_RESULTS = "No workspaces found";

    private final TextField searchField = new TextField();
    private final ObservableList<WorkspaceSearchResult> results = FXCollections.observableArrayList();
    private final ListView<WorkspaceSearchResult> resultList = new ListView<>(results);
    private final Runnable onClose;
    // Do nothing until a controller sets them.
    private Consumer<String> onSearch = query -> {};
    private Consumer<String> onJoin = id -> {};

    /**
     * @param onClose closes the card the search is shown in
     */
    public WorkspaceSearchView(Runnable onClose) {
        this.onClose = Objects.requireNonNull(onClose);
        getStyleClass().add("workspace-search");

        Label title = new Label("Find workspaces");
        title.getStyleClass().add("dialog-title");
        Label subtitle = new Label("Join courses and groups you are not in yet.");
        subtitle.getStyleClass().add("dialog-subtitle");
        subtitle.setWrapText(true);
        VBox heading = new VBox(title, subtitle);
        heading.getStyleClass().add("dialog-heading");

        searchField.setPromptText("Search by name");
        searchField.getStyleClass().add("workspace-search-field");
        searchField.textProperty().addListener((observable, oldText, newText) -> onSearch.accept(newText));

        resultList.getStyleClass().add("workspace-search-results");
        resultList.setCellFactory(list -> new WorkspaceSearchCell(id -> onJoin.accept(id)));
        resultList.setPlaceholder(new Label(NO_RESULTS));
        // The results are only shown, a workspace is joined with its button.
        resultList.setFocusTraversable(false);
        resultList.setSelectionModel(null);
        ListNavigation.disableKeyboardNavigation(resultList);

        getChildren().addAll(heading, searchField, resultList);
    }

    /**
     * Every time the search opens it starts empty. The empty search is always reported,
     * so the controller shows every workspace, also if the field already was empty.
     */
    public void aboutToOpen() {
        searchField.clear();
        onSearch.accept("");
    }

    public void focusSearchField() {
        searchField.requestFocus();
    }

    @Override
    public void showResults(List<WorkspaceSearchResult> newResults) {
        results.setAll(newResults);
    }

    @Override
    public void setOnSearch(Consumer<String> handler) {
        onSearch = Objects.requireNonNull(handler);
    }

    @Override
    public void setOnJoin(Consumer<String> handler) {
        onJoin = Objects.requireNonNull(handler);
    }

    @Override
    public void close() {
        onClose.run();
    }
}
