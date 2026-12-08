package cse.chalmers.grou05.studentcommunicationapp.view.profileView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.Avatar;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

// View for editing a Profile (display name, titles) and the Account's email.
// The real name comes from the Account and is only shown, it can't be changed.
// All edits (titles too) are only kept in the view until Save is pressed. Then everything is sent
// in one ProfileSettingsForm, and the controller and model decide what happens (see issue #23, #94).
// Looks are in style.css (.profile-settings).
public class ProfileSettingsView extends VBox implements ProfileSettingsDisplay {
    private static final String ERROR_CLASS = "status-error";
    private static final String SAVED_CLASS = "status-saved";

    private final Avatar avatar = new Avatar();

    private final Label realNameLabel = new Label();

    private final TextField displayNameField = new TextField();
    private final TextField emailField = new TextField();

    // The titles as they look in the view, not the profile's. Copied from the profile in showProfile.
    private final ObservableList<String> titles = FXCollections.observableArrayList();
    private final ListView<String> titleList = new ListView<>(titles);
    private final TextField titleField = new TextField();
    private final Button addTitleButton = new Button("Add");
    private final Button removeTitleButton = new Button("Remove selected");

    private final Button saveButton = new Button("Save");

    // Shows why the last save was rejected, or that it worked. Hidden when there is nothing to say.
    private final Label statusLabel = new Label();

    public ProfileSettingsView() {
        getStyleClass().add("profile-settings");
        realNameLabel.getStyleClass().add("read-only-value");
        displayNameField.setPromptText("Display name (shown in chats)");
        emailField.setPromptText("Email");
        titleField.setPromptText("New title, e.g. Treasurer");
        titleList.setPlaceholder(new Label("No titles yet"));
        titleList.getStyleClass().add("title-list");

        statusLabel.getStyleClass().add("status");
        statusLabel.setWrapText(true);
        clearStatus();

        addTitleButton.setOnAction(e -> addTitle());
        removeTitleButton.setOnAction(e -> removeSelectedTitle());
        saveButton.getStyleClass().add("primary");
        saveButton.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(titleField, Priority.ALWAYS);
        HBox titleRow = new HBox(titleField, addTitleButton);
        titleRow.getStyleClass().add("field-row");

        this.getChildren().addAll(
                createHeader(),
                field("Name", "From your account, the same everywhere.", realNameLabel),
                field("Display name", "What others see next to your messages here.", displayNameField),
                field("Email", "The same in every workspace.", emailField),
                field("Titles", "Shown as badges next to your name, e.g. Treasurer.", titleList, titleRow, removeTitleButton),
                statusLabel,
                saveButton
        );
    }

    private HBox createHeader() {
        Label title = new Label("Profile settings");
        title.getStyleClass().add("dialog-title");
        Label subtitle = new Label("Every workspace has its own profile. Your display name and titles are only shown in this one.");
        subtitle.getStyleClass().add("dialog-subtitle");
        subtitle.setWrapText(true);

        VBox text = new VBox(title, subtitle);
        text.getStyleClass().add("dialog-heading");
        HBox.setHgrow(text, Priority.ALWAYS);
        text.setMinWidth(0);

        HBox header = new HBox(avatar, text);
        header.getStyleClass().add("dialog-header");
        return header;
    }

    // A label above one or more controls, with a short explanation under the label.
    private VBox field(String label, String hint, Node... controls) {
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("field-label");
        Label hintNode = new Label(hint);
        hintNode.getStyleClass().add("field-hint");
        hintNode.setWrapText(true);

        VBox field = new VBox(labelNode, hintNode);
        field.getChildren().addAll(controls);
        field.getStyleClass().add("field");
        return field;
    }

    // Shows the saved state of the profile and throws away unsaved edits.
    // The profile's name is the display name in this workspace.
    @Override
    public void showProfile(Profile profile) {
        displayNameField.setText(profile.getName());
        avatar.showName(profile.getName());
        titles.setAll(profile.getTitles());
        titleField.clear();
    }

    // Shows the account-wide settings (the real name and email are the same in every workspace).
    @Override
    public void showAccount(Account account) {
        realNameLabel.setText(account.getName());
        emailField.setText(account.getEmail());
    }

    @Override
    public void showError(String message) {
        showStatus(message, ERROR_CLASS);
    }

    @Override
    public void showSaved() {
        showStatus("Saved", SAVED_CLASS);
    }

    @Override
    public void clearStatus() {
        statusLabel.setText("");
        statusLabel.setVisible(false);
        statusLabel.setManaged(false);
    }

    @Override
    public void setOnSave(Consumer<ProfileSettingsForm> handler) {
        saveButton.setOnAction(e -> {
            clearStatus();
            handler.accept(new ProfileSettingsForm(displayNameField.getText(), emailField.getText(), titles));
        });
    }

    private void showStatus(String message, String styleClass) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll(ERROR_CLASS, SAVED_CLASS);
        statusLabel.getStyleClass().add(styleClass);
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);
    }

    // Only changes the list in the view, the profile is changed when Save is pressed.
    // An empty field adds nothing, there is no title to add. Other checks (e.g. the same title twice)
    // are made by the model when saving.
    private void addTitle() {
        String newTitle = titleField.getText();
        if (!newTitle.isBlank()) {
            titles.add(newTitle);
        }
        titleField.clear();
    }

    private void removeSelectedTitle() {
        String selected = titleList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            titles.remove(selected);
        }
    }
}
