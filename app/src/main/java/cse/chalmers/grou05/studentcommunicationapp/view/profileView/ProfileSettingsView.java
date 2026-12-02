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
// The view only shows data and reports what the user does through the setOn... methods,
// so that a controller can decide what happens (see issue #23).
public class ProfileSettingsView extends VBox implements ProfileSettingsDisplay {
    private final Label title = new Label("Profile settings");

    private final Label realNameLabel = new Label();

    private final TextField displayNameField = new TextField();
    private final Button saveDisplayNameButton = new Button("Save");

    private final TextField emailField = new TextField();
    private final Button saveEmailButton = new Button("Save");

    private final ObservableList<String> titles = FXCollections.observableArrayList();
    private final ListView<String> titleList = new ListView<>(titles);
    private final TextField titleField = new TextField();
    private final Button addTitleButton = new Button("Add");
    private final Button removeTitleButton = new Button("Remove selected");

    // Shows why the last change was rejected, e.g. an invalid email. Hidden when there is no error.
    private final Label errorLabel = new Label();

    public ProfileSettingsView() {
        realNameLabel.setStyle("-fx-text-fill: gray;");
        displayNameField.setPromptText("Display name (shown in chats)");
        emailField.setPromptText("Email");
        titleField.setPromptText("New title");

        errorLabel.setStyle("-fx-text-fill: #d93025;");
        errorLabel.setWrapText(true);
        clearError();

        HBox displayNameRow = new HBox(5, displayNameField, saveDisplayNameButton);
        HBox emailRow = new HBox(5, emailField, saveEmailButton);
        HBox titleRow = new HBox(5, titleField, addTitleButton);

        this.setSpacing(5);
        this.setPadding(new Insets(5));
        this.getChildren().addAll(
                title,
                new Label("Name"), realNameLabel,
                new Label("Display name"), displayNameRow,
                new Label("Email"), emailRow,
                new Label("Titles"), titleList, titleRow, removeTitleButton,
                errorLabel
        );
    }

    // Shows the current state of the profile. Call again after the profile has changed.
    // The profile's name is the display name in this workspace.
    @Override
    public void showProfile(Profile profile) {
        displayNameField.setText(profile.getName());
        titles.setAll(profile.getTitles());
    }

    // Shows the account-wide settings (the real name and email are the same in every workspace).
    @Override
    public void showAccount(Account account) {
        realNameLabel.setText(account.getName());
        emailField.setText(account.getEmail());
    }

    @Override
    public void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    public void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    @Override
    public void setOnSaveDisplayName(Consumer<String> handler) {
        onSave(saveDisplayNameButton, displayNameField, handler);
    }

    @Override
    public void setOnSaveEmail(Consumer<String> handler) {
        onSave(saveEmailButton, emailField, handler);
    }

    @Override
    public void setOnAddTitle(Consumer<String> handler) {
        addTitleButton.setOnAction(e -> {
            String newTitle = titleField.getText().trim();
            if (!newTitle.isEmpty()) {
                clearError();
                handler.accept(newTitle);
                titleField.clear();
            }
        });
    }

    @Override
    public void setOnRemoveTitle(Consumer<String> handler) {
        removeTitleButton.setOnAction(e -> {
            String selected = titleList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                clearError();
                handler.accept(selected);
            }
        });
    }

    // Same behaviour for every "text field + Save" row: ignore empty input, otherwise pass on the trimmed text.
    private void onSave(Button button, TextField field, Consumer<String> handler) {
        button.setOnAction(e -> {
            String text = field.getText().trim();
            if (!text.isEmpty()) {
                clearError();
                handler.accept(text);
            }
        });
    }
}
