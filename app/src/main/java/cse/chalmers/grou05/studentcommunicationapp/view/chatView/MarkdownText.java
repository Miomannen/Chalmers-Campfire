package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.css.PseudoClass;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.scene.transform.Shear;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Shows a message's text with its markdown (see Markdown), one row per block.
 * The text wraps to the width it gets. How it looks is in style.css, under "Markdown in messages".
 * Clicking a link gives its address to the LinkOpener, and hovering it shows the address first,
 * so a link's text can't pretend that it goes somewhere else.
 */
class MarkdownText extends VBox {
    private static final double ITALIC_SLANT = -0.2;
    private static final Duration ADDRESS_DELAY = Duration.millis(300);
    // Set on every piece of a link while the mouse is over any of them, see makeLink.
    private static final PseudoClass LINK_HOVER = PseudoClass.getPseudoClass("link-hover");
    private final String source;
    private final LinkOpener linkOpener;

    MarkdownText(String source, LinkOpener linkOpener) {
        this.source = source;
        this.linkOpener = linkOpener;
        getStyleClass().add("message-text");
        setMinWidth(0);
        setMinHeight(Region.USE_PREF_SIZE);
        for (Markdown.Block block : Markdown.parse(source)) {
            getChildren().add(viewFor(block));
        }
    }

    /** The text as it was written, with the markdown characters.*/
    String getSource() {
        return source;
    }

    private Node viewFor(Markdown.Block block) {
        return switch (block) {
            case Markdown.Paragraph paragraph -> flow(paragraph.spans(), "md-paragraph");
            case Markdown.Heading heading -> flow(heading.spans(), "md-heading", "md-h" + heading.level());
            case Markdown.Quote quote -> flow(quote.spans(), "md-quote");
            case Markdown.ListItem item -> listItem(item);
            case Markdown.CodeBlock code -> codeBlock(code.code());
            case Markdown.BlankLine blank -> blankLine();
        };
    }

    private TextFlow flow(List<Markdown.Span> spans, String... styleClasses) {
        TextFlow flow = new TextFlow();
        flow.getStyleClass().add("md-flow");
        flow.getStyleClass().addAll(styleClasses);
        flow.setMinWidth(0);
        // Pieces next to each other that go to the same address are one link, e.g. [very **important**](...).
        List<Node> link = new ArrayList<>();
        String linkAddress = null;
        for (Markdown.Span span : spans) {
            if (!Objects.equals(span.link(), linkAddress)) {
                makeLink(link, linkAddress);
                link = new ArrayList<>();
                linkAddress = span.link();
            }
            Node view = styledView(span);
            if (linkAddress != null) {
                link.add(view);
            }
            flow.getChildren().add(view);
        }
        makeLink(link, linkAddress);
        return flow;
    }

    private static Node styledView(Markdown.Span span) {
        // A Label, since a Text can't have the background that code has.
        if (span.styles().contains(Markdown.Style.CODE)) {
            Label code = new Label(span.text());
            code.getStyleClass().add("md-code");
            code.setMinWidth(Region.USE_PREF_SIZE);
            code.setUnderline(span.link() != null);
            return code;
        }
        Text text = new Text(span.text());
        text.getStyleClass().add("md-text");
        if (span.styles().contains(Markdown.Style.BOLD)) {
            text.getStyleClass().add("md-bold");
        }
        if (span.styles().contains(Markdown.Style.ITALIC)) {
            text.getStyleClass().add("md-italic");
            slantIfFontHasNoItalic(text);
        }
        // Links are always underlined, so they can be told apart without seeing the color.
        text.setUnderline(span.link() != null || span.styles().contains(Markdown.Style.UNDERLINE));
        text.setStrikethrough(span.styles().contains(Markdown.Style.STRIKETHROUGH));
        return text;
    }

    /**
     * Makes the pieces of one link clickable. Links are Texts and not Hyperlinks, since a Text wraps
     * like the rest of the line and a Hyperlink doesn't. Hovering one piece marks all of them, so the
     * whole link changes color and not only the piece under the mouse. Does nothing if address is null.
     */
    private void makeLink(List<Node> pieces, String address) {
        if (address == null) {
            return;
        }
        for (Node piece : pieces) {
            piece.getStyleClass().add("md-link");
            piece.setCursor(Cursor.HAND);
            Tooltip shownAddress = new Tooltip(address);
            shownAddress.setShowDelay(ADDRESS_DELAY);
            Tooltip.install(piece, shownAddress);
            piece.setOnMouseEntered(event -> setLinkHover(pieces, true));
            piece.setOnMouseExited(event -> setLinkHover(pieces, false));
            piece.setOnMouseClicked(event -> {
                // Only the first click, so a double click doesn't open the link twice.
                if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 1) {
                    linkOpener.open(address);
                    event.consume();
                }
            });
        }
    }

    private static void setLinkHover(List<Node> pieces, boolean hovered) {
        for (Node piece : pieces) {
            piece.pseudoClassStateChanged(LINK_HOVER, hovered);
        }
    }

    /** If the font has no italic, JavaFX shows the text upright. So the text is slanted
     * here instead, around its baseline so it stays on the line. Trebuchet MS has an italic,
     * so this is only for systems without it, where another font is used.*/
    private static void slantIfFontHasNoItalic(Text text) {
        Shear slant = new Shear();
        text.getTransforms().add(slant);
        text.fontProperty().addListener(observable -> {
            String style = text.getFont().getStyle().toLowerCase();
            boolean hasItalic = style.contains("italic") || style.contains("oblique");
            slant.setX(hasItalic ? 0 : ITALIC_SLANT);
            slant.setPivotY(text.getBaselineOffset());
        });
    }

    /** The marker gets its own column, so a long item wraps in line with its text and not under the marker.*/
    private HBox listItem(Markdown.ListItem item) {
        Text markerText = new Text(item.marker());
        markerText.getStyleClass().add("md-text");
        TextFlow marker = new TextFlow(markerText);
        marker.getStyleClass().addAll("md-flow", "md-list-marker");
        marker.setMinWidth(Region.USE_PREF_SIZE);

        TextFlow text = flow(item.spans(), "md-paragraph");
        HBox.setHgrow(text, Priority.ALWAYS);

        HBox row = new HBox(marker, text);
        row.getStyleClass().add("md-list-item");
        row.setMinWidth(0);
        return row;
    }

    private static Label codeBlock(String code) {
        Label label = new Label(code);
        label.getStyleClass().add("md-code-block");
        label.setWrapText(true);
        label.setMinWidth(0);
        label.setMinHeight(Region.USE_PREF_SIZE);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }

    private static Region blankLine() {
        Region gap = new Region();
        gap.getStyleClass().add("md-blank-line");
        return gap;
    }
}
