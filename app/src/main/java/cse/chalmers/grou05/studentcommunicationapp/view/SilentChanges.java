package cse.chalmers.grou05.studentcommunicationapp.view;

/**
 * Marks changes the app makes itself, e.g. a list's selection that is cleared or set again when something is
 * shown, so the selection listeners can tell them from the user's own choices and ignore them.
 * One per view, shared by its lists, since clearing one list is often part of choosing in another.
 */
public final class SilentChanges {
    /** A count and not a flag, so a silent change can make another one inside it.*/
    private int running = 0;

    /** Runs the change. While it runs, {@link #isActive()} is true. */
    public void run(Runnable change) {
        running++;
        try {
            change.run();
        } finally {
            running--;
        }
    }

    /** True while a silent change is running, so a listener should ignore what it is told. */
    public boolean isActive() {
        return running > 0;
    }
}
