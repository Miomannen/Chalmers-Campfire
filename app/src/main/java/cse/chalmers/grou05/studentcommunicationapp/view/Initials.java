package cse.chalmers.grou05.studentcommunicationapp.view;

import java.util.Locale;

/**
 * Makes the short text shown in round icons and avatars, e.g. "IT-sektionen" -> "I" and
 * "Omar Haddad" -> "OH". Only for showing, so it lives in the view.
 */
public final class Initials {
    private static final int MAX_LETTERS = 2;

    private Initials() {}

    // The first character of the first two words, in upper case. "?" if there is nothing to use.
    public static String of(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        StringBuilder initials = new StringBuilder();
        for (String word : name.strip().split("\\s+")) {
            initials.appendCodePoint(word.codePointAt(0));
            if (initials.codePointCount(0, initials.length()) == MAX_LETTERS) {
                break;
            }
        }
        return initials.toString().toUpperCase(Locale.ROOT);
    }
}
