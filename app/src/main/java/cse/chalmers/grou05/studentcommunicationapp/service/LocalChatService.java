// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: ChatService utan nätverk (gruppens reservplan) – beter sig som innan nätverket kopplades in.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.service;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatObserver;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatService;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;

import java.util.List;
import java.util.Objects;

/**
 * A {@link ChatService} that runs entirely on this computer, without a server.
 * Every message is given straight back to the observer, just like the server echoes it.
 * The message already has the sender's name and titles (the controller builds it from the
 * active workspace's profile), so the result is the same as before the network existed.
 *
 * <p>Callbacks happen immediately, on the thread that called the method (the JavaFX thread in the app).
 */
public class LocalChatService implements ChatService {

    private ChatObserver observer;

    @Override
    public void join(String userName, ChatObserver observer) {
        Objects.requireNonNull(userName, "userName");
        Objects.requireNonNull(observer, "observer");
        if (this.observer != null) {
            throw new IllegalStateException("Already joined, call leave() first");
        }
        this.observer = observer;
        observer.onUsersChanged(List.of(userName));
    }

    @Override
    public void send(String channelId, Message message) {
        Objects.requireNonNull(channelId, "channelId");
        Objects.requireNonNull(message, "message");
        if (observer == null) {
            throw new IllegalStateException("Not in the chat, call join() first");
        }
        observer.onMessage(channelId, message);
    }

    @Override
    public void leave() {
        observer = null;
    }
}
