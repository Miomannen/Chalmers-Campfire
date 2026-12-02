package cse.chalmers.grou05.studentcommunicationapp.model.chats;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.Channel;
import cse.chalmers.grou05.studentcommunicationapp.model.chats.channel.ChannelAccess;
import cse.chalmers.grou05.studentcommunicationapp.model.users.Profile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class ChannelAccessTests {
    private ChannelAccess channelAccess;
    private Profile alice;
    private Profile bob;
    private Channel publicChannel;
    private Channel privateChannel;


    @BeforeEach
    void setUp() {
        channelAccess = new ChannelAccess();
        alice = new Profile("p1", "Alice");
        bob = new Profile("p2", "Bob");
        publicChannel = new Channel("c1", "general", true);
        privateChannel = new Channel("c2", "secret", false);
    }



    @Test
    void addingProfileDoseNotGiveChannelAccess(){
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfile(bob);

        assertTrue(channelAccess.getProfileAccess(bob).isEmpty());
    }

    @Test
    void addingProfileAccessGivesProfileAccess() {
        channelAccess.addProfile(alice);
        channelAccess.addProfileAccess(alice, publicChannel);

        assertTrue(channelAccess.hasProfileAccess(alice, publicChannel));
    }

    @Test
    void removingChannelRemovesAccessToEveryone() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfileAccess(bob, publicChannel);
        channelAccess.removeChannel(publicChannel);

        assertFalse(channelAccess.hasProfileAccess(alice, publicChannel));
        assertFalse(channelAccess.hasProfileAccess(bob, publicChannel));
    }

    @Test
    void removingProfileDoesntRemoveAccessToOtherChannels() {
        channelAccess.addProfile(alice);
        channelAccess.addProfile(bob);
        channelAccess.addProfileAccess(alice, publicChannel);
        channelAccess.addProfileAccess(bob, publicChannel);
        channelAccess.removeProfile(bob);

        assertTrue(channelAccess.hasProfileAccess(alice, publicChannel));
    }


}
