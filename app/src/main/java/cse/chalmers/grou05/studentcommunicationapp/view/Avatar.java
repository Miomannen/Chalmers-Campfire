package cse.chalmers.grou05.studentcommunicationapp.view;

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
        getStyleClass().removeIf(styleClass -> styleClass.startsWith(COLOR_CLASS_PREFIX));
        getStyleClass().add(COLOR_CLASS_PREFIX + colorIndex(name));
    }

    private static int colorIndex(String name) {
        return name == null ? 0 : Math.floorMod(name.hashCode(), COLOR_COUNT);
    }
}
