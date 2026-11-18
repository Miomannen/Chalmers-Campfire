package cse.chalmers.grou05.studentcommunicationapp.model.Users;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.ArrayList;

interface Account {
    String getAccountName();
    void changeAccountName(String newName);

    List<Account> getFriends(); 
    boolean hasFriend(Account friend);
    Account getFriend(String friendName);
    void addFriend(Account friend);
    void removeFriend(Account friend);
}

public class User implements Account {
    
    private String name;
    private final List<Account> allFriends;


    public User(String name) {
        this.name = name;
        this.allFriends = new ArrayList<Account>();
    }

    @Override
    public String getAccountName() {
        return this.name;
    }

    @Override
    public void changeAccountName(String newName) {
        this.name = newName;
    }

    @Override
    public boolean hasFriend(Account friend) {
        return allFriends.contains(friend);
    }

    @Override
    public List<Account> getFriends() {
        return List.copyOf(allFriends);
    }

    @Override
    public Account getFriend(String friendName) {
        for (Account friend : this.allFriends) {
            if (friend.getAccountName().equals(friendName)) {
                return friend;
            }
        }
        throw new NoSuchElementException("Ingen vän med namnet " + friendName);
        }

    @Override 
    public void addFriend(Account friend) {
        if (friend.equals(this)) {
            throw new IllegalArgumentException("Du kan inte vara vän med dig själv, din tönt");
        }

        if (this.allFriends.contains(friend)) {
            throw new IllegalArgumentException("Vännen är redan tillagd");
        }

        this.allFriends.add(friend);
    }

    @Override 
    public void removeFriend(Account friend) {
        if (!this.allFriends.remove(friend)) {
            throw new IllegalArgumentException("Kontot finns inte eller så är dessa konton inte vänner");
        }
    }
}
