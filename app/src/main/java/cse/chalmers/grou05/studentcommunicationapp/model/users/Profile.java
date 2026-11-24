package cse.chalmers.grou05.studentcommunicationapp.model.users;

public class Profile {
    private final String id;
    private String name;
    private String title;

    //När profilen skapas är det tänkt att name tas som standard från User klassen Profilen tillhören
    public Profile(String id, String name, String title) {
        this.id = id;
        this.name = name;
        this.title = title;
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
        return this.title;
    }

    public void setTitle(String newTitle) {
        this.title = newTitle;
    }

}
