package cse.chalmers.grou05.studentcommunicationapp.view.profileView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.model.users.profile.ProfileListener;
import cse.chalmers.grou05.studentcommunicationapp.view.Avatar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * A panel to the right of the chat with someone's profile, like the profile panel in Discord:
 * a banner in the person's color, a large avatar, the name and the titles.
 * Opened by clicking someone's avatar or name in the chat. Closes with the close button or Esc.
 * Follows the shown profile, so a changed name or title shows up right away.
 */
public class ProfilePanel extends StackPane implements ProfileDisplay, ProfileMessageDisplay {
    private final Region banner = new Region();
    private final Avatar avatar = new Avatar();
    private final Label name = new Label();
    private final Label youBadge = new Label("You");
    private final FlowPane titles = new FlowPane();
    private final Label noTitles = new Label("No titles yet");
    private final Button editButton = new Button("Edit profile");
    /** Starts or opens a direct message with the shown person. Not on your own profile.*/
    private final Button messageButton = new Button("Message");
    /** Does nothing until a controller sets it.*/
    private Consumer<Profile> onMessage = profile -> {};
    // A method reference, so the same listener can be removed again.
    private final ProfileListener refresher = this::refresh;
    private Profile shown;

    /** onEditProfile opens the profile settings, from the button on your own profile. */
    public ProfilePanel(Runnable onEditProfile) {
        getStyleClass().add("profile-panel");

        banner.getStyleClass().add("profile-banner");
        StackPane avatarRing = new StackPane(avatar);
        avatarRing.getStyleClass().add("profile-panel-avatar-ring");
        avatarRing.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        avatar.getStyleClass().add("profile-panel-avatar");
        // The avatar sits on the lower edge of the banner, half on it and half below.
        StackPane top = new StackPane(banner, avatarRing);
        top.getStyleClass().add("profile-panel-top");
        StackPane.setAlignment(banner, Pos.TOP_CENTER);
        StackPane.setAlignment(avatarRing, Pos.BOTTOM_LEFT);
        StackPane.setMargin(avatarRing, new Insets(0, 0, 0, 16));

        name.getStyleClass().add("profile-panel-name");
        name.setWrapText(true);
        youBadge.getStyleClass().add("profile-panel-you");
        // The name wraps if it's long, but the badge keeps its size.
        youBadge.setMinWidth(Region.USE_PREF_SIZE);
        name.setMinWidth(0);
        HBox.setHgrow(name, Priority.SOMETIMES);
        HBox nameRow = new HBox(name, youBadge);
        nameRow.getStyleClass().add("profile-panel-name-row");

        Label titlesHeading = new Label("TITLES");
        titlesHeading.getStyleClass().add("profile-panel-heading");
        titles.getStyleClass().add("profile-panel-titles");
        noTitles.getStyleClass().add("profile-panel-empty");
        VBox card = new VBox(titlesHeading, titles, noTitles);
        card.getStyleClass().add("profile-panel-card");

        editButton.getStyleClass().add("primary");
        editButton.setMaxWidth(Double.MAX_VALUE);
        editButton.setOnAction(event -> onEditProfile.run());

        messageButton.getStyleClass().addAll("primary", "profile-panel-message");
        messageButton.setMaxWidth(Double.MAX_VALUE);
        messageButton.setOnAction(event -> {
            if (shown != null) {
                onMessage.accept(shown);
            }
        });

        VBox details = new VBox(nameRow, card, editButton, messageButton);
        details.getStyleClass().add("profile-panel-details");

        // Scrolls if someone has more titles than fit.
        ScrollPane scroll = new ScrollPane(new VBox(top, details));
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Button closeButton = new Button("×");
        closeButton.getStyleClass().add("profile-panel-close");
        closeButton.setTooltip(new Tooltip("Close (Esc)"));
        closeButton.setAccessibleText("Close profile");
        closeButton.setOnAction(event -> closeProfile());
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);

        getChildren().addAll(scroll, closeButton);
        setOpen(false);
    }

    @Override
    public void showProfile(Profile profile, boolean isOwnProfile, boolean canMessage) {
        stopFollowing();
        shown = profile;
        profile.addListener(refresher);
        youBadge.setVisible(isOwnProfile);
        youBadge.setManaged(isOwnProfile);
        editButton.setVisible(isOwnProfile);
        editButton.setManaged(isOwnProfile);
        messageButton.setVisible(canMessage);
        messageButton.setManaged(canMessage);
        refresh();
        setOpen(true);
    }

    @Override
    public void setOnMessage(Consumer<Profile> handler) {
        onMessage = Objects.requireNonNull(handler);
    }

    @Override
    public void closeProfile() {
        stopFollowing();
        setOpen(false);
    }

    public boolean isOpen() {
        return isVisible();
    }

    private void refresh() {
        name.setText(shown.getName());
        avatar.showName(shown.getName());
        Avatar.applyColor(banner, shown.getName());

        titles.getChildren().clear();
        for (String title : shown.getTitles()) {
            Label badge = new Label(title);
            badge.getStyleClass().add("title-badge");
            titles.getChildren().add(badge);
        }
        boolean hasTitles = !shown.getTitles().isEmpty();
        titles.setVisible(hasTitles);
        titles.setManaged(hasTitles);
        noTitles.setVisible(!hasTitles);
        noTitles.setManaged(!hasTitles);
    }

    // Otherwise the profile would keep the panel alive and refresh it after it's closed.
    private void stopFollowing() {
        if (shown != null) {
            shown.removeListener(refresher);
            shown = null;
        }
    }

    // A closed panel takes no space, so the chat gets the whole width.
    private void setOpen(boolean open) {
        setVisible(open);
        setManaged(open);
    }

    // For the tests.
    Profile shownProfile() {
        return shown;
    }
}
