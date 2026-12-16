package cse.chalmers.grou05.studentcommunicationapp.model.hasIdName;

import java.util.UUID;

public abstract class AbstractHasId implements HasId{
    private final String id;

    public AbstractHasId(){
        id = UUID.randomUUID().toString();
    }

    // for creating object from database
    public AbstractHasId(String id){
        this.id=id;
    }


    @Override
    public String getId() {
        return id;
    }

    @Override
    public int hashCode(){
        String stringOfThis = this.id +
                this.getClass().toString();
        return stringOfThis.hashCode();
    }

    @Override
    public boolean equals(Object o){
        if (o == null){
            return false;
        }
        if(this == o){
            return true;
        } else if (this.getClass().equals(o.getClass())) {
            HasId otherWithId = (HasId) o;
            return this.getId().equals(otherWithId.getId());
        }
        return false;
    }
}
