package cse.chalmers.grou05.studentcommunicationapp.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InitialsTest {
    @Test
    public void takesTheFirstLetterOfTheFirstTwoWords() {
        assertEquals("JD", Initials.of("John Doe"));
        assertEquals("TO", Initials.of("TDA367 Objectoriented Programming Project 2026"));
    }

    @Test
    public void aSingleWordGivesOneLetter() {
        assertEquals("C", Initials.of("Chalmers"));
    }

    @Test
    public void isUpperCaseAlsoForSwedishLetters() {
        assertEquals("S", Initials.of("sexIT"));
        assertEquals("ÅÖ", Initials.of("åsa örn"));
    }

    @Test
    public void extraSpacesAreIgnored() {
        assertEquals("JD", Initials.of("  John   Doe  "));
    }

    @Test
    public void nothingToUseGivesQuestionMark() {
        assertEquals("?", Initials.of(null));
        assertEquals("?", Initials.of("   "));
    }
}
