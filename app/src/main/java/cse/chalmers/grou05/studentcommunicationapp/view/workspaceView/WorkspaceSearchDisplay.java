package cse.chalmers.grou05.studentcommunicationapp.view.workspaceView;

import java.util.List;
import java.util.function.Consumer;

/** The only things WorkspaceSearchController needs from the workspace search. */
public interface WorkspaceSearchDisplay {
    /** Shows the workspaces found, or that none were found if the list is empty. */
    void showResults(List<WorkspaceSearchResult> results);

    /** Called with the text every time the search field changes. */
    void setOnSearch(Consumer<String> handler);

    /** Called with the id of the workspace the user chooses to join. */
    void setOnJoin(Consumer<String> handler);

    /** Closes the search, e.g. after a workspace has been joined. */
    void close();
}
