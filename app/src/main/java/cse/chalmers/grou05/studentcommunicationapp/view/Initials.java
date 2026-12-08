package cse.chalmers.grou05.studentcommunicationapp.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Makes the short texts shown in avatars ("Omar Haddad" -> "OH") and workspace icons
 * ("Chalmers Ballong Corps" -> "CBC"). Only for showing, so it lives in the view.
 */
public final class Initials {
    private static final int MAX_LETTERS = 2;
    private static final int WORKSPACE_LETTERS = 3;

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

    // Always three letters, like server icons in Discord, so fewer workspaces get the same icon:
    // one word: its first three letters ("Chalmers" -> "CHA"),
    // two words: two letters from the first and one from the second ("Chalmers Studentkår" -> "CHS"),
    // three or more: the first letter of the first three ("Chalmers Cortège Committee" -> "CCC").
    // Only letters and digits count, so "IT-sektionen" -> "ITS". Shorter if the name has fewer letters.
    public static String forWorkspace(String name) {
        List<String> words = new ArrayList<>();
        if (name != null) {
            for (String word : name.strip().split("\\s+")) {
                String lettersAndDigits = word.replaceAll("[^\\p{L}\\p{N}]", "");
                if (!lettersAndDigits.isEmpty()) {
                    words.add(lettersAndDigits);
                }
            }
        }
        String initials = switch (words.size()) {
            case 0 -> "?";
            case 1 -> firstCodePoints(words.get(0), WORKSPACE_LETTERS);
            case 2 -> firstCodePoints(words.get(0), 2) + firstCodePoints(words.get(1), 1);
            default -> firstCodePoints(words.get(0), 1) + firstCodePoints(words.get(1), 1)
                    + firstCodePoints(words.get(2), 1);
        };
        return initials.toUpperCase(Locale.ROOT);
    }

    private static String firstCodePoints(String word, int count) {
        int end = word.offsetByCodePoints(0, Math.min(count, word.codePointCount(0, word.length())));
        return word.substring(0, end);
    }
}
