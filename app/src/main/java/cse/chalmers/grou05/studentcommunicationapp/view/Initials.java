package cse.chalmers.grou05.studentcommunicationapp.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The short texts in avatars ("Omar Haddad" -> "OH") and workspace icons ("Chalmers Ballong Corps" -> "CBC").*/
public final class Initials {
    private static final int MAX_LETTERS = 2;
    private static final int WORKSPACE_LETTERS = 3;

    private Initials() {}

    // "?" if there is nothing to use.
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

    /** Three letters, so fewer workspaces get the same icon: "Chalmers" -> "CHA",
     * "Chalmers Studentkår" -> "CHS", "Chalmers Cortège Committee" -> "CCC", "IT-sektionen" -> "ITS".*/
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
