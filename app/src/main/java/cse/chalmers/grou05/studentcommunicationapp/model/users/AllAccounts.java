package cse.chalmers.grou05.studentcommunicationapp.model.users;

import cse.chalmers.grou05.studentcommunicationapp.model.users.Account;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;


interface ListOfAccounts {
    List<Account> getAccounts();

    boolean containsAccount(String name);
    boolean containsAccount(Account user);
    Account getAccount(String name);
    void addAccount(Account user);
    void removeAccount(Account user);
}

public class AllUsers implements ListOfAccounts {
    
    private final List<Account> allUsers;

    public AllUsers() {
        this.allUsers = new ArrayList<Account>();
    }

    @Override 
    public List<Account> getAccounts() {
        return List.copyOf(allUsers);
    }


    @Override 
    public boolean containsAccount(String name) {
        for (Account account : allUsers) {
            if (account.getAccountName().equals(name)) {
                return true;
            }
        } 
        return false;
    }

    @Override
    public boolean containsAccount(Account user) {
        return allUsers.contains(user);
    }

    @Override 
    public Account getAccount(String name) {
        for (Account account : this.allUsers) {
            if (account.getAccountName().equals(name)) {
                return account;
            }
        }
        throw new NoSuchElementException("No user has the name: " + name);
    }

    @Override 
    public void addAccount(Account user) {

        if (containsAccount(user.getAccountName())) {
            throw new IllegalArgumentException("Name is already taken");
        }
        this.allUsers.add(user);
    }

    @Override 
    public void removeAccount(Account user) {
        if (!allUsers.remove(user)) {
            throw new IllegalArgumentException("The account doesn't exist");
        }
    }
}
