package cse.chalmers.grou05.studentcommunicationapp.model.users;

public class Profile {
    private final String id;
    private String name;
    private String title;

    //När profilen skapas är det tänkt att name tas som standard från User klassen Profilen tillhören
    public Profile(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public String getTitle() {
        // == null och inte .equals(null), annars kraschar det med NullPointerException när title inte är satt.
        if (this.title == null) {
            return "No title";
        } else {
            return this.title;
        }
    }

    public void setTitle(String newTitle) {
        this.title = newTitle;
    }

}
