// =====================================================================
// AI-GENERERAD FIL – skriven av Claude Code (Anthropic).
// Uppdragsgivare: Victor. Skapad: 2026-11-27.
// Syfte: Testar att Profile meddelar sina lyssnare när namn eller titlar ändras (används av nätverket).
// =====================================================================
package cse.chalmers.grou05.studentcommunicationapp.model.users;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProfileChangeListenerTest {

    @Test
    void listenersHearNameAndTitleChangesButNotFailedOnes() {
        Profile profile = new Profile("1", "Anna");
        AtomicInteger calls = new AtomicInteger();
        Runnable listener = calls::incrementAndGet;
        profile.addChangeListener(listener);

        profile.setName("Anna B");
        profile.addTitle("TA");
        profile.removeTitle("TA");
        assertEquals(3, calls.get());

        assertThrows(IllegalArgumentException.class, () -> profile.removeTitle("missing"));
        assertEquals(3, calls.get());

        profile.removeChangeListener(listener);
        profile.setName("Anna C");
        assertEquals(3, calls.get());
    }
}
