package cse.chalmers.grou05.studentcommunicationapp.model.users;

import java.util.List;
import java.util.Optional;

/** Every account in the app, so that other people can be found, e.g. to message them or add them as friends.*/
public interface HandlesAccounts {
    void addAccount(Account account);

    boolean containsAccount(String accountId);

    Account getAccount(String accountId);

    /** Lists the accounts in the order they were added.*/
    List<Account> getAccounts();

    /** Accounts whose name or email contains the query, ignoring case and surrounding spaces.
     * searcher is the one searching, who is never in their own results. An empty query matches everyone else.*/
    List<Account> searchAccounts(String query, Account searcher);

    /**
     * The account a profile belongs to, in any workspace or outside them, e.g. someone clicked in the member list.
     *
     * @return the account, or empty if no account here has the profile
     */
    Optional<Account> getAccountOf(Profile profile);
}
