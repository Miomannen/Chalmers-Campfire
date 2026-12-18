package cse.chalmers.grou05.studentcommunicationapp.model.users;

import cse.chalmers.grou05.studentcommunicationapp.model.SearchText;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Stores every account in the app by id, and finds them by name or email. */
public class AccountDirectory implements HandlesAccounts {
    /** LinkedHashMap so that accounts are listed in the order they were added.*/
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    @Override
    public void addAccount(Account account) {
        Objects.requireNonNull(account, "account");
        String id = Objects.requireNonNull(account.getId(), "account id");
        if (containsAccount(id)) {
            throw new IllegalArgumentException("Account id is already registered: " + id);
        }
        accounts.put(id, account);
    }

    @Override
    public boolean containsAccount(String accountId) {
        return accounts.containsKey(accountId);
    }

    @Override
    public Account getAccount(String accountId) {
        Account account = accounts.get(accountId);
        if (account == null) {
            throw new IllegalArgumentException("No account with id: " + accountId);
        }
        return account;
    }

    @Override
    public List<Account> getAccounts() {
        return List.copyOf(accounts.values());
    }

    /**The searcher is left out by id, so that a copy of their account is left out too.
     * Reads the names and emails from the accounts, so a changed email is always searched.*/
    @Override
    public List<Account> searchAccounts(String query, Account searcher) {
        String wanted = SearchText.normalize(Objects.requireNonNull(query, "query"));
        String searcherId = searcher == null ? null : searcher.getId();
        return accounts.values().stream()
                .filter(account -> !account.getId().equals(searcherId))
                .filter(account -> SearchText.normalize(account.getName()).contains(wanted)
                        || SearchText.normalize(account.getEmail()).contains(wanted))
                .toList();
    }

    @Override
    public Optional<Account> getAccountOf(Profile profile) {
        return accounts.values().stream()
                .filter(account -> account.ownsProfile(profile))
                .findFirst();
    }
}
