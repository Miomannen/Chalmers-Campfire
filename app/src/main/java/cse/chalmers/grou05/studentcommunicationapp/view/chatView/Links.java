package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the addresses written as they are in a message, e.g. https://chalmers.se or www.chalmers.se,
 * and decides which addresses may be opened: only http and https, so a link can't run something
 * on the computer (like file: or javascript: links could).
 */
final class Links {
    private Links() {}

    private static final Pattern ADDRESS = Pattern.compile("(?i)(?:https?://|www\\.)[^\\s<>\"]+");
    // Characters that usually end the sentence, not the address, e.g. "Look at https://chalmers.se."
    private static final String TRAILING = ".,:;!?'";

    /**
     * The address written at {@code start} in the text, or null if there isn't one that can be opened.
     * Only counts at the start of a word, so e.g. "awww.se" isn't a link.
     */
    static String addressAt(String text, int start) {
        if (start > 0 && Character.isLetterOrDigit(text.charAt(start - 1))) {
            return null;
        }
        Matcher matcher = ADDRESS.matcher(text).region(start, text.length());
        if (!matcher.lookingAt()) {
            return null;
        }
        String written = trimEnd(matcher.group());
        return canOpen(toAddress(written)) ? written : null;
    }

    /** Addresses that start with www. are opened with https.*/
    static String toAddress(String written) {
        return written.regionMatches(true, 0, "www.", 0, 4) ? "https://" + written : written;
    }

    static boolean canOpen(String address) {
        try {
            URI uri = new URI(address);
            String scheme = uri.getScheme();
            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) && uri.getHost() != null;
        } catch (URISyntaxException notAnAddress) {
            return false;
        }
    }

    /** Removes punctuation at the end, and a ")" or "]" that closes a "(" or "[" from before the address,
     * e.g. "(see www.a.se)" or "[see www.a.se]".*/
    private static String trimEnd(String address) {
        int end = address.length();
        while (end > 0) {
            char last = address.charAt(end - 1);
            if (TRAILING.indexOf(last) >= 0
                    || last == ')' && count(address, end, '(') < count(address, end, ')')
                    || last == ']' && count(address, end, '[') < count(address, end, ']')) {
                end--;
            } else {
                break;
            }
        }
        return address.substring(0, end);
    }

    private static int count(String text, int end, char c) {
        int count = 0;
        for (int i = 0; i < end; i++) {
            if (text.charAt(i) == c) {
                count++;
            }
        }
        return count;
    }
}
