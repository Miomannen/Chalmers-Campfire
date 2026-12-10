package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Placed in a scene but never shown.
public class ModalOverlayTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final TextField behindField = new TextField();
    private final VBox behind = new VBox(behindField);
    private final VBox content = new VBox(new TextField());
    private final ModalOverlay overlay = new ModalOverlay(content, behind);

    public ModalOverlayTest() {
        new Scene(new StackPane(behind, overlay), 600, 400);
        overlay.applyCss();
    }

    @Test
    public void startsClosed() {
        assertFalse(overlay.isOpen());
        assertFalse(overlay.isVisible());
    }

    @Test
    public void openingShowsItAndBlocksWhatIsBehind() {
        overlay.open();

        assertTrue(overlay.isOpen());
        assertTrue(behind.isDisabled());
    }

    @Test
    public void escapeClosesIt() {
        overlay.open();

        content.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false));

        assertFalse(overlay.isOpen());
        assertFalse(behind.isDisabled());
    }

    @Test
    public void clickingTheBackdropClosesIt() {
        overlay.open();

        click(overlay.lookup(".modal-backdrop"));

        assertFalse(overlay.isOpen());
    }

    @Test
    public void clickingTheCardDoesNotCloseIt() {
        overlay.open();

        click(content);

        assertTrue(overlay.isOpen());
    }

    @Test
    public void theCloseButtonClosesIt() {
        overlay.open();

        ((Button) overlay.lookup(".modal-close")).fire();

        assertFalse(overlay.isOpen());
    }

    @Test
    public void closingGivesTheFocusBack() {
        behindField.requestFocus();
        overlay.open();

        overlay.close();

        assertSame(behindField, overlay.getScene().getFocusOwner());
    }

    private static void click(javafx.scene.Node node) {
        node.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, 1, 1, 1, 1, MouseButton.PRIMARY, 1,
                false, false, false, false, true, false, false, true, false, true, null));
    }
}
