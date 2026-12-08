package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// The view is placed in a scene but never shown. The scene gives the list its skin,
// which is where its own keyboard handling lives.
public class WorkspaceViewTest {
    @BeforeAll
    static void startJavaFx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException alreadyStarted) {
            // Another test class has already started it, that's fine.
        }
    }

    private final Workspace a = new Workspace("a", "A");
    private final Workspace b = new Workspace("b", "B");
    private final Workspace c = new Workspace("c", "C");
    private final WorkspaceView view = new WorkspaceView(List.of(a, b, c));
    private Workspace chosen;

    public WorkspaceViewTest() {
        new Scene(view);
        view.applyCss();
        view.addListener(workspace -> chosen = workspace);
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
        WorkspaceView empty = new WorkspaceView(List.of());

        assertDoesNotThrow(() -> empty.selectRelative(1));
    }

    private void pressOnList(KeyCode key) {
        ListView<?> list = (ListView<?>) view.lookup(".list-view");
        list.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", key, false, false, false, false));
    }
}
