package cse.chalmers.grou05.studentcommunicationapp.model.users;

public class Profile {
    private final String id;
    private String name;
    private String title;

    // When the profile is created, the name is meant to default to the name from the User the profile belongs to.    public Profile(String id, String name) {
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
        // == null and not .equals(null), otherwise it crashes with a NullPointerException when title isn't set.        if (this.title == null) {
            return "No title";
        } else {
            return this.title;
        }
    }

    public void setTitle(String newTitle) {
        this.title = newTitle;
    }

}
