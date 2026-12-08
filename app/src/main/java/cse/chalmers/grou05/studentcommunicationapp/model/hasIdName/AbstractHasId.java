package cse.chalmers.grou05.studentcommunicationapp.model.hasIdName;

import java.util.UUID;

public abstract class AbstractHasId implements HasId{
    private final String id;

    public AbstractHasId(){
        id = UUID.randomUUID().toString();
    }

    @Override
    public String getId() {
        return id;
    }
}
