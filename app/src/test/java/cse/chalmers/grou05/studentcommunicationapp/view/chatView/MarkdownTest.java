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

    private static Span link(String text, String address, Style... styles) {
        return new Span(text, Set.of(styles), address);
    }

    @Test
    public void addressesWrittenAsTheyAreAreLinks() {
        assertEquals(List.of(plain("See "), link("https://chalmers.se", "https://chalmers.se"), plain(" now")),
                Markdown.parseInline("See https://chalmers.se now"));
        assertEquals(List.of(link("http://a.se/x?y=1#z", "http://a.se/x?y=1#z")),
                Markdown.parseInline("http://a.se/x?y=1#z"));
    }

    @Test
    public void wwwAddressesOpenWithHttps() {
        assertEquals(List.of(link("www.chalmers.se", "https://www.chalmers.se")),
                Markdown.parseInline("www.chalmers.se"));
    }

    @Test
    public void punctuationAfterAnAddressIsNotPartOfIt() {
        assertEquals(List.of(plain("Go to "), link("https://a.se", "https://a.se"), plain(".")),
                Markdown.parseInline("Go to https://a.se."));
        assertEquals(List.of(plain("("), link("www.a.se", "https://www.a.se"), plain(")")),
                Markdown.parseInline("(www.a.se)"));
        assertEquals(List.of(link("https://en.wikipedia.org/wiki/Java_(language)",
                        "https://en.wikipedia.org/wiki/Java_(language)"), plain("!")),
                Markdown.parseInline("https://en.wikipedia.org/wiki/Java_(language)!"));
        assertEquals(List.of(plain("[see "), link("https://a.se", "https://a.se"), plain("]")),
                Markdown.parseInline("[see https://a.se]"));
    }

    @Test
    public void markdownInsideAnAddressIsNotRead() {
        assertEquals(List.of(link("https://a.se/my_page_name", "https://a.se/my_page_name")),
                Markdown.parseInline("https://a.se/my_page_name"));
    }

    @Test
    public void onlyWholeWordsAreAddresses() {
        assertEquals(List.of(plain("awww.a.se")), Markdown.parseInline("awww.a.se"));
        assertEquals(List.of(plain("https:// and www. alone")), Markdown.parseInline("https:// and www. alone"));
    }

    @Test
    public void aMarkdownLinkShowsItsText() {
        assertEquals(List.of(plain("Read "), link("the course page", "https://chalmers.se/tda367"), plain("!")),
                Markdown.parseInline("Read [the course page](https://chalmers.se/tda367)!"));
    }

    @Test
    public void theTextOfAMarkdownLinkCanHaveStyles() {
        assertEquals(List.of(link("very ", "https://a.se"), link("important", "https://a.se", Style.BOLD)),
                Markdown.parseInline("[very **important**](https://a.se)"));
        assertEquals(List.of(link("bold link", "https://a.se", Style.BOLD)),
                Markdown.parseInline("**[bold link](https://a.se)**"));
    }

    @Test
    public void anAddressInTheTextOfAMarkdownLinkGoesWhereTheLinkGoes() {
        assertEquals(List.of(link("https://bank.se", "https://evil.example")),
                Markdown.parseInline("[https://bank.se](https://evil.example)"));
    }

    @Test
    public void linksThatAreNotHttpOrHttpsAreJustText() {
        assertEquals(List.of(plain("[click](javascript:alert(1))")),
                Markdown.parseInline("[click](javascript:alert(1))"));
        assertEquals(List.of(plain("[file](file:///etc/passwd)")),
                Markdown.parseInline("[file](file:///etc/passwd)"));
        assertEquals(List.of(plain("ftp://a.se and mailto:a@b.se")),
                Markdown.parseInline("ftp://a.se and mailto:a@b.se"));
    }

    @Test
    public void unfinishedMarkdownLinksAreJustText() {
        assertEquals(List.of(plain("[no address]")), Markdown.parseInline("[no address]"));
        // Without a text it isn't a markdown link, but the address is still a link.
        assertEquals(List.of(plain("[]("), link("https://a.se", "https://a.se"), plain(")")),
                Markdown.parseInline("[](https://a.se)"));
        assertEquals(List.of(plain("[spaces](my page)")), Markdown.parseInline("[spaces](my page)"));
    }

    @Test
    public void linksInsideCodeAreNotLinks() {
        assertEquals(List.of(styled("https://a.se", Style.CODE)), Markdown.parseInline("`https://a.se`"));
        assertEquals(List.of(styled("[a](https://a.se)", Style.CODE)), Markdown.parseInline("`[a](https://a.se)`"));
        assertEquals(List.of(new CodeBlock("https://a.se")), Markdown.parse("```\nhttps://a.se\n```"));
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
