// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Startdialog där användaren väljer Offline, Join (anslut till server) eller Host (kör servern här).
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.view.connectionView;

import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.Objects;

/**
 * Asks how to connect. Only collects the answer as a {@link Choice}; the code that acts on it
 * (starting a server, connecting) is elsewhere, so this view knows nothing about the network.
 */
public class ConnectionDialog extends Dialog<ConnectionDialog.Choice> {

    public enum Mode {
        /** No network, works like before (the group's backup plan). */
        OFFLINE,
        /** Connect to a server somewhere else (the Pi, or a classmate who hosts). */
        JOIN,
        /** Run the server on this computer, the same thing the Pi would do. */
        HOST
    }

    /**
     * What the user picked.
     *
     * @param name      the name to chat with (JOIN, and HOST if {@code hostJoins})
     * @param address   server address for JOIN, for example ws://192.168.1.5:8887 or wss://pi.xxx.ts.net
     * @param port      port for HOST
     * @param hostJoins for HOST: also chat from this computer, or only run the server
     */
    public record Choice(Mode mode, String name, String address, int port, boolean hostJoins) {
        public Choice {
            Objects.requireNonNull(mode);
            name = name == null ? "" : name.strip();
            address = address == null ? "" : address.strip();
        }
    }

    private final ToggleGroup modeGroup = new ToggleGroup();
    private final RadioButton offline = new RadioButton("Offline (no network)");
    private final RadioButton join = new RadioButton("Join a server");
    private final RadioButton host = new RadioButton("Host a server on this computer");
    private final TextField nameField = new TextField();
    private final TextField addressField = new TextField();
    private final TextField portField = new TextField();
    private final CheckBox hostJoinsBox = new CheckBox("Also chat from this computer");
    private final Label errorLabel = new Label();

    /**
     * @param initial what to fill in (for example the previous choice)
     * @param message shown at the top, for example why the last attempt failed; may be null
     */
    public ConnectionDialog(Choice initial, String message) {
        setTitle("Connect");
        setHeaderText(message == null || message.isBlank() ? "How do you want to chat?" : message);

        offline.setToggleGroup(modeGroup);
        join.setToggleGroup(modeGroup);
        host.setToggleGroup(modeGroup);
        switch (initial.mode()) {
            case OFFLINE -> offline.setSelected(true);
            case JOIN -> join.setSelected(true);
            case HOST -> host.setSelected(true);
        }
        nameField.setText(initial.name());
        addressField.setText(initial.address());
        addressField.setPromptText("192.168.x.x  or  https://name.tailxxxx.ts.net");
        portField.setText(String.valueOf(initial.port()));
        hostJoinsBox.setSelected(initial.hostJoins());
        errorLabel.setStyle("-fx-text-fill: #c0392b;");

        GridPane fields = new GridPane();
        fields.setHgap(8);
        fields.setVgap(8);
        fields.addRow(0, new Label("Name"), nameField);
        fields.addRow(1, new Label("Server address"), addressField);
        fields.addRow(2, new Label("Port"), portField);
        fields.add(hostJoinsBox, 1, 3);

        VBox content = new VBox(10, offline, join, host, fields, errorLabel);
        content.setPadding(new Insets(10));
        content.setPrefWidth(420);
        getDialogPane().setContent(content);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Only the fields that matter for the chosen mode can be edited.
        modeGroup.selectedToggleProperty().addListener((obs, old, now) -> updateEnabledFields());
        hostJoinsBox.selectedProperty().addListener((obs, old, now) -> updateEnabledFields());
        updateEnabledFields();

        // Keeps the dialog open and shows what's wrong instead of returning a bad choice.
        getDialogPane().lookupButton(ButtonType.OK).addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String error = validate();
            if (error != null) {
                errorLabel.setText(error);
                event.consume();
            }
        });

        setResultConverter(button -> button == ButtonType.OK ? currentChoice() : null);
    }

    private Mode selectedMode() {
        if (join.isSelected()) {
            return Mode.JOIN;
        }
        if (host.isSelected()) {
            return Mode.HOST;
        }
        return Mode.OFFLINE;
    }

    private void updateEnabledFields() {
        Mode mode = selectedMode();
        boolean chatsOnNetwork = mode == Mode.JOIN || (mode == Mode.HOST && hostJoinsBox.isSelected());
        nameField.setDisable(!chatsOnNetwork);
        addressField.setDisable(mode != Mode.JOIN);
        portField.setDisable(mode != Mode.HOST);
        hostJoinsBox.setDisable(mode != Mode.HOST);
        errorLabel.setText("");
    }

    private String validate() {
        Mode mode = selectedMode();
        if (!nameField.isDisabled() && nameField.getText().isBlank()) {
            return "Enter a name.";
        }
        if (mode == Mode.JOIN && addressField.getText().isBlank()) {
            return "Enter the server's address.";
        }
        if (mode == Mode.HOST && parsePort() < 0) {
            return "The port must be a number between 1 and 65535.";
        }
        return null;
    }

    private int parsePort() {
        try {
            int port = Integer.parseInt(portField.getText().strip());
            return port >= 1 && port <= 65535 ? port : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private Choice currentChoice() {
        return new Choice(selectedMode(), nameField.getText(), addressField.getText(),
                Math.max(parsePort(), 1), hostJoinsBox.isSelected());
    }
}
