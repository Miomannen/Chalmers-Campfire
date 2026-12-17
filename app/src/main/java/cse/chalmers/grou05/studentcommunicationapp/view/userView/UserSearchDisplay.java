package cse.chalmers.grou05.studentcommunicationapp.view.userView;

import java.util.List;
import java.util.function.Consumer;

/** The only things UserSearchController needs from the user search.*/
public interface UserSearchDisplay {
    /** Shows the people found, or that no one was found if the list is empty.*/
    void showResults(List<UserSearchResult> results);
    /** Shows no results, only a hint about what to search for. E.g. when the field is empty.*/
    void showHint();
    /** Called with the text every time the search field changes.*/
    void setOnSearch(Consumer<String> handler);
    /** Called with the person's id when a person in the results is clicked, to open their profile.*/
    void setOnOpenPerson(Consumer<String> handler);
    /** Closes the search, e.g. when a profile is opened, since the profile is shown behind it.*/
    void close();
}
