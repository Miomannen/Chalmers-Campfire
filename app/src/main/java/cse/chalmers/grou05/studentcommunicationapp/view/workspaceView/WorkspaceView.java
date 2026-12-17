package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.Confirmation;
import cse.chalmers.grou05.studentcommunicationapp.view.ListNavigation;
import cse.chalmers.grou05.studentcommunicationapp.view.Listeners;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** The rail of workspace icons on the far left.*/
public class WorkspaceView extends VBox
        implements HasWorkspaceViewListeners, WorkspaceListDisplay, WorkspaceSelectDisplay, WorkspaceLeaveDisplay {
    private final ObservableList<Workspace> workspaces = FXCollections.observableArrayList();
    private final Listeners<WorkspaceViewListener> listeners = new Listeners<>();
    private final ListView<Workspace> listView = new ListView<>(workspaces);
    // Below the workspaces: opens the search for workspaces to join.
    private final Button findWorkspacesButton = new Button("+");

    private final Confirmation confirmation;
    /** Whether "Leave workspace" can be chosen in the icons' menu. Set by a controller.*/
    private final BooleanProperty leaveEnabled = new SimpleBooleanProperty(true);

    /** Does nothing until a controller registers a real handler*/
    private BiConsumer<Workspace, Integer> onMoveWorkspace = (workspace, index) -> {};
    /** Does nothing until a controller registers a real handler*/
    private Consumer<Workspace> onLeave = workspace -> {};
    /** Reordering the list makes the selection jump around, which isn't a choice by the user.*/
    private boolean isUpdatingList = false;

    /**
     * @param modelWorkspaces the workspaces shown first
     * @param confirmation asks the user before a workspace is left
     */
    public WorkspaceView(List<Workspace> modelWorkspaces, Confirmation confirmation) {
        this.confirmation = Objects.requireNonNull(confirmation);
        workspaces.addAll(modelWorkspaces);
        listView.setCellFactory(list -> new WorkspaceCell(
                (workspace, index) -> onMoveWorkspace.accept(workspace, index),
                workspace -> onLeave.accept(workspace),
                leaveEnabled));
        new DragAutoScroller(listView);
        ListNavigation.disableKeyboardNavigation(listView);
        listView.setPlaceholder(new Label("None"));
        VBox.setVgrow(listView, Priority.ALWAYS);
        getStyleClass().add("workspace-rail");
        this.setMaxHeight(Double.MAX_VALUE);
        findWorkspacesButton.getStyleClass().add("find-workspaces-button");
        findWorkspacesButton.setTooltip(new Tooltip("Find workspaces"));
        // No title: the icons show their full name on hover.
        this.getChildren().addAll(listView, findWorkspacesButton);

        listView.getSelectionModel().selectedItemProperty().addListener((observable, oldWorkspace, newWorkspace) -> {
            if (!isUpdatingList) {
                updateListeners(newWorkspace);
            }
        });
        listView.getSelectionModel().select(0);
    }

    @Override
    public void addListener(WorkspaceViewListener listener) {
        listeners.add(listener);
        listener.updateWorkspaceChoice(listView.getSelectionModel().getSelectedItem());
    }

    @Override
    public void removeListener(WorkspaceViewListener listener) {
        listeners.remove(listener);
    }

    @Override
    public void setOnMoveWorkspace(BiConsumer<Workspace, Integer> handler) {
        this.onMoveWorkspace = Objects.requireNonNull(handler);
    }

    @Override
    public void showWorkspaces(List<Workspace> newWorkspaces) {
        Workspace selected = listView.getSelectionModel().getSelectedItem();
        isUpdatingList = true;
        try {
            listView.getSelectionModel().clearSelection();
            workspaces.setAll(newWorkspaces);
            if (newWorkspaces.contains(selected)) {
                listView.getSelectionModel().select(selected);
            }
        } finally {
            isUpdatingList = false;
        }
    }

    /** Runs the handler when the button for finding workspaces is clicked. */
    public void setOnFindWorkspaces(Runnable handler) {
        findWorkspacesButton.setOnAction(e -> handler.run());
    }

    @Override
    public void setOnLeave(Consumer<Workspace> handler) {
        this.onLeave = Objects.requireNonNull(handler);
    }

    @Override
    public void setLeaveEnabled(boolean enabled) {
        leaveEnabled.set(enabled);
    }

    @Override
    public void confirmLeave(String workspaceName, Runnable onConfirm) {
        confirmation.ask(new Label("Leave " + workspaceName + "?"),
                "Its channels disappear from your list. You can join it again later.",
                "Leave",
                onConfirm);
    }

    @Override
    public void selectWorkspace(Workspace workspace) {
        listView.getSelectionModel().select(workspace);
        listView.scrollTo(workspace);
    }

    public void selectRelative(int steps) {
        ListNavigation.selectRelative(listView, steps);
    }

    private void updateListeners(Workspace workspace) {
        listeners.forEach(listener -> listener.updateWorkspaceChoice(workspace));
    }
}
