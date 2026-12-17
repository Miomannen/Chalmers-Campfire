package cse.chalmers.grou05.studentcommunicationapp.view.userView;

import java.util.List;

/** One person in the user search: their name and the names of the workspaces you share.
 * Plain text, decided by the controller, so the view only shows it.*/
public record UserSearchResult(String name, List<String> sharedWorkspaces) {
    public UserSearchResult {
        sharedWorkspaces = List.copyOf(sharedWorkspaces);
    }
}
