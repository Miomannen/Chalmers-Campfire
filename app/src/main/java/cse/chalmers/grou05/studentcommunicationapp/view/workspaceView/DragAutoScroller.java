package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import javafx.animation.AnimationTimer;
import javafx.scene.control.ListView;
import javafx.scene.control.skin.VirtualFlow;
import javafx.scene.input.DragEvent;

/** Scrolls a list while something from it is dragged close to its top or bottom edge.*/
class DragAutoScroller {
    private static final double EDGE_SIZE = 40;
    private static final double MAX_PIXELS_PER_SECOND = 400;

    private final ListView<?> listView;
    /** Negative scrolls up, positive scrolls down.*/
    private double pixelsPerSecond = 0;
    private long lastFrame = 0;

    /** A timer, so the list keeps scrolling even when the mouse is held still.*/
    private final AnimationTimer timer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            if (lastFrame != 0) {
                scroll(pixelsPerSecond * (now - lastFrame) / 1_000_000_000.0);
            }
            lastFrame = now;
        }
    };

    DragAutoScroller(ListView<?> listView) {
        this.listView = listView;

        // Filters, since the cells consume the events.
        listView.addEventFilter(DragEvent.DRAG_OVER, this::updateSpeed);
        listView.addEventFilter(DragEvent.DRAG_DROPPED, e -> stop());
        listView.addEventFilter(DragEvent.DRAG_DONE, e -> stop());
        listView.setOnDragExited(e -> stop());
    }

    private void updateSpeed(DragEvent event) {
        pixelsPerSecond = isFromThisList(event) ? speedAt(event.getY()) : 0;
        if (pixelsPerSecond == 0) {
            stop();
        } else {
            timer.start();
        }
    }

    /** The closer to the edge, the faster it scrolls.*/
    private double speedAt(double y) {
        double distanceToBottom = listView.getHeight() - y;
        if (y < EDGE_SIZE) {
            return -MAX_PIXELS_PER_SECOND * (1 - y / EDGE_SIZE);
        }
        if (distanceToBottom < EDGE_SIZE) {
            return MAX_PIXELS_PER_SECOND * (1 - distanceToBottom / EDGE_SIZE);
        }
        return 0;
    }

    private boolean isFromThisList(DragEvent event) {
        return event.getGestureSource() instanceof WorkspaceCell source && source.getListView() == listView;
    }

    private void scroll(double pixels) {
        if (listView.lookup(".virtual-flow") instanceof VirtualFlow<?> flow) {
            flow.scrollPixels(pixels);
        }
    }

    private void stop() {
        timer.stop();
        pixelsPerSecond = 0;
        lastFrame = 0;
    }
}
