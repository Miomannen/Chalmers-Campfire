package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.Node;
import javafx.scene.control.Label;

/** The avatar is the icon showing initials of the user, as well as a color picked from their name,
 * so the same person always gets the same color.*/
public class Avatar extends Label {
    // As many as there are .avatar-color-N classes in style.css.
    private static final int COLOR_COUNT = 8;
    private static final String COLOR_CLASS_PREFIX = "avatar-color-";

    public Avatar() {
        getStyleClass().add("avatar");
    }

    public void showName(String name) {
        setText(Initials.of(name));
        applyColor(this, name);
    }

    /**
     * Gives the node the color picked for the name, replacing any color it had, so that other parts,
     * e.g. the banner in the profile panel, can have the same color as the person's avatar.
     */
    public static void applyColor(Node node, String name) {
        int index = name == null ? 0 : Math.floorMod(name.hashCode(), COLOR_COUNT);
        node.getStyleClass().removeIf(styleClass -> styleClass.startsWith(COLOR_CLASS_PREFIX));
        node.getStyleClass().add(COLOR_CLASS_PREFIX + index);
    }
}
