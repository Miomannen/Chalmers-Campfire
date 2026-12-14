package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import cse.chalmers.grou05.studentcommunicationapp.view.chatView.Markdown.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class MarkdownTest {
    private static Span plain(String text) {
        return new Span(text, Set.of());
    }

    private static Span styled(String text, Style... styles) {
        return new Span(text, Set.of(styles));
    }

    @Test
    public void plainTextStaysAsItIs() {
        assertEquals(List.of(plain("Hello, world!")), Markdown.parseInline("Hello, world!"));
    }

    @Test
    public void boldItalicStrikethroughAndCode() {
        assertEquals(List.of(plain("a "), styled("b", Style.BOLD), plain(" "), styled("c", Style.ITALIC),
                        plain(" "), styled("d", Style.ITALIC), plain(" "), styled("e", Style.STRIKETHROUGH),
                        plain(" "), styled("f", Style.CODE)),
                Markdown.parseInline("a **b** *c* _d_ ~~e~~ `f`"));
    }

    @Test
    public void twoUnderscoresUnderlineAndOneMakesItalic() {
        assertEquals(List.of(styled("under", Style.UNDERLINE), plain(" "), styled("it", Style.ITALIC)),
                Markdown.parseInline("__under__ _it_"));
        assertEquals(List.of(styled("both", Style.UNDERLINE, Style.BOLD)), Markdown.parseInline("__**both**__"));
    }

    @Test
    public void stylesCanBeInsideEachOther() {
        assertEquals(List.of(styled("bold ", Style.BOLD), styled("both", Style.BOLD, Style.ITALIC),
                        styled(" bold", Style.BOLD)),
                Markdown.parseInline("**bold *both* bold**"));
        assertEquals(List.of(styled("it ", Style.ITALIC), styled("both", Style.BOLD, Style.ITALIC)),
                Markdown.parseInline("*it **both***"));
    }

    @Test
    public void markdownInsideCodeIsNotRead() {
        assertEquals(List.of(styled("**not bold**", Style.CODE)), Markdown.parseInline("`**not bold**`"));
    }

    @Test
    public void unclosedOrSpacedMarkersAreJustText() {
        assertEquals(List.of(plain("2 * 3 * 4")), Markdown.parseInline("2 * 3 * 4"));
        assertEquals(List.of(plain("**open")), Markdown.parseInline("**open"));
        assertEquals(List.of(plain("a ` b")), Markdown.parseInline("a ` b"));
    }

    @Test
    public void underscoresInsideWordsAreNotItalic() {
        assertEquals(List.of(plain("my_variable_name")), Markdown.parseInline("my_variable_name"));
    }

    @Test
    public void aBackslashShowsTheCharacterAsItIs() {
        assertEquals(List.of(plain("*not italic*")), Markdown.parseInline("\\*not italic\\*"));
    }

    @Test
    public void everyLineIsItsOwnBlock() {
        List<Block> blocks = Markdown.parse("# Title\n> quoted\n- item\n2. second\nplain\n\nafter");

        assertEquals(List.of(
                new Heading(1, List.of(plain("Title"))),
                new Quote(List.of(plain("quoted"))),
                new ListItem("•", List.of(plain("item"))),
                new ListItem("2.", List.of(plain("second"))),
                new Paragraph(List.of(plain("plain"))),
                new BlankLine(),
                new Paragraph(List.of(plain("after")))), blocks);
    }

    @Test
    public void aBoldLineIsNotAList() {
        assertEquals(List.of(new Paragraph(List.of(styled("bold", Style.BOLD)))), Markdown.parse("**bold**"));
    }

    @Test
    public void codeBlocksKeepTheirLinesAndSkipTheLanguage() {
        List<Block> blocks = Markdown.parse("Look:\n```java\nint x = 1;\n  **y**\n```\ndone");

        assertEquals(List.of(
                new Paragraph(List.of(plain("Look:"))),
                new CodeBlock("int x = 1;\n  **y**"),
                new Paragraph(List.of(plain("done")))), blocks);
    }

    @Test
    public void aCodeBlockOnOneLine() {
        assertEquals(List.of(new CodeBlock("x = 1")), Markdown.parse("```x = 1```"));
    }

    @Test
    public void anUnclosedCodeBlockIsJustText() {
        assertEquals(List.of(new Paragraph(List.of(plain("```"))), new Paragraph(List.of(plain("code")))),
                Markdown.parse("```\ncode"));
    }
}
