package cse.chalmers.grou05.studentcommunicationapp.view;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SilentChangesTest {
    private final SilentChanges silently = new SilentChanges();

    @Test
    public void activeOnlyWhileAChangeRuns() {
        List<Boolean> seen = new ArrayList<>();

        silently.run(() -> seen.add(silently.isActive()));

        assertEquals(List.of(true), seen);
        assertFalse(silently.isActive());
    }

    // E.g. showing a list again clears another list as part of it.
    @Test
    public void staysActiveUntilAnOuterChangeIsDone() {
        List<Boolean> seen = new ArrayList<>();

        silently.run(() -> {
            silently.run(() -> {});
            seen.add(silently.isActive());
        });

        assertEquals(List.of(true), seen);
    }

    @Test
    public void notActiveAfterAChangeThatThrows() {
        assertThrows(IllegalStateException.class, () -> silently.run(() -> {
            throw new IllegalStateException();
        }));

        assertFalse(silently.isActive());
    }
}
