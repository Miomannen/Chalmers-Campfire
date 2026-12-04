// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: ChatService utan nätverk (gruppens reservplan) – beter sig som innan nätverket kopplades in.
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.service;

import cse.chalmers.grou05.studentcommunicationapp.model.ChatObserver;
import cse.chalmers.grou05.studentcommunicationapp.model.ChatService;
import cse.chalmers.grou05.studentcommunicationapp.model.Message;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * A {@link ChatService} that runs entirely on this computer, without a server.
 * Every message is echoed straight back to the observer, just like the server does.
 *
 * <p>Like the group's MessageInputController, it reads the profile's name and titles on every
 * send (from a Supplier, for example {@code model::getActiveProfile}, so it follows the active
 * workspace). A name change in the profile settings therefore applies to new messages, and the
 * {@code userName} given to {@link #join} is not used.
 *
 * <p>Callbacks happen immediately, on the thread that called the method (the JavaFX thread in the app).
 */
public class LocalChatService implements ChatService {

    private final Supplier<Profile> sender;
    private ChatObserver observer;

    /** @param sender gives the profile that sends, read again on every send */
    public LocalChatService(Supplier<Profile> sender) {
        this.sender = Objects.requireNonNull(sender);
    }

    @Override
    public void join(String userName, ChatObserver observer) {
        Objects.requireNonNull(observer, "observer");
        if (this.observer != null) {
            throw new IllegalStateException("Already joined, call leave() first");
        }
        this.observer = observer;
        observer.onUsersChanged(List.of(sender.get().getName()));
    }

    @Override
    public void send(String channelId, String text) {
        Objects.requireNonNull(channelId, "channelId");
        Objects.requireNonNull(text, "text");
        if (observer == null) {
            throw new IllegalStateException("Not in the chat, call join() first");
        }
        observer.onMessage(channelId, new Message(text, sender.get().getName(), sender.get().getTitles()));
    }

    /**
     * The profile has already been changed (this service reads it on every send), so this only
     * reports the possibly new name as the user list, like the server would.
     */
    @Override
    public void updateProfile(String userName, List<String> titles) {
        if (observer == null) {
            throw new IllegalStateException("Not in the chat, call join() first");
        }
        observer.onUsersChanged(List.of(sender.get().getName()));
    }

    @Override
    public void leave() {
        observer = null;
    }
}
