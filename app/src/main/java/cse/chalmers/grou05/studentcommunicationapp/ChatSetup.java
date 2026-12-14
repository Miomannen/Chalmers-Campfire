// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Kopplar ihop appen med rätt ChatService (Offline/Join/Host) och för in händelser i ChatLog.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatObserver;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatService;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
// AI-ÄNDRING (Claude Code) 2026-12-11: the dialog's name is given to the profiles
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.network.client.NetworkChatService;
import cse.chalmers.grou05.studentcommunicationapp.network.server.ChatServer;
import cse.chalmers.grou05.studentcommunicationapp.network.server.LocalAddresses;
import cse.chalmers.grou05.studentcommunicationapp.service.LocalChatService;
import cse.chalmers.grou05.studentcommunicationapp.view.View;
import cse.chalmers.grou05.studentcommunicationapp.view.connectionView.ConnectionDialog;
import cse.chalmers.grou05.studentcommunicationapp.view.connectionView.ConnectionDialog.Choice;
import cse.chalmers.grou05.studentcommunicationapp.view.connectionView.ConnectionDialog.Mode;
import cse.chalmers.grou05.studentcommunicationapp.view.connectionView.HostStatusView;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Sets up the chat connection when the app starts. This is the only class, besides Main, that
 * knows about both JavaFX and the network package.
 *
 * <ul>
 *   <li>OFFLINE: {@link LocalChatService}, works exactly like before the network existed.</li>
 *   <li>JOIN: {@link NetworkChatService} to an address (the Pi via Tailscale, or someone who hosts).</li>
 *   <li>HOST: starts a {@link ChatServer} in this program, the same thing the Pi runs, so this
 *       computer can replace the Pi. The host can also chat (it then joins ws://localhost), or
 *       only run the server.</li>
 * </ul>
 *
 * <p>The controller gets {@link #chatService()}, which forwards to whatever connection is active.
 * That way the connection can be replaced (for example after the Pi went down) without creating a
 * new controller. Messages from the service ({@link ChatObserver}) are written into the ChatLog of
 * the channel with the same id (searched in all the account's workspaces), which the chat view
 * already listens to. This works because every client creates the same placeholder workspaces and
 * channels, with the same ids. System notices (joined/left/errors) go into the channel that is
 * open right now; the connection status and who is online are shown in the window title.
 *
 * <p>Everything here runs on the JavaFX thread (NetworkChatService gets Platform::runLater).
 *
 * <p>This is a first, test version of the wiring: the group is expected to rewrite it later.
 */
final class ChatSetup {

    private static final String SYSTEM_SENDER = "System";

    private final Stage stage;
    private final Model model;
    private final View view;

    private Choice lastChoice;
    private ChatService service;      // the active connection, or null
    private SessionObserver session;  // the observer for the active connection, or null
    private ChatServer server;        // non-null while this computer hosts
    private String statusText = "Not connected";
    private List<String> users = List.of();

    private final ChatService forwarding = new ChatService() {
        @Override
        public void join(String userName, ChatObserver observer) {
            throw new UnsupportedOperationException("ChatSetup handles join");
        }

        @Override
        public void send(String channelId, Message message) {
            if (service != null) {
                service.send(channelId, message);
            } else {
                addSystemMessage("Not connected, the message was not sent.");
            }
        }

        @Override
        public void leave() {
            throw new UnsupportedOperationException("ChatSetup handles leave");
        }
    };

    // AI-ÄNDRING (Claude Code) 2026-12-11 start
    // The name the profiles were last given from the dialog. Starts as the account's name, since
    // that is what every profile is created with (see MainAccount.addWorkspace).
    private String profileName;
    // AI-ÄNDRING (Claude Code) slut

    /**
     * The name chosen in the connection dialog is the user's identity on the server (the user
     * list, and the check for taken names); it doesn't change while connected. The name and
     * titles shown on messages are the active workspace's profile's, put in the Message by the
     * group's NetworkMessageInputController.
     *
     * <p>AI-ÄNDRING (Claude Code) 2026-12-11: the chosen name is now also given to the profiles
     * (see {@link #useNameOnProfiles}). Before, it was only used on the server, so messages and
     * the profile card still said the account's name ("John Doe").
     */
    ChatSetup(Stage stage, Model model, View view) {
        this.stage = stage;
        this.model = model;
        this.view = view;
        this.lastChoice = new Choice(Mode.JOIN, model.getActiveAccount().getName(),
                "ws://localhost:" + ChatServer.DEFAULT_PORT, ChatServer.DEFAULT_PORT, true);
        // AI-ÄNDRING (Claude Code) 2026-12-11
        this.profileName = model.getActiveAccount().getName();
    }

    /** The service the controller sends through. */
    ChatService chatService() {
        return forwarding;
    }

    /**
     * Shows the connection dialog and connects. Main must have set the scene first.
     *
     * @return false if the user pressed Cancel
     */
    boolean start() {
        return askAndConnect(null);
    }

    /** Leaves the chat and stops the server, if any. Called when the app closes. */
    void shutdown() {
        disconnect();
    }

    // Shows the dialog again until a connection attempt starts without an immediate error
    // (for example "port already in use"). Errors that come later, like "name taken",
    // arrive through onDisconnected and open the dialog again from there.
    private boolean askAndConnect(String message) {
        String error = message;
        while (true) {
            ConnectionDialog dialog = new ConnectionDialog(lastChoice, error);
            if (stage.isShowing()) {
                dialog.initOwner(stage);
            }
            Optional<Choice> choice = dialog.showAndWait();
            if (choice.isEmpty()) {
                return false;
            }
            lastChoice = choice.get();
            error = connect(lastChoice);
            if (error == null) {
                return true;
            }
        }
    }

    /** @return null if it worked, otherwise what went wrong */
    private String connect(Choice choice) {
        disconnect();
        switch (choice.mode()) {
            case OFFLINE -> {
                showChat();
                startSession(new LocalChatService(), model.getActiveAccount().getName(), "Offline");
            }
            case JOIN -> {
                // AI-ÄNDRING (Claude Code) 2026-12-11: the dialog's name is shown on messages too
                useNameOnProfiles(choice.name());
                showChat();
                startSession(new NetworkChatService(choice.address(), Platform::runLater),
                        choice.name(), "Connected to " + choice.address());
            }
            case HOST -> {
                String error = startServer(choice.port());
                if (error != null) {
                    return error;
                }
                if (choice.hostJoins()) {
                    // AI-ÄNDRING (Claude Code) 2026-12-11: the dialog's name is shown on messages too
                    useNameOnProfiles(choice.name());
                    showChat();
                    // The addresses also go in the window title, since the open channel (where
                    // system notices are shown) may change or not exist yet.
                    List<String> addresses = LocalAddresses.webSocketAddresses(choice.port());
                    String joinWith = addresses.isEmpty() ? "(no network found)" : String.join("  or  ", addresses);
                    startSession(new NetworkChatService("ws://localhost:" + choice.port(), Platform::runLater),
                            choice.name(), "Hosting, others join with " + joinWith);
                    addSystemMessage("You are hosting. Others can join with: " + joinWith);
                } else {
                    showHostStatus(choice.port());
                }
            }
        }
        return null;
    }

    // AI-ÄNDRING (Claude Code) 2026-12-11 start
    /**
     * Gives the name from the dialog to the account's profiles, so it is shown on sent messages
     * and in the profile card, not just in the server's user list.
     *
     * <p>Only profiles that still have the name they last got from here (at first the account's
     * name) are changed. A name set in a workspace's profile settings is kept, also when the
     * dialog opens again after a disconnect. The account's own name can't be changed
     * (MainAccount has no setter, and it comes from main), so only the profiles are renamed.
     */
    private void useNameOnProfiles(String newName) {
        if (newName.equals(profileName)) {
            return;
        }
        for (Workspace workspace : model.getWorkspaces()) {
            Profile profile = model.getActiveAccount().getProfile(workspace);
            if (profile.getName().equals(profileName)) {
                profile.setName(newName);
            }
        }
        profileName = newName;
        // The profile card was drawn with the old name before the dialog opened, so it is drawn
        // again, the same way ProfileSettingsController does after a save.
        view.getWorkspaceSummaryDisplay().showWorkspace(model.getActiveWorkspace().getName(),
                model.getActiveProfile());
    }
    // AI-ÄNDRING (Claude Code) slut

    private void startSession(ChatService newService, String userName, String status) {
        service = newService;
        session = new SessionObserver();
        statusText = status;
        users = List.of();
        updateTitle();
        newService.join(userName, session);
    }

    private void disconnect() {
        if (service != null) {
            service.leave();
        }
        service = null;
        session = null;
        users = List.of();
        statusText = "Not connected";
        if (server != null) {
            try {
                server.stop(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            server = null;
        }
    }

    private String startServer(int port) {
        ChatServer newServer = new ChatServer(port);
        newServer.start();
        try {
            if (newServer.awaitStart(5, TimeUnit.SECONDS)) {
                server = newServer;
                return null;
            }
            newServer.stop(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException e) {
            // Stopping a server that never started may fail; that's fine.
        }
        return "Could not start a server on port " + port + " (" + newServer.getStartupError()
                + "). Is something else already using it?";
    }

    private void showChat() {
        if (stage.getScene().getRoot() != view) {
            stage.getScene().setRoot(view);
        }
    }

    private void showHostStatus(int port) {
        HostStatusView hostView = new HostStatusView(port, LocalAddresses.webSocketAddresses(port));
        server.setUserListListener(names -> Platform.runLater(() -> hostView.showUsers(names)));
        stage.getScene().setRoot(hostView);
        statusText = "Hosting on port " + port + " (server only)";
        updateTitle();
    }

    private void updateTitle() {
        String online = users.isEmpty() ? "" : " – online: " + String.join(", ", users);
        stage.setTitle("Chat – " + statusText + online);
    }

    /** Shows a notice in the channel that is open right now (not sent to anyone else). */
    private void addSystemMessage(String text) {
        Channel open = model.getActiveChannel();
        if (open != null) {
            open.getChatlog().addMessage(new Message(text, SYSTEM_SENDER));
        } else {
            System.err.println("[chat] " + text);
        }
    }

    /** The channel with this id in any of the account's workspaces, or null. */
    private Channel findChannel(String channelId) {
        for (Workspace workspace : model.getWorkspaces()) {
            for (Channel channel : workspace.getAllChannels()) {
                if (channel.getId().equals(channelId)) {
                    return channel;
                }
            }
        }
        return null;
    }

    /**
     * Receives the events of one connection. A new one is created for every connection, so events
     * from an old connection (this != session) are ignored.
     */
    private final class SessionObserver implements ChatObserver {
        private boolean receivedFirstUserList;

        @Override
        public void onMessage(String channelId, Message message) {
            if (this != session) {
                return;
            }
            Channel channel = findChannel(channelId);
            if (channel != null) {
                channel.getChatlog().addMessage(message);
            } else {
                // Someone else has a channel we don't have; nowhere to show it.
                System.err.println("[chat] Message for unknown channel " + channelId + " ignored");
            }
        }

        @Override
        public void onUsersChanged(List<String> allUsers) {
            if (this != session) {
                return;
            }
            if (!receivedFirstUserList) {
                receivedFirstUserList = true;
                addSystemMessage(statusText + ". Online: " + String.join(", ", allUsers));
            } else {
                for (String name : difference(allUsers, users)) {
                    addSystemMessage(name + " joined");
                }
                for (String name : difference(users, allUsers)) {
                    addSystemMessage(name + " left");
                }
            }
            users = List.copyOf(allUsers);
            updateTitle();
        }

        @Override
        public void onError(String message) {
            if (this != session) {
                return;
            }
            addSystemMessage(message);
        }

        @Override
        public void onDisconnected(String reasonForDisconnect) {
            if (this != session) {
                return;
            }
            // The service has already stopped; forget it, but keep a hosted server running.
            service = null;
            session = null;
            users = List.of();
            statusText = "Not connected";
            updateTitle();
            addSystemMessage("Disconnected: " + reasonForDisconnect);
            // Let the user pick again, for example Host if the Pi went down.
            // Run later so the dialog doesn't open in the middle of this callback.
            Platform.runLater(() -> askAndConnect("Disconnected: " + reasonForDisconnect
                    + "\nConnect again, or press Cancel to stay disconnected."));
        }

        private static List<String> difference(List<String> a, List<String> b) {
            List<String> result = new ArrayList<>(a);
            result.removeAll(b);
            return result;
        }
    }
}
