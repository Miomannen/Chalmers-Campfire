package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the markdown that chat apps like Slack and Discord understand. Each line is its own block,
 * like in a chat where Shift + Enter starts a new line.
 * Blocks: # headings, > quotes, - and 1. lists and ``` code blocks.
 * In a line: **bold**, *italic* or _italic_, __underline__ (like in Discord, since markdown has none),
 * ~~strikethrough~~ and `code`. A \ in front of a character shows it as it is.
 * Only reads the text, MarkdownText shows it. That way it can be tested without JavaFX.
 */
final class Markdown {
    private Markdown() {}

    enum Style { BOLD, ITALIC, UNDERLINE, STRIKETHROUGH, CODE }

    // A piece of text that looks the same all the way.
    record Span(String text, Set<Style> styles) {
        Span {
            styles = styles.isEmpty() ? Set.of() : Set.copyOf(styles);
        }
    }

    sealed interface Block {}
    record Paragraph(List<Span> spans) implements Block {}
    record Heading(int level, List<Span> spans) implements Block {}
    record Quote(List<Span> spans) implements Block {}
    // The marker is "•" for - and *, and the number with its dot for numbered lists, e.g. "3.".
    record ListItem(String marker, List<Span> spans) implements Block {}
    record CodeBlock(String code) implements Block {}
    record BlankLine() implements Block {}

    private static final Pattern HEADING = Pattern.compile("^(#{1,3})\\s+(.*)$");
    private static final Pattern QUOTE = Pattern.compile("^>\\s?(.*)$");
    private static final Pattern BULLET = Pattern.compile("^[-*+]\\s+(.*)$");
    private static final Pattern NUMBERED = Pattern.compile("^(\\d{1,9})[.)]\\s+(.*)$");
    private static final String FENCE = "```";
    // The characters a \ can make show as they are.
    private static final String ESCAPABLE = "\\`*_~#>-+.![](){}|";

    static List<Block> parse(String text) {
        List<Block> blocks = new ArrayList<>();
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String stripped = line.strip();
            if (stripped.length() > 2 * FENCE.length() && stripped.startsWith(FENCE) && stripped.endsWith(FENCE)) {
                blocks.add(new CodeBlock(stripped.substring(FENCE.length(), stripped.length() - FENCE.length())));
                continue;
            }
            if (stripped.startsWith(FENCE)) {
                int end = findClosingFence(lines, i + 1);
                if (end >= 0) {
                    blocks.add(codeBlock(lines, i, end));
                    i = end;
                    continue;
                }
            }
            blocks.add(lineBlock(line));
        }
        return blocks;
    }

    private static int findClosingFence(String[] lines, int from) {
        for (int i = from; i < lines.length; i++) {
            if (lines[i].strip().equals(FENCE)) {
                return i;
            }
        }
        return -1;
    }

    // Text right after the opening ``` (e.g. ```java) is the language, which isn't shown.
    private static CodeBlock codeBlock(String[] lines, int start, int end) {
        List<String> code = new ArrayList<>();
        for (int i = start + 1; i < end; i++) {
            code.add(lines[i]);
        }
        return new CodeBlock(String.join("\n", code));
    }

    private static Block lineBlock(String line) {
        if (line.isBlank()) {
            return new BlankLine();
        }
        Matcher heading = HEADING.matcher(line);
        if (heading.matches()) {
            return new Heading(heading.group(1).length(), parseInline(heading.group(2)));
        }
        Matcher quote = QUOTE.matcher(line);
        if (quote.matches()) {
            return new Quote(parseInline(quote.group(1)));
        }
        Matcher bullet = BULLET.matcher(line);
        if (bullet.matches()) {
            return new ListItem("•", parseInline(bullet.group(1)));
        }
        Matcher numbered = NUMBERED.matcher(line);
        if (numbered.matches()) {
            return new ListItem(numbered.group(1) + ".", parseInline(numbered.group(2)));
        }
        return new Paragraph(parseInline(line));
    }

    static List<Span> parseInline(String text) {
        List<Span> spans = new ArrayList<>();
        parseInline(text, EnumSet.noneOf(Style.class), spans);
        return mergeNeighbours(spans);
    }

    private static void parseInline(String text, Set<Style> styles, List<Span> spans) {
        StringBuilder plain = new StringBuilder();
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);

            if (c == '\\' && i + 1 < text.length() && ESCAPABLE.indexOf(text.charAt(i + 1)) >= 0) {
                plain.append(text.charAt(i + 1));
                i += 2;
                continue;
            }

            if (c == '`') {
                int close = text.indexOf('`', i + 1);
                if (close > i + 1) {
                    flush(plain, styles, spans);
                    spans.add(new Span(text.substring(i + 1, close), with(styles, Style.CODE)));
                    i = close + 1;
                    continue;
                }
            }

            String delimiter = delimiterAt(text, i);
            if (delimiter != null) {
                int close = findClose(text, i, delimiter);
                if (close >= 0) {
                    flush(plain, styles, spans);
                    String inner = text.substring(i + delimiter.length(), close);
                    parseInline(inner, with(styles, styleOf(delimiter)), spans);
                    i = close + delimiter.length();
                    continue;
                }
            }

            plain.append(c);
            i++;
        }
        flush(plain, styles, spans);
    }

    private static String delimiterAt(String text, int i) {
        for (String delimiter : List.of("**", "__", "~~", "*", "_")) {
            if (text.startsWith(delimiter, i)) {
                return delimiter;
            }
        }
        return null;
    }

    private static Style styleOf(String delimiter) {
        return switch (delimiter) {
            case "**" -> Style.BOLD;
            case "__" -> Style.UNDERLINE;
            case "~~" -> Style.STRIKETHROUGH;
            default -> Style.ITALIC;
        };
    }

    /**
     * Where the delimiter that opens at {@code open} is closed, or -1 if it isn't.
     * Like in markdown, the text inside can't start or end with a space, so "2 * 3 * 4" stays as it is.
     * _ only counts outside words, so names like snake_case_name aren't made italic.
     */
    private static int findClose(String text, int open, String delimiter) {
        int start = open + delimiter.length();
        if (start >= text.length() || Character.isWhitespace(text.charAt(start))) {
            return -1;
        }
        boolean underscore = delimiter.charAt(0) == '_';
        if (underscore && open > 0 && Character.isLetterOrDigit(text.charAt(open - 1))) {
            return -1;
        }
        int i = start;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (c == '\\') {
                i += 2;
                continue;
            }
            // Code inside, e.g. *see `a*b`*, is skipped so its characters can't close anything.
            if (c == '`') {
                int codeEnd = text.indexOf('`', i + 1);
                if (codeEnd > i + 1) {
                    i = codeEnd + 1;
                    continue;
                }
            }
            if (text.startsWith(delimiter, i) && i > start
                    && !Character.isWhitespace(text.charAt(i - 1))
                    && !(underscore && endsInsideWord(text, i + delimiter.length()))) {
                // A single * or _ is not closed by half of a ** or __: that one opens bold inside.
                boolean single = delimiter.length() == 1;
                if (!single || !text.startsWith(delimiter + delimiter, i)) {
                    return i;
                }
            }
            if (delimiter.length() == 1) {
                String twice = delimiter + delimiter;
                if (text.startsWith(twice, i)) {
                    int innerClose = findClose(text, i, twice);
                    i = innerClose >= 0 ? innerClose + 2 : i + 2;
                    continue;
                }
            }
            i++;
        }
        return -1;
    }

    private static boolean endsInsideWord(String text, int after) {
        return after < text.length() && Character.isLetterOrDigit(text.charAt(after));
    }

    private static Set<Style> with(Set<Style> styles, Style style) {
        EnumSet<Style> result = EnumSet.noneOf(Style.class);
        result.addAll(styles);
        result.add(style);
        return result;
    }

    private static void flush(StringBuilder plain, Set<Style> styles, List<Span> spans) {
        if (!plain.isEmpty()) {
            spans.add(new Span(plain.toString(), styles));
            plain.setLength(0);
        }
    }

    // Pieces next to each other that look the same become one, so the view gets fewer nodes.
    private static List<Span> mergeNeighbours(List<Span> spans) {
        List<Span> merged = new ArrayList<>();
        for (Span span : spans) {
            int last = merged.size() - 1;
            if (last >= 0 && merged.get(last).styles().equals(span.styles())) {
                merged.set(last, new Span(merged.get(last).text() + span.text(), span.styles()));
            } else {
                merged.add(span);
            }
        }
        return merged;
    }
}
