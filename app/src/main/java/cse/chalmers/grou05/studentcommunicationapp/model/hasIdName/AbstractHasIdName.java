package cse.chalmers.grou05.studentcommunicationapp.model.hasIdName;

import java.util.UUID;

public abstract class AbstractHasIdName extends AbstractHasId implements HasIdName {
    protected String name;

    public AbstractHasIdName(String name){
        this.name = checkName(name);
    }

    // for creating object from database
    public AbstractHasIdName(String id, String name){
        super(id);
        this.name = checkName(name);
    }

    @Override
    public String getName(){
        return name;
    }

    // Surrounding spaces are removed, and a name of only spaces isn't allowed.
    @Override
    public void setName(String newName) {
        this.name = checkName(newName);
    }

    // The check*-methods are public so that several changes can be checked before any of them is made
    // (see Model.saveProfileSettings). They throw if the value isn't allowed, otherwise they return it
    // the way it will be stored.
    public static String checkName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Display name can't be empty");
        }
        return name.strip();
    }
}
