package cse.chalmers.grou05.studentcommunicationapp.view.profileView;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

// Barebones view for editing a Profile (display name, titles) and the Account's email.
// The real name comes from the Account and is only shown, it can't be changed.
// All edits (titles too) are only kept in the view until Save is pressed. Then everything is sent
// in one ProfileSettingsForm, and the controller and model decide what happens (see issue #23, #94).
public class ProfileSettingsView extends VBox implements ProfileSettingsDisplay {
    private static final String ERROR_STYLE = "-fx-text-fill: #d93025;";
    private static final String SAVED_STYLE = "-fx-text-fill: #188038;";

    private final Label title = new Label("Profile settings");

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
        realNameLabel.setStyle("-fx-text-fill: gray;");
        displayNameField.setPromptText("Display name (shown in chats)");
        emailField.setPromptText("Email");
        titleField.setPromptText("New title");

        statusLabel.setWrapText(true);
        clearStatus();

        addTitleButton.setOnAction(e -> addTitle());
        removeTitleButton.setOnAction(e -> removeSelectedTitle());

        HBox titleRow = new HBox(5, titleField, addTitleButton);

        this.setSpacing(5);
        this.setPadding(new Insets(5));
        this.getChildren().addAll(
                title,
                new Label("Name"), realNameLabel,
                new Label("Display name"), displayNameField,
                new Label("Email"), emailField,
                new Label("Titles"), titleList, titleRow, removeTitleButton,
                statusLabel,
                saveButton
        );
    }

    // Shows the saved state of the profile and throws away unsaved edits.
    // The profile's name is the display name in this workspace.
    @Override
    public void showProfile(Profile profile) {
        displayNameField.setText(profile.getName());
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
        showStatus(message, ERROR_STYLE);
    }

    @Override
    public void showSaved() {
        showStatus("Saved", SAVED_STYLE);
    }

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

    private void showStatus(String message, String style) {
        statusLabel.setText(message);
        statusLabel.setStyle(style);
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
