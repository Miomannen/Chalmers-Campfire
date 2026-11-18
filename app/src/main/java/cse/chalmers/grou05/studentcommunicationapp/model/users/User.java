package app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.model.users;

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
        throw new NoSuchElementException("No friend with name: " + friendName);
        }

    @Override 
    public void addFriend(Account friend) {
        if (friend.equals(this)) {
            throw new IllegalArgumentException("You cant be friends with yourself");
        }

        if (this.allFriends.contains(friend)) {
            throw new IllegalArgumentException("You and "+ friend.getAccountName() +" are already friends");
        }

        this.allFriends.add(friend);
    }

    @Override 
    public void removeFriend(Account friend) {
        if (!this.allFriends.remove(friend)) {
            throw new IllegalArgumentException("This account doesn't exist, or they aren't friends");
        }
    }
}
