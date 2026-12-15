package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ConfirmDialogTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private int closed;
    private int confirmed;
    private final ConfirmDialog dialog = new ConfirmDialog(() -> closed++);

    public ConfirmDialogTest() {
        new Scene(dialog).getStylesheets().add(View.class.getResource("style.css").toExternalForm());
        dialog.show(new Label("Leave secret?"), "Text", "Leave", () -> confirmed++);
    }

    @Test
    public void confirmClosesAndRunsTheAction() {
        button(".danger").fire();

        assertEquals(1, closed);
        assertEquals(1, confirmed);
    }

    @Test
    public void cancelOnlyCloses() {
        button(".button:default").fire();

        assertEquals(1, closed);
        assertEquals(0, confirmed);
    }

    @Test
    public void confirmButtonHasTheGivenText() {
        assertEquals("Leave", button(".danger").getText());
    }

    private Button button(String selector) {
        return (Button) dialog.lookup(selector);
    }

    // The card asks for the height without a width. If that gives one line of text the dialog has to scroll.
    @Test
    public void heightWithoutWidthFitsTheWrappedText() {
        dialog.show(new Label("Leave secret?"), "A text that is long enough to wrap onto more than one line in the dialog, "
                + "so that it is taller than one line would be.", "Leave", () -> {});
        dialog.applyCss();

        assertEquals(dialog.prefHeight(dialog.prefWidth(-1)), dialog.prefHeight(-1), 0.5);
    }
}
