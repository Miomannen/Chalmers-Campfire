package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import javafx.css.PseudoClass;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/** "#" in front of a public channel's name, a lock in front of a private one's, and "@" in front of
 * a direct message's. The lock is a shape in style.css, since JavaFX shows emoji poorly.*/
public class ChannelSymbol extends StackPane {
    private static final PseudoClass PRIVATE = PseudoClass.getPseudoClass("private");

    private final Label hash = new Label("#");
    private final Region lock = new Region();
    private final Label at = new Label("@");

    public ChannelSymbol() {
        getStyleClass().add("channel-symbol");
        hash.getStyleClass().add("channel-hash");
        lock.getStyleClass().add("channel-lock");
        at.getStyleClass().add("channel-hash");
        getChildren().addAll(hash, lock, at);
        show(false);
    }

    public void show(boolean isPrivate) {
        hash.setVisible(!isPrivate);
        lock.setVisible(isPrivate);
        at.setVisible(false);
        pseudoClassStateChanged(PRIVATE, isPrivate);
    }

    /** "@", for a direct message.*/
    public void showDirectMessage() {
        hash.setVisible(false);
        lock.setVisible(false);
        at.setVisible(true);
        pseudoClassStateChanged(PRIVATE, false);
    }
}
