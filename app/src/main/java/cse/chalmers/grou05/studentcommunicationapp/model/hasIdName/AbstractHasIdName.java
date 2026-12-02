package cse.chalmers.grou05.studentcommunicationapp.model.hasIdName;

public abstract class AbstractHasIdName implements HasIdName{
    private String id;
    protected String name;

    public AbstractHasIdName(String id, String name){
        this.id = id;
        this.name = name;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getname() {
        return name;
    }

    @Override
    public void setName(String newName) {
        name = newName;
    }
}
