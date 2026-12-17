package cse.chalmers.grou05.studentcommunicationapp.model;

import java.util.Locale;

/** How names and other text are compared when searching: ignoring case and surrounding spaces.
 * In one place, so that every search in the app behaves the same.*/
public final class SearchText {
    private SearchText() {}

    // null counts as no text, e.g. an account without an email.
    public static String normalize(String text) {
        return text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
    }
}
