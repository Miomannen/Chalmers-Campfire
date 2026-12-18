package cse.chalmers.grou05.studentcommunicationapp.view.directMessageView;

import cse.chalmers.grou05.studentcommunicationapp.view.ListNavigation;
import cse.chalmers.grou05.studentcommunicationapp.view.SilentChanges;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Everyone you have direct messages with, in any workspace, each once, like in Discord.
 * Shown in the sidebar instead of the channels while the direct messages button in the rail is chosen.
 */
public class DirectMessageListView extends VBox implements DirectMessageListDisplay {
    private final ObservableList<DirectMessageRow> people = FXCollections.observableArrayList();
    private final ListView<DirectMessageRow> list = new ListView<>(people);
    /** Selection changes the view makes itself, which the listeners ignore.*/
    private final SilentChanges silently = new SilentChanges();
    /** Does nothing until a controller sets it.*/
    private Consumer<String> onOpen = id -> {};

    public DirectMessageListView() {
        getStyleClass().add("direct-message-view");
        Label title = new Label("People");
        title.getStyleClass().add("section-heading");

        list.getStyleClass().add("direct-message-list");
        list.setCellFactory(listView -> new DirectMessageCell());
        Label placeholder = new Label("No direct messages yet. Click Message on someone's profile to start one.");
        placeholder.setWrapText(true);
        list.setPlaceholder(placeholder);
        ListNavigation.disableKeyboardNavigation(list);
        VBox.setVgrow(list, Priority.ALWAYS);
        setMaxHeight(Double.MAX_VALUE);

        list.getSelectionModel().selectedItemProperty().addListener((observable, oldRow, newRow) -> {
            if (!silently.isActive() && newRow != null) {
                onOpen.accept(newRow.id());
            }
        });
        getChildren().addAll(title, list);
    }

    @Override
    public void showDirectMessages(List<DirectMessageRow> newPeople, String selectedId) {
        silently.run(() -> {
            people.setAll(newPeople);
            newPeople.stream()
                    .filter(row -> row.id().equals(selectedId))
                    .findFirst()
                    .ifPresentOrElse(row -> list.getSelectionModel().select(row),
                            () -> list.getSelectionModel().clearSelection());
        });
    }

    /** Chooses the person the steps below (or above, if negative), going around at the ends, like the channels.
     * With nobody chosen yet, down chooses the first person and up the last.*/
    public void selectRelative(int steps) {
        if (people.isEmpty() || steps == 0) {
            return;
        }
        if (list.getSelectionModel().isEmpty()) {
            list.getSelectionModel().select(steps > 0 ? 0 : people.size() - 1);
            return;
        }
        ListNavigation.selectRelative(list, steps);
    }

    @Override
    public void setOnOpenDirectMessage(Consumer<String> handler) {
        onOpen = Objects.requireNonNull(handler);
    }
}
