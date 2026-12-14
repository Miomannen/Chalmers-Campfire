package cse.chalmers.grou05.studentcommunicationapp.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchTextTest {
    @Test
    void caseAndSurroundingSpacesAreIgnored() {
        assertEquals("alice andersson", SearchText.normalize("  Alice ANDERSSON "));
    }

    @Test
    void nullIsNoText() {
        assertEquals("", SearchText.normalize(null));
    }
}
