// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Fönsterinnehåll när datorn bara kör servern (som Pi:n): visar adresser och vilka som är anslutna.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.view.connectionView;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** Shows that a server is running, which addresses others can use, and who is connected. */
public class HostStatusView extends VBox {

    private final ListView<String> addresses = new ListView<>();
    private final ListView<String> users = new ListView<>();
    private final Label usersHeader = new Label();

    public HostStatusView(int port, List<String> addressList) {
        Label title = new Label("Chat server running on port " + port);
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
        Label hint = new Label("Others choose \"Join a server\" and type one of these addresses "
                + "(the one on the same network as them). Closing this window stops the server.");
        hint.setWrapText(true);

        addresses.getItems().setAll(addressList.isEmpty()
                ? List.of("(no network found – only ws://localhost:" + port + " works)")
                : addressList);
        addresses.setPrefHeight(100);
        showUsers(List.of());

        setSpacing(8);
        setPadding(new Insets(10));
        VBox.setVgrow(users, Priority.ALWAYS);
        getChildren().addAll(title, hint, addresses, usersHeader, users);
    }

    public void showUsers(List<String> userNames) {
        usersHeader.setText("Connected (" + userNames.size() + ")");
        users.getItems().setAll(userNames);
    }
}
