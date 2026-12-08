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

    @Test
    public void workspaceWithOneWordTakesItsFirstThreeLetters() {
        assertEquals("CHA", Initials.forWorkspace("Chalmers"));
        assertEquals("SEX", Initials.forWorkspace("sexIT"));
    }

    @Test
    public void workspaceWithTwoWordsTakesTwoLettersAndOne() {
        assertEquals("CHS", Initials.forWorkspace("Chalmers Studentkår"));
        assertEquals("MVF", Initials.forWorkspace("MVE055 Flervariabelsanalys"));
    }

    @Test
    public void workspaceWithThreeOrMoreWordsTakesTheFirstLetterOfThree() {
        assertEquals("CCC", Initials.forWorkspace("Chalmers Cortège Committee"));
        assertEquals("TOP", Initials.forWorkspace("TDA367 Objectoriented Programming Project 2026"));
    }

    @Test
    public void workspaceInitialsOnlyCountLettersAndDigits() {
        assertEquals("ITS", Initials.forWorkspace("IT-sektionen"));
        assertEquals("ÅKE", Initials.forWorkspace("  åke  "));
    }

    @Test
    public void shortWorkspaceNamesGiveFewerLetters() {
        assertEquals("IT", Initials.forWorkspace("IT"));
        assertEquals("AT", Initials.forWorkspace("A Team"));
    }

    @Test
    public void workspaceWithoutLettersGivesQuestionMark() {
        assertEquals("?", Initials.forWorkspace(null));
        assertEquals("?", Initials.forWorkspace(" - "));
    }
}
