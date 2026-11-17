package app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.model.Users;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.ArrayList;

interface Account {
    String getAccountName();
    void changeAccountName(String newName);

    List<Account> getFriends(); 
    boolean hasFriend(String friendName);
    Account getFriend(String friendName);
    void addFriend(String friendName);
    void removeFriend(Account removeFriend);
}


public class User implements Account{
    
    String name;
    List<Account> allFriends;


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
    public boolean hasFriend(String friendName) {
        return this.allFriends.contains(friendName);
    }

    @Override
    public List<Account> getFriends() {
        return this.allFriends;
    }

    @Override
    public Account getFriend(String friendName) {
        if (hasFriend(friendName)) {
            for (Account friend : this.allFriends) {
                if (friend.getUserName().equals(friendName)) {
                    return friend;
                }
            }
        }
        throw new NoSuchElementException("Ingen vän med namnet " + friendName);
    }

    @Override 
    public void addFriend(String friendName) {
        if (friendName.equals(this.getAccountName())) {
            throw new IllegalArgumentException("Kan inte lägga till sig själv som vän");
        }

        Account friend = AllUsers.getAccount(friendName);

        if (!allFriends.contains(friend)) {
            allFriends.add(friend);
        }

    }



    

    

}

