package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.stage.PopupWindow;

/**
 * A workspace's full name in a small bubble next to its icon, like in Discord.
 * A Tooltip that is shown and placed by hand, since a normal tooltip waits a second
 * and appears under the mouse. Looks are in style.css (.workspace-name-bubble).
 */
class NameBubble {
    // Space between the edge the bubble is placed beside and the bubble.
    private static final double GAP = 4;

    private final Tooltip tooltip = new Tooltip();

    NameBubble() {
        tooltip.getStyleClass().add("workspace-name-bubble");
        // The small arrow pointing at the icon.
        Region arrow = new Region();
        arrow.getStyleClass().add("workspace-name-bubble-arrow");
        tooltip.setGraphic(arrow);
        tooltip.setAnchorLocation(PopupWindow.AnchorLocation.CONTENT_TOP_LEFT);
    }

    void setText(String text) {
        tooltip.setText(text);
    }

    // Shows the bubble just right of edge, centered vertically on target.
    // Placing it outside edge means it never ends up under the mouse and takes the hover away.
    void showBeside(Node edge, Node target) {
        Bounds edgeOnScreen = edge.localToScreen(edge.getBoundsInLocal());
        Bounds targetOnScreen = target.localToScreen(target.getBoundsInLocal());
        if (edgeOnScreen == null || targetOnScreen == null) {
            return;
        }
        double centerY = targetOnScreen.getCenterY();
        tooltip.show(target, edgeOnScreen.getMaxX() + GAP, centerY);
        // The bubble's height is only known once it's shown.
        tooltip.setAnchorY(centerY - tooltip.getSkin().getNode().getLayoutBounds().getHeight() / 2);
    }

    // Only when shown: hiding a window that isn't showing still has to run on the JavaFX thread.
    void hide() {
        if (tooltip.isShowing()) {
            tooltip.hide();
        }
    }
}
