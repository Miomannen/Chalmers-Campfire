package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.workspace.WorkspaceDirectory;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.MainAccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorkspaceDirectoryTest {

    private WorkspaceDirectory workspaces;
    private Workspace first;
    private Workspace second;
    private String firstId;
    private String secondId;
    private String firstName;
    private String secondName;

    private Account user;

    @BeforeEach
    void setUp() {
        workspaces = new WorkspaceDirectory();

        // Clear pre-populated placeholder workspaces to keep unit tests isolated
        for (Workspace w : workspaces.getWorkspaces()) {
            workspaces.removeWorkspace(w.getId());
        }

        firstName = "First Name";
        secondName = "Name but Second";
        first = new Workspace(firstName);
        second = new Workspace(secondName);
        firstId = first.getId();
        secondId = second.getId();
        user = new MainAccount("August");
    }

    @Test
    void addWorkspaceTest() {
        workspaces.addWorkspace(first);

        assertTrue(workspaces.containsWorkspace(firstId));
        assertEquals(first, workspaces.getWorkspace(firstId));
        assertEquals(1, workspaces.getWorkspaces().size());
    }

    @Test
    void addNullThrowsExceptionTest() {
        assertThrows(NullPointerException.class, () -> workspaces.addWorkspace(null));
    }

    @Test
    void addIdCopyThrowsTest() {
        workspaces.addWorkspace(first);
        Workspace duplicate = new Workspace(firstId, "Different Name");

        assertThrows(IllegalArgumentException.class, () -> workspaces.addWorkspace(duplicate));
    }

    @Test
    void removeWorkspaceTest() {
        workspaces.addWorkspace(first);
        workspaces.removeWorkspace(firstId);

        assertFalse(workspaces.containsWorkspace(firstId));
        assertNull(workspaces.getWorkspace(firstId));
        assertTrue(workspaces.getWorkspaces().isEmpty());
    }

    @Test
    void removeNonExistentWorkspaceThrows() {
        assertThrows(IllegalArgumentException.class, () -> workspaces.removeWorkspace("a"));
        assertThrows(IllegalArgumentException.class, () -> workspaces.removeWorkspace(null));
    }


    @Test
    void containsWorkspaceTest() {
        assertFalse(workspaces.containsWorkspace(firstId));

        workspaces.addWorkspace(first);

        assertTrue(workspaces.containsWorkspace(firstId));
        assertFalse(workspaces.containsWorkspace(secondId));
    }

    @Test
    void getWorkspaceReturnsNullWhenGivenNullTest() {
        assertNull(workspaces.getWorkspace("a"));
    }

    @Test
    void getWorkspacesPreservesInsertionOrderAndReturnsDefensiveCopy() {
        workspaces.addWorkspace(first);
        workspaces.addWorkspace(second);

        List<Workspace> result = workspaces.getWorkspaces();
        assertEquals(List.of(first, second), result);

        // Mutating the returned list should not affect the internal directory
        result.clear();
        assertEquals(2, workspaces.getWorkspaces().size());
    }

    @Test
    void searchWorkspacesMatchesCaseInsensitiveAndTrimmedSubstring() {
        workspaces.addWorkspace(first); // "Software Engineering"
        workspaces.addWorkspace(second); // "Data Structures"

        List<Workspace> results = workspaces.searchWorkspaces("   fiRSt   ");

        assertEquals(1, results.size());
        assertEquals(first, results.get(0));
    }

    @Test
    void searchWorkspacesEmptyQueryReturnsAllWorkspaces() {
        workspaces.addWorkspace(first);
        workspaces.addWorkspace(second);

        List<Workspace> results = workspaces.searchWorkspaces("   ");

        assertEquals(2, results.size());
        assertTrue(results.containsAll(List.of(first, second)));
    }

    @Test
    void searchWorkspacesNoMatchReturnsEmptyList() {
        workspaces.addWorkspace(first);

        List<Workspace> results = workspaces.searchWorkspaces("Physics");

        assertTrue(results.isEmpty());
    }

    @Test
    void searchWorkspacesNullQueryThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> workspaces.searchWorkspaces(null));
    }

    @Test
    void joinWorkspaceTest() {
        workspaces.addWorkspace(first);
        workspaces.joinWorkspace(user, first);
        assertTrue(user.hasWorkspace(first.getId()));
    }

    @Test
    void joinWorkspaceThrowsTest() {
        assertThrows(IllegalArgumentException.class, () -> workspaces.joinWorkspace(user, null));
        assertThrows(IllegalArgumentException.class, () -> workspaces.joinWorkspace(user, first));
        workspaces.addWorkspace(first);
        assertThrows(IllegalArgumentException.class, () -> workspaces.joinWorkspace(null, first));
    }

    @Test
    void createWorkspaceTest() {
        String newName = "Brand New Workspace";

        Workspace created = workspaces.createWorkspace(user, newName);

        assertNotNull(created);
        assertEquals(newName, created.getName());
        assertTrue(workspaces.containsWorkspace(created.getId()));
        assertTrue(user.hasWorkspace(created.getId()));
    }

    @Test
    void createWorkspaceThrowsTest() {
        assertThrows(IllegalArgumentException.class, () -> workspaces.createWorkspace(null, "Valid Name"));
        assertThrows(IllegalArgumentException.class, () -> workspaces.createWorkspace(user, null));
        workspaces.addWorkspace(first); // already uses firstName
        assertThrows(IllegalArgumentException.class, () -> workspaces.createWorkspace(user, firstName));
    }

}
