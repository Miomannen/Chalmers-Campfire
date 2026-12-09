package cse.chalmers.grou05.studentcommunicationapp.view.channelView;

import javafx.css.PseudoClass;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * The symbol in front of a channel's name: "#" for a public channel and a lock for a private one,
 * which only invited members can see. Used in the channel list and in the chat.
 * The lock is a shape in style.css (.channel-lock), since JavaFX shows emoji poorly.
 */
public class ChannelSymbol extends StackPane {
    private static final PseudoClass PRIVATE = PseudoClass.getPseudoClass("private");

    private final Label hash = new Label("#");
    private final Region lock = new Region();

    public ChannelSymbol() {
        getStyleClass().add("channel-symbol");
        hash.getStyleClass().add("channel-hash");
        lock.getStyleClass().add("channel-lock");
        getChildren().addAll(hash, lock);
        show(false);
    }

    public void show(boolean isPrivate) {
        hash.setVisible(!isPrivate);
        lock.setVisible(isPrivate);
        pseudoClassStateChanged(PRIVATE, isPrivate);
    }
}
