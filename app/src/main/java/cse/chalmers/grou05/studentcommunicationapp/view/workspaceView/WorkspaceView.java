package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.view.Confirmation;
import cse.chalmers.grou05.studentcommunicationapp.view.ListNavigation;
import cse.chalmers.grou05.studentcommunicationapp.view.Listeners;
import cse.chalmers.grou05.studentcommunicationapp.view.SilentChanges;
import cse.chalmers.grou05.studentcommunicationapp.view.directMessageView.DirectMessageButtonDisplay;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** The rail of workspace icons on the far left. At the top the direct messages and a pinned workspace,
 * e.g. your student section's, then a line and the other workspaces, which can be dragged into another order.
 * Only one workspace, or the direct messages, is selected at a time.*/
public class WorkspaceView extends VBox
        implements HasWorkspaceViewListeners, WorkspaceListDisplay, WorkspaceSelectDisplay, WorkspaceLeaveDisplay,
        DirectMessageButtonDisplay {
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
    private final ObservableList<Workspace> workspaces = FXCollections.observableArrayList();
    private final Listeners<WorkspaceViewListener> listeners = new Listeners<>();
    private final ListView<Workspace> listView = new ListView<>(workspaces);
    /** Holds only the pinned workspace, so it looks like the others but can't be dragged among them.*/
    private final ObservableList<Workspace> pinnedItems = FXCollections.observableArrayList();
    private final ListView<Workspace> pinnedList = new ListView<>(pinnedItems);
    /** Each icon's row is this high: the 46px icon and 4px above and below.*/
    private static final double ROW_HEIGHT = 54;
    private Workspace pinned;
    /** At the top, above the workspaces: everyone you have direct messages with, like in Discord.*/
    private final Button directMessagesButton = new Button();
    // Below the workspaces: opens the search for workspaces to join.
    private final Button findWorkspacesButton = new Button("+");

    private final Confirmation confirmation;
    /** Whether "Leave workspace" can be chosen in the icons' menu. Set by a controller.*/
    private final BooleanProperty leaveEnabled = new SimpleBooleanProperty(true);

    /** Does nothing until a controller registers a real handler*/
    private BiConsumer<Workspace, Integer> onMoveWorkspace = (workspace, index) -> {};
    /** Does nothing until a controller registers a real handler*/
    private Consumer<Workspace> onLeave = workspace -> {};
    /** Selection changes the view makes itself, e.g. while reordering, which the listeners ignore.*/
    private final SilentChanges silently = new SilentChanges();

    /**
     * @param modelWorkspaces the workspaces shown first
     * @param confirmation asks the user before a workspace is left
     */
    public WorkspaceView(List<Workspace> modelWorkspaces, Confirmation confirmation) {
        this(modelWorkspaces, null, confirmation);
    }

    /**
     * @param modelWorkspaces the workspaces shown first, the pinned one included or not
     * @param pinnedWorkspace shown at the top, under the direct messages, or null for none
     * @param confirmation asks the user before a workspace is left
     */
    public WorkspaceView(List<Workspace> modelWorkspaces, Workspace pinnedWorkspace, Confirmation confirmation) {
        this.confirmation = Objects.requireNonNull(confirmation);
        this.pinned = pinnedWorkspace;
        workspaces.addAll(withoutPinned(modelWorkspaces));
        listView.setCellFactory(list -> new WorkspaceCell(
                (workspace, index) -> {
                    // The pinned workspace stays at the top, even if it is dropped among the others.
                    if (!workspace.equals(pinned)) {
                        onMoveWorkspace.accept(workspace, index);
                    }
                },
                workspace -> onLeave.accept(workspace),
                leaveEnabled));
        setUpPinned();
        new DragAutoScroller(listView);
        ListNavigation.disableKeyboardNavigation(listView);
        listView.setPlaceholder(new Label("None"));
        VBox.setVgrow(listView, Priority.ALWAYS);
        getStyleClass().add("workspace-rail");
        this.setMaxHeight(Double.MAX_VALUE);
        // Two speech bubbles, drawn in style.css.
        Region bubbles = new Region();
        bubbles.getStyleClass().add("direct-messages-icon");
        directMessagesButton.setGraphic(bubbles);
        directMessagesButton.getStyleClass().add("direct-messages-button");
        directMessagesButton.setTooltip(new Tooltip("Direct messages"));
        Region separator = new Region();
        separator.getStyleClass().add("rail-separator");

        findWorkspacesButton.getStyleClass().add("find-workspaces-button");
        findWorkspacesButton.setTooltip(new Tooltip("Find workspaces"));
        // No title: the icons show their full name on hover.
        this.getChildren().addAll(directMessagesButton, pinnedList, separator, listView, findWorkspacesButton);

        listView.getSelectionModel().selectedItemProperty().addListener((observable, oldWorkspace, newWorkspace) -> {
            if (silently.isActive()) {
                return;
            }
            if (newWorkspace != null) {
                clearSilently(pinnedList);
            }
            updateListeners(newWorkspace);
        });
        listView.getSelectionModel().select(0);
    }

    private void setUpPinned() {
        pinnedList.getStyleClass().add("pinned-workspace-list");
        pinnedList.setCellFactory(list -> new WorkspaceCell((workspace, index) -> {}, workspace -> onLeave.accept(workspace), leaveEnabled));
        ListNavigation.disableKeyboardNavigation(pinnedList);
        pinnedList.setFixedCellSize(ROW_HEIGHT);
        pinnedList.setMinHeight(ROW_HEIGHT);
        pinnedList.setPrefHeight(ROW_HEIGHT);
        pinnedList.setMaxHeight(ROW_HEIGHT);
        if (pinned != null) {
            pinnedItems.add(pinned);
        }
        showPinned(pinned != null);
        pinnedList.getSelectionModel().selectedItemProperty().addListener((observable, oldWorkspace, newWorkspace) -> {
            if (silently.isActive() || newWorkspace == null) {
                return;
            }
            clearSilently(listView);
            updateListeners(newWorkspace);
        });
    }

    /** managed=false while nothing is pinned, so it takes no space.*/
    private void showPinned(boolean shown) {
        pinnedList.setVisible(shown);
        pinnedList.setManaged(shown);
    }

    private List<Workspace> withoutPinned(List<Workspace> all) {
        return all.stream().filter(workspace -> !workspace.equals(pinned)).toList();
    }

    /** Clears a list's selection without telling the listeners, since nothing was chosen in it.*/
    private void clearSilently(ListView<Workspace> list) {
        silently.run(() -> {
            list.getSelectionModel().clearSelection();
        });
    }

    private Workspace selected() {
        Workspace selectedPinned = pinnedList.getSelectionModel().getSelectedItem();
        return selectedPinned != null ? selectedPinned : listView.getSelectionModel().getSelectedItem();
    }

    @Override
    public void addListener(WorkspaceViewListener listener) {
        listeners.add(listener);
        listener.updateWorkspaceChoice(selected());
    }

    @Override
    public void removeListener(WorkspaceViewListener listener) {
        listeners.remove(listener);
    }

    @Override
    public void setOnMoveWorkspace(BiConsumer<Workspace, Integer> handler) {
        this.onMoveWorkspace = Objects.requireNonNull(handler);
    }

    /** NOTE: the pinned workspace is the one given when the rail was made. It is only taken away if it was left.*/
    @Override
    public void showWorkspaces(List<Workspace> newWorkspaces) {
        Workspace selected = selected();
        silently.run(() -> {
            if (pinned != null && !newWorkspaces.contains(pinned)) {
                pinned = null;
                pinnedItems.clear();
                showPinned(false);
            }
            listView.getSelectionModel().clearSelection();
            workspaces.setAll(withoutPinned(newWorkspaces));
            if (selected != null && selected.equals(pinned)) {
                pinnedList.getSelectionModel().select(selected);
            } else if (newWorkspaces.contains(selected)) {
                listView.getSelectionModel().select(selected);
            }
        });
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
    public void setOnOpenDirectMessages(Runnable handler) {
        directMessagesButton.setOnAction(event -> handler.run());
    }

    @Override
    public void setDirectMessagesSelected(boolean selected) {
        directMessagesButton.pseudoClassStateChanged(SELECTED, selected);
        if (selected) {
            // No workspace is open meanwhile. Not told to the listeners, nothing was chosen.
            clearSilently(listView);
            clearSilently(pinnedList);
        }
    }

    @Override
    public void selectWorkspace(Workspace workspace) {
        if (workspace != null && workspace.equals(pinned)) {
            pinnedList.getSelectionModel().select(workspace);
            return;
        }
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
