package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Where a dragged workspace lands, in a list of 4 (indexes 0-3).
public class WorkspaceDragTest {
    private static final int SIZE = 4;

    @Test
    public void droppedOnTheUpperHalfGoesAboveTheCell() {
        assertEquals(0, WorkspaceDrag.dropIndex(SIZE, 0, true, 2));
    }

    @Test
    public void droppedOnTheLowerHalfGoesBelowTheCell() {
        assertEquals(1, WorkspaceDrag.dropIndex(SIZE, 0, false, 2));
    }

    @Test
    public void movingDownCountsThatItLeavesItsOldPlace() {
        // From 0 to below the cell at 2: the others move up one step, so it ends up at 2.
        assertEquals(2, WorkspaceDrag.dropIndex(SIZE, 2, false, 0));
    }

    @Test
    public void theEmptySpaceBelowTheIconsMeansLast() {
        assertEquals(SIZE - 1, WorkspaceDrag.dropIndex(SIZE, -1, false, 1));
    }

    @Test
    public void droppedNextToItselfStaysInPlace() {
        assertEquals(1, WorkspaceDrag.dropIndex(SIZE, 1, true, 1));
        assertEquals(1, WorkspaceDrag.dropIndex(SIZE, 1, false, 1));
    }
}
