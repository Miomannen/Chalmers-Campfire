package app.src.main.java.cse.chalmers.grou05.studentcommunicationapp.model.users;

import java.util.*;

interface Account {
    String getId();
    String getName();
    void changeName(String newName);

    List<Account> getFriends();
    boolean hasFriend(Account friend);
    Account getFriend(String friendId);
    void addFriend(Account friend);
    void removeFriend(Account friend);
}

public class Profile implements Account {
    private final String id;
    private final User owner;
    private final Workspace workspace;
    private String name;
    private final List<Account> friends = new ArrayList<>();

    Profile(User owner, Workspace workspace, String name) {
        this.id = owner.getID();
        this.owner = owner;
        this.workspace = workspace;
        this.name = name;
    }

    @Override public String getId() { return id; }
    @Override public String getName() { return this.name; }
    @Override public void changeName(String newName) { this.name = newName; }

    @Override public List<Account> getFriends() {
        return List.copyOf(friends);
    }

    @Override 
    public boolean hasFriend(Account friend) {
        return friends.contains(friend);
    }

    @Override 
    public Account getFriend(String friendId) {
        for (Account friends : friends) {
            if (friends.getId().equals(friendId)) {
                return true;
            }
        }
        return false;
    }

    @Override 
    public void addFriend(Account friend) {
        if (!hasFriend((friend))) {
            friends.add(friend);
        }
        throw new IllegalArgumentException("Personen är redan en vän");
    }

    @Override 
    public void removeFriend(Account friend) {
        if (hasFriend(friend)) {
            friends.remove(friend);
        }
        throw new IllegalArgumentException("Personen är inte en vän")
    }

}
