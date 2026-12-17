package cse.chalmers.grou05.studentcommunicationapp.controller;

import cse.chalmers.grou05.studentcommunicationapp.model.Model;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import cse.chalmers.grou05.studentcommunicationapp.view.userView.UserSearchDisplay;
import cse.chalmers.grou05.studentcommunicationapp.view.userView.UserSearchResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Controller for finding other people.
 * Asks the {@link Model} who matches the search and which workspaces you share with them,
 * and shows that in the {@link UserSearchDisplay}.
 * A clicked person's profile is opened with openProfile, and the search is closed so it can be seen.
 */
public class UserSearchController {
    private final Model model;
    private final UserSearchDisplay display;
    private final Consumer<Profile> openProfile;
    // The people last shown, by id, so a click in the view can be found again.
    private final Map<String, Account> shown = new HashMap<>();

    /**
     * @param openProfile opens a profile in the profile panel, e.g. {@link ProfileViewController#open}
     */
    public UserSearchController(Model model, UserSearchDisplay display, Consumer<Profile> openProfile) {
        this.model = model;
        this.display = display;
        this.openProfile = openProfile;
        display.setOnSearch(this::search);
        display.setOnOpenPerson(this::open);
    }

    // An empty field shows a hint and not everyone in the app.
    private void search(String query) {
        shown.clear();
        if (query == null || query.isBlank()) {
            display.showHint();
            return;
        }
        List<Account> found = model.searchAccounts(query);
        found.forEach(account -> shown.put(account.getId(), account));
        display.showResults(found.stream()
                .map(this::resultFor)
                .toList());
    }

    private UserSearchResult resultFor(Account account) {
        return new UserSearchResult(account.getId(), account.getName(), model.getSharedWorkspaces(account).stream()
                .map(Workspace::getName)
                .toList());
    }

    // The model decides which of their profiles is shown, since they have one in every workspace.
    private void open(String accountId) {
        Account account = shown.get(accountId);
        if (account == null) {
            return;
        }
        model.getProfileToShow(account).ifPresent(profile -> {
            display.close();
            openProfile.accept(profile);
        });
    }
}
