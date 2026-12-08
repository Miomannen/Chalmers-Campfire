package cse.chalmers.grou05.studentcommunicationapp.view;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * The listeners of a view, e.g. everyone who wants to know when another channel is chosen.
 * Shared by the views so each one doesn't have its own copy of the same list code.
 */
public final class Listeners<L> {
    // CopyOnWriteArrayList lets a listener remove itself while being told about something.
    private final List<L> listeners = new CopyOnWriteArrayList<>();

    public void add(L listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public void remove(L listener) {
        listeners.remove(listener);
    }

    // E.g. listeners.forEach(l -> l.updateChannelChoice(channel)).
    public void forEach(Consumer<L> call) {
        listeners.forEach(call);
    }
}
