package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.scene.control.Label;

/**
 * A rounded square with someone's initials, in a color picked from their name.
 * The same name always gets the same color, so people are easy to tell apart in a chat.
 * Sizes and colors are in style.css (.avatar and .avatar-color-0 to -7).
 */
public class Avatar extends Label {
    // As many as there are .avatar-color-N classes in style.css.
    private static final int COLOR_COUNT = 8;
    private static final String COLOR_CLASS_PREFIX = "avatar-color-";

    public Avatar() {
        getStyleClass().add("avatar");
    }

    public void showName(String name) {
        setText(Initials.of(name));
        getStyleClass().removeIf(styleClass -> styleClass.startsWith(COLOR_CLASS_PREFIX));
        getStyleClass().add(COLOR_CLASS_PREFIX + colorIndex(name));
    }

    private static int colorIndex(String name) {
        return name == null ? 0 : Math.floorMod(name.hashCode(), COLOR_COUNT);
    }
}
