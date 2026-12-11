// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Startar chatservern från kommandoraden (utan GUI), t.ex. på Raspberry Pi:n.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.network.server;

import java.util.concurrent.TimeUnit;

/**
 * Starts the {@link ChatServer}.
 *
 * <pre>
 *   java -cp app.jar cse.chalmers.grou05.studentcommunicationapp.network.server.ServerMain [port]
 * </pre>
 *
 * The port defaults to {@value ChatServer#DEFAULT_PORT}. Stop it with Ctrl+C (or systemctl stop).
 */
public final class ServerMain {

    private ServerMain() {
    }

    public static void main(String[] args) throws InterruptedException {
        int port = ChatServer.DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
                if (port < 1 || port > 65535) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                System.err.println("Invalid port: " + args[0]);
                System.err.println("Usage: ServerMain [port]   (default " + ChatServer.DEFAULT_PORT + ")");
                System.exit(2);
            }
        }

        ChatServer server = new ChatServer(port);
        server.start();
        if (!server.awaitStart(10, TimeUnit.SECONDS)) {
            System.err.println("Could not start the server on port " + port + ": " + server.getStartupError());
            System.exit(1);
        }

        // Closes all connections cleanly on Ctrl+C / systemctl stop.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                server.stop(1000, "Server shutting down");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));
        // The server's own thread keeps the program running after main returns.
    }
}
