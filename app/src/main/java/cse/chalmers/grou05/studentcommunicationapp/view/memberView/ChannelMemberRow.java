package cse.chalmers.grou05.studentcommunicationapp.view.memberView;

import java.util.List;

/**
 * One member in the member list: the profile's id, so that it can be opened,
 * the display name, the titles and whether they are an admin.
 * Plain text, decided by the controller, so the view only shows it.
 */
public record ChannelMemberRow(String id, String name, List<String> titles, boolean admin) {
    public ChannelMemberRow {
        titles = List.copyOf(titles);
    }
}
