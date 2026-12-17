package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.view.userView.UserSearchDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.userView.UserSearchResult;

/**
 * Controller for finding other people.<br>
 * Asks the {@link Model} who matches the search and which workspaces you share with them,
 * and shows that in the {@link UserSearchDisplay}.
 */
public class UserSearchController {
    private final Model model;
    private final UserSearchDisplay display;

    public UserSearchController(Model model, UserSearchDisplay display) {
        this.model = model;
        this.display = display;
        display.setOnSearch(this::search);
    }

    /** An empty field shows a hint and not everyone in the app.*/
    private void search(String query) {
        if (query == null || query.isBlank()) {
            display.showHint();
            return;
        }
        display.showResults(model.searchAccounts(query).stream()
                .map(this::resultFor)
                .toList());
    }

    private UserSearchResult resultFor(Account account) {
        return new UserSearchResult(account.getName(), model.getSharedWorkspaces(account).stream()
                .map(Workspace::getName)
                .toList());
    }
}
