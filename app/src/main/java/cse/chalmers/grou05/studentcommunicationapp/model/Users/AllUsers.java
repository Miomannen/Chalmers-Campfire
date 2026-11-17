package app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.model.Users;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

interface ListOfAccounts {
    List<Account> getAccounts();
    boolean containsAccount(String user);
    Account getAccount(String name);
    void addAccount(Account user);
    void removeAccount(Account user);
}

public class AllUsers implements ListOfAccounts {
    
    List<Account> allUsers;

    public AllUsers() {
        this.allUsers = new ArrayList<Account>();
    }

    @Override 
    public List<Account> getAccounts() {
        return this.allUsers;
    }

    @Override 
    public boolean containsAccount(String user) {
        return this.allUsers.contains(user);
    }

    @Override 
    public Account getAccount(String name) {
            for (Account account : this.allUsers) {
                if (account.getAccountName().equals(name)) {
                    return account;
                }
            }
        throw new NoSuchElementException("Ingen användare som heter " + name);
    }

    @Override 
    public void addAccount(Account user) {
        this.allUsers.add(user);
    }

    @Override 
    public void removeAccount(Account user) {
        if (!this.containsAccount(user.getAccountName())) {
            throw new IllegalArgumentException("Användaren finns inte!");
        }
        this.allUsers.remove(user);
    }
    
}
