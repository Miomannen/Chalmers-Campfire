package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.geometry.Orientation;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Region;

/**
 * A scroll bar for a TextArea that can be placed anywhere, here at the far right of the message box.
 * It only changes whether it's visible, never its size, so showing it can't make the text wrap
 * differently (which would hide it again, and so on).
 */
class TextAreaScrollBar extends ScrollBar {
    private final TextArea textArea;
    // Made by the TextArea's skin.
    private ScrollPane scrollPane;
    private Region content;

    TextAreaScrollBar(TextArea textArea) {
        this.textArea = textArea;
        getStyleClass().add("text-area-scroll-bar");
        setOrientation(Orientation.VERTICAL);
        // As tall as the box it lies on, but it never makes the box taller.
        setMinHeight(0);
        setPrefHeight(0);
        setMaxHeight(Double.MAX_VALUE);
        valueProperty().bindBidirectional(textArea.scrollTopProperty());
        textArea.skinProperty().addListener(observable -> findParts());
        findParts();
        update();
    }

    private void findParts() {
        if (textArea.lookup(".scroll-pane") instanceof ScrollPane pane && pane != scrollPane) {
            scrollPane = pane;
            scrollPane.viewportBoundsProperty().addListener(observable -> update());
            // Not looked up: the text isn't in the scene graph until the ScrollPane has its own skin.
            if (scrollPane.getContent() instanceof Region region) {
                content = region;
                content.heightProperty().addListener(observable -> update());
            }
        }
        update();
    }

    private void update() {
        double visible = scrollPane == null ? 0 : scrollPane.getViewportBounds().getHeight();
        double total = content == null ? 0 : content.getHeight();
        double hidden = total - visible;
        // Less than half a line hidden is just rounding while the box grows.
        boolean needed = visible > 0 && hidden > textArea.getFont().getSize() / 2;
        setVisible(needed);
        if (needed) {
            setMax(hidden);
            setVisibleAmount(hidden * visible / total);
            setUnitIncrement(textArea.getFont().getSize() * 1.5);
            setBlockIncrement(visible);
        }
    }
}
