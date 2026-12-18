package cse.chalmers.grou05.studentcommunicationapp.view.userView;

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

/** Finding other people in the app by name or email. Shown in a card on top of the app (see View).*/
public class UserSearchView extends VBox implements UserSearchDisplay {
    private static final String HINT = "Type a name or an email to find people";
    private static final String NO_RESULTS = "No one found";

    private final TextField searchField = new TextField();
    private final ObservableList<UserSearchResult> results = FXCollections.observableArrayList();
    private final ListView<UserSearchResult> resultList = new ListView<>(results);
    private final Label placeholder = new Label(HINT);
    private final Runnable onClose;
    // Do nothing until a controller sets them.
    private Consumer<String> onSearch = query -> {};
    private Consumer<String> onOpenPerson = id -> {};

    /** onClose closes the card the search is shown in, e.g. when a profile is opened.*/
    public UserSearchView(Runnable onClose) {
        this.onClose = Objects.requireNonNull(onClose);
        getStyleClass().add("user-search");

        Label title = new Label("Find people");
        title.getStyleClass().add("dialog-title");
        Label subtitle = new Label("In a workspace you find its members. In the direct messages you find everyone in the app, "
                + "and can message anyone.");
        subtitle.getStyleClass().add("dialog-subtitle");
        subtitle.setWrapText(true);
        VBox heading = new VBox(title, subtitle);
        heading.getStyleClass().add("dialog-heading");

        searchField.setPromptText("Search by name or email");
        searchField.getStyleClass().add("user-search-field");
        searchField.textProperty().addListener((observable, oldText, newText) -> onSearch.accept(newText));

        resultList.getStyleClass().add("user-search-results");
        resultList.setCellFactory(list -> new UserSearchCell(id -> onOpenPerson.accept(id)));
        resultList.setPlaceholder(placeholder);
        // The results are clicked to open a profile, never chosen.
        resultList.setFocusTraversable(false);
        resultList.setSelectionModel(null);
        ListNavigation.disableKeyboardNavigation(resultList);

        getChildren().addAll(heading, searchField, resultList);
    }

    /** Every time the search opens it starts empty. Clearing the field reports the empty search,
     * so the controller shows the hint again.*/
    public void aboutToOpen() {
        searchField.clear();
    }

    public void focusSearchField() {
        searchField.requestFocus();
    }

    @Override
    public void showResults(List<UserSearchResult> newResults) {
        placeholder.setText(NO_RESULTS);
        results.setAll(newResults);
    }

    @Override
    public void showHint() {
        placeholder.setText(HINT);
        results.clear();
    }

    @Override
    public void setOnSearch(Consumer<String> handler) {
        onSearch = handler;
    }

    @Override
    public void setOnOpenPerson(Consumer<String> handler) {
        onOpenPerson = Objects.requireNonNull(handler);
    }

    @Override
    public void close() {
        onClose.run();
    }
}
