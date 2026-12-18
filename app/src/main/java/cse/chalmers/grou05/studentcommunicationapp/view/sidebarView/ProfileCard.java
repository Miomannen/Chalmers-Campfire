package cse.chalmers.grou05.studentcommunicationapp.view.sidebarView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileListener;
import cse.chalmers.grou05.studentcommunicationapp.view.Avatar;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** The card at the bottom of the sidebar with who you are in the open workspace, or your account's own name
 * in the direct messages before one is chosen. Opens the profile settings.*/
class ProfileCard extends Button {
    private final Avatar avatar = new Avatar();
    private final Label name = new Label();
    /** The profile's first title, e.g. "Treasurer". Hidden when the profile has none.*/
    private final Label subtitle = new Label();
    /** A method reference, so the same listener can be removed again.*/
    private final ProfileListener refresher = this::refresh;
    /** Followed, so a saved name or title shows up right away. Null while only a name is shown.*/
    private Profile shown;

    ProfileCard() {
        getStyleClass().add("profile-card");
        name.getStyleClass().add("profile-card-name");
        subtitle.getStyleClass().add("profile-card-subtitle");
        // A pencil, drawn in style.css (.edit-icon).
        Region edit = new Region();
        edit.getStyleClass().add("edit-icon");
        setAccessibleText("Edit profile");

        Region presence = new Region();
        presence.getStyleClass().add("presence-dot");
        StackPane avatarWithPresence = new StackPane(avatar, presence);
        StackPane.setAlignment(presence, Pos.BOTTOM_RIGHT);

        VBox text = new VBox(name, subtitle);
        text.getStyleClass().add("profile-card-text");
        HBox.setHgrow(text, Priority.ALWAYS);
        text.setMinWidth(0);

        HBox content = new HBox(avatarWithPresence, text, edit);
        content.getStyleClass().add("profile-card-content");

        setGraphic(content);
        setMaxWidth(Double.MAX_VALUE);
    }

    /** Only a name and no titles, e.g. your account's own name, which isn't a profile in any workspace.*/
    void showName(String accountName) {
        stopFollowing();
        name.setText(accountName);
        avatar.showName(accountName);
        subtitle.setText("");
        subtitle.setVisible(false);
        subtitle.setManaged(false);
    }

    void showProfile(Profile profile) {
        stopFollowing();
        shown = profile;
        profile.addListener(refresher);
        refresh();
    }

    private void refresh() {
        name.setText(shown.getName());
        avatar.showName(shown.getName());
        String firstTitle = shown.getTitles().isEmpty() ? "" : shown.getTitles().getFirst();
        subtitle.setText(firstTitle);
        subtitle.setVisible(!firstTitle.isEmpty());
        subtitle.setManaged(!firstTitle.isEmpty());
    }

    // Otherwise the old profile would keep updating the card.
    private void stopFollowing() {
        if (shown != null) {
            shown.removeListener(refresher);
            shown = null;
        }
    }
}
