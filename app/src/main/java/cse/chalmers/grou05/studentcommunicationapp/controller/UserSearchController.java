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
 * In a workspace it finds its members, and a click opens their profile. In the direct messages it finds everyone
 * in the app, those you share a workspace with first, and a click opens your direct messages with them.
 */
public class UserSearchController {
    private final Model model;
    private final UserSearchDisplay display;
    private final Consumer<Profile> openProfile;
    private final Consumer<Account> openDirectMessage;
    // The people last shown, by id, so a click in the view can be found again.
    private final Map<String, Account> shown = new HashMap<>();

    /**
     * @param openProfile opens a profile in the profile panel, e.g. {@link ProfileViewController#open}
     * @param openDirectMessage opens the direct messages with someone, e.g. {@link DirectMessageController#messagePerson}
     */
    public UserSearchController(Model model, UserSearchDisplay display, Consumer<Profile> openProfile,
                                Consumer<Account> openDirectMessage) {
        this.model = model;
        this.display = display;
        this.openProfile = openProfile;
        this.openDirectMessage = openDirectMessage;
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
        // In a workspace only its members, in the direct messages everyone, those you share a workspace with first.
        List<Account> found = model.isShowingDirectMessages()
                ? model.searchAllPeople(query)
                : model.searchPeopleInActiveWorkspace(query);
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

    // In the direct messages a click starts or opens the direct messages with them, like in Discord.
    // In a workspace it opens their profile there.
    private void open(String accountId) {
        Account account = shown.get(accountId);
        if (account == null) {
            return;
        }
        if (model.isShowingDirectMessages()) {
            display.close();
            openDirectMessage.accept(account);
            return;
        }
        model.getProfileToShow(account).ifPresent(profile -> {
            display.close();
            openProfile.accept(profile);
        });
    }
}
