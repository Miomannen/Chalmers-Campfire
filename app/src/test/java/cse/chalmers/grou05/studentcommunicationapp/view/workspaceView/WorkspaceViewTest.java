package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// In a scene but never shown: the scene gives the list the skin that handles its keys.
public class WorkspaceViewTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final Workspace a = new Workspace("a", "A");
    private final Workspace b = new Workspace("b", "B");
    private final Workspace c = new Workspace("c", "C");
    private final List<String> asked = new ArrayList<>();
    private Runnable confirm;
    // Remembers the question instead of showing it, so a test can confirm it.
    private final WorkspaceView view = new WorkspaceView(List.of(a, b, c), (title, text, confirmText, onConfirm) -> {
        asked.add(((Label) title).getText());
        confirm = onConfirm;
    });
    private final List<Workspace> left = new ArrayList<>();
    private Workspace chosen;

    public WorkspaceViewTest() {
        new Scene(view);
        view.applyCss();
        view.addListener(workspace -> chosen = workspace);
        view.setOnLeave(left::add);
    }

    @Test
    public void selectingAWorkspaceTellsTheListeners() {
        view.selectWorkspace(c);

        assertSame(c, chosen);
    }

    @Test
    public void nextWorkspaceIsTheOneBelow() {
        view.selectRelative(1);

        assertSame(b, chosen);
    }

    @Test
    public void afterTheLastComesTheFirst() {
        view.selectRelative(1);
        view.selectRelative(1);
        view.selectRelative(1);

        assertSame(a, chosen);
    }

    @Test
    public void beforeTheFirstComesTheLast() {
        view.selectRelative(-1);

        assertSame(c, chosen);
    }

    @Test
    public void arrowKeysDoNotChangeWorkspace() {
        pressOnList(KeyCode.DOWN);
        pressOnList(KeyCode.END);

        assertSame(a, chosen);
    }

    @Test
    public void anEmptyListDoesNothing() {
        WorkspaceView empty = new WorkspaceView(List.of(), (title, text, confirmText, onConfirm) -> {});

        assertDoesNotThrow(() -> empty.selectRelative(1));
    }

    // --- leaving ---

    @Test
    public void leaveInTheMenuReportsTheWorkspace() {
        leaveItem(1).fire();

        assertEquals(List.of(b), left);
    }

    @Test
    public void leaveCanBeTurnedOff() {
        view.setLeaveEnabled(false);
        assertTrue(leaveItem(0).isDisable());

        view.setLeaveEnabled(true);
        assertFalse(leaveItem(0).isDisable());
    }

    @Test
    public void confirmingNamesTheWorkspaceAndOnlyLeavesWhenConfirmed() {
        List<String> done = new ArrayList<>();

        view.confirmLeave("TDA367", () -> done.add("left"));

        assertEquals(List.of("Leave TDA367?"), asked);
        assertTrue(done.isEmpty());
        confirm.run();
        assertEquals(List.of("left"), done);
    }

    // The menu item of the workspace icon at the given row.
    // The view is given a size, otherwise the list has no room for any cells.
    private MenuItem leaveItem(int row) {
        view.resize(72, 400);
        view.layout();
        ListCell<?> cell = view.lookupAll(".workspace-cell").stream()
                .map(node -> (ListCell<?>) node)
                .filter(c -> c.getIndex() == row && !c.isEmpty())
                .findFirst().orElseThrow();
        return cell.getContextMenu().getItems().getFirst();
    }

    private void pressOnList(KeyCode key) {
        ListView<?> list = (ListView<?>) view.lookup(".list-view");
        list.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", key, false, false, false, false));
    }

    // --- direct messages button ---

    @Test
    public void choosingTheDirectMessagesClearsTheWorkspaceWithoutTellingTheListeners() {
        view.setDirectMessagesSelected(true);

        assertNull(((ListView<?>) view.lookup(".list-view")).getSelectionModel().getSelectedItem());
        // Still the first workspace: nothing was chosen, so the listeners weren't told.
        assertSame(a, chosen);
    }

    @Test
    public void aWorkspaceCanBeChosenAgainAfterTheDirectMessages() {
        view.setDirectMessagesSelected(true);

        view.selectWorkspace(a);

        assertSame(a, chosen);
    }

    @Test
    public void theDirectMessagesButtonIsReported() {
        List<String> clicked = new ArrayList<>();
        view.setOnOpenDirectMessages(() -> clicked.add("dm"));

        ((Button) view.lookup(".direct-messages-button")).fire();

        assertEquals(List.of("dm"), clicked);
    }

    // --- the pinned workspace ---

    private ListView<?> pinnedList(WorkspaceView rail) {
        return (ListView<?>) rail.lookup(".pinned-workspace-list");
    }

    private ListView<?> otherList(WorkspaceView rail) {
        return rail.lookupAll(".list-view").stream()
                .filter(node -> !node.getStyleClass().contains("pinned-workspace-list"))
                .map(node -> (ListView<?>) node)
                .findFirst().orElseThrow();
    }

    @Test
    public void thePinnedWorkspaceIsOnTopAndNotAmongTheOthers() {
        WorkspaceView rail = new WorkspaceView(List.of(a, b, c), c, (title, text, confirmText, onConfirm) -> {});
        new Scene(rail);

        assertEquals(List.of(c), pinnedList(rail).getItems());
        assertEquals(List.of(a, b), otherList(rail).getItems());
    }

    @Test
    public void choosingThePinnedWorkspaceClearsTheOthersAndTheOtherWayAround() {
        WorkspaceView rail = new WorkspaceView(List.of(a, b, c), c, (title, text, confirmText, onConfirm) -> {});
        new Scene(rail);
        List<Workspace> chosenInRail = new ArrayList<>();
        rail.addListener(chosenInRail::add);

        rail.selectWorkspace(c);
        assertNull(otherList(rail).getSelectionModel().getSelectedItem());

        rail.selectWorkspace(b);
        assertNull(pinnedList(rail).getSelectionModel().getSelectedItem());

        // a at the start, then c and b. Never null, since a cleared list isn't a choice.
        assertEquals(List.of(a, c, b), chosenInRail);
    }

    @Test
    public void showingTheWorkspacesAgainKeepsThePinnedOneApart() {
        WorkspaceView rail = new WorkspaceView(List.of(a, b, c), c, (title, text, confirmText, onConfirm) -> {});
        new Scene(rail);
        rail.selectWorkspace(c);

        rail.showWorkspaces(List.of(c, b, a));

        assertEquals(List.of(b, a), otherList(rail).getItems());
        assertEquals(c, pinnedList(rail).getSelectionModel().getSelectedItem());
    }

    @Test
    public void leavingThePinnedWorkspaceTakesItAway() {
        WorkspaceView rail = new WorkspaceView(List.of(a, b, c), c, (title, text, confirmText, onConfirm) -> {});
        new Scene(rail);

        rail.showWorkspaces(List.of(a, b));

        assertTrue(pinnedList(rail).getItems().isEmpty());
        assertFalse(pinnedList(rail).isVisible());
    }
}
