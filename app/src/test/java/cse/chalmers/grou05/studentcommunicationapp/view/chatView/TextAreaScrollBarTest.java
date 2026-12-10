package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.view.JavaFxTest;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// A TextArea of a fixed height next to its scroll bar, in a scene that is never shown.
public class TextAreaScrollBarTest {
    @BeforeAll
    static void startJavaFx() {
        JavaFxTest.start();
    }

    private final TextArea textArea = new TextArea();
    private final TextAreaScrollBar scrollBar = new TextAreaScrollBar(textArea);

    public TextAreaScrollBarTest() {
        textArea.setPrefRowCount(3);
        HBox.setHgrow(textArea, Priority.ALWAYS);
        new Scene(new HBox(textArea, scrollBar), 300, 100);
    }

    @Test
    public void shortTextHasNoScrollBar() {
        textArea.setText("Hi");
        layout();

        assertFalse(scrollBar.isVisible());
    }

    @Test
    public void longTextGetsAScrollBar() {
        textArea.setText(lines(30));
        layout();

        assertTrue(scrollBar.isVisible());
        assertTrue(scrollBar.getMax() > 0);
    }

    @Test
    public void movingTheBarScrollsTheText() {
        textArea.setText(lines(30));
        layout();

        scrollBar.setValue(40);

        assertEquals(40, textArea.getScrollTop(), 0.001);
    }

    @Test
    public void scrollingTheTextMovesTheBar() {
        textArea.setText(lines(30));
        layout();

        textArea.setScrollTop(25);

        assertEquals(25, scrollBar.getValue(), 0.001);
    }

    @Test
    public void theBarGoesAwayWhenTheTextGetsShortAgain() {
        textArea.setText(lines(30));
        layout();

        textArea.setText("Hi");
        layout();

        assertFalse(scrollBar.isVisible());
    }

    private void layout() {
        for (int i = 0; i < 3; i++) {
            textArea.getScene().getRoot().applyCss();
            textArea.getScene().getRoot().layout();
        }
    }

    private static String lines(int count) {
        StringBuilder text = new StringBuilder();
        for (int i = 1; i <= count; i++) {
            text.append("Line ").append(i).append('\n');
        }
        return text.toString();
    }
}
