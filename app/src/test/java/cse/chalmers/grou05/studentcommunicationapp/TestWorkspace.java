package cse.chalmers.grou05.studentcommunicationapp;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.Workspace;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;

public class TestWorkspace extends Workspace {
    public TestWorkspace(String name) {
        super(name);
    }

    public TestWorkspace(String id,String name) {
        super(id, name);
    }

    public TestWorkspace(Workspace w) {
        super(w.getId(), w.getName());
        for(Channel c : w.getAllChannels()) {
            addChannel(c);
        }
        for(Profile p: w.getProfiles()){
            addProfile(p);
            for(Channel c : w.getProfileAccess(p)){
                addProfileAccess(p, c);
            }
        }
    }

    public void addChannel(Channel channel){
        super.addChannel(channel);
    }

    public void addProfileAccess(Profile profile, Channel channel){
    super.addProfileAccess(profile, channel);
    }
}
