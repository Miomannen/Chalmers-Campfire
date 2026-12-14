package cse.chalmers.grou05.studentcommunicationapp.view.chatView;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.scene.transform.Shear;

import java.util.List;

/**
 * Shows a message's text with its markdown (see Markdown), one row per block.
 * The text wraps to the width it gets. How it looks is in style.css, under "Markdown in messages".
 */
class MarkdownText extends VBox {
    private static final double ITALIC_SLANT = -0.2;
    private final String source;

    MarkdownText(String source) {
        this.source = source;
        getStyleClass().add("message-text");
        setMinWidth(0);
        setMinHeight(Region.USE_PREF_SIZE);
        for (Markdown.Block block : Markdown.parse(source)) {
            getChildren().add(viewFor(block));
        }
    }

    // The text as it was written, with the markdown characters.
    String getSource() {
        return source;
    }

    private static Node viewFor(Markdown.Block block) {
        return switch (block) {
            case Markdown.Paragraph paragraph -> flow(paragraph.spans(), "md-paragraph");
            case Markdown.Heading heading -> flow(heading.spans(), "md-heading", "md-h" + heading.level());
            case Markdown.Quote quote -> flow(quote.spans(), "md-quote");
            case Markdown.ListItem item -> listItem(item);
            case Markdown.CodeBlock code -> codeBlock(code.code());
            case Markdown.BlankLine blank -> blankLine();
        };
    }

    private static TextFlow flow(List<Markdown.Span> spans, String... styleClasses) {
        TextFlow flow = new TextFlow();
        flow.getStyleClass().add("md-flow");
        flow.getStyleClass().addAll(styleClasses);
        flow.setMinWidth(0);
        for (Markdown.Span span : spans) {
            flow.getChildren().add(spanView(span));
        }
        return flow;
    }

    private static Node spanView(Markdown.Span span) {
        // A Label, since a Text can't have the background that code has.
        if (span.styles().contains(Markdown.Style.CODE)) {
            Label code = new Label(span.text());
            code.getStyleClass().add("md-code");
            code.setMinWidth(Region.USE_PREF_SIZE);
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
        text.setUnderline(span.styles().contains(Markdown.Style.UNDERLINE));
        text.setStrikethrough(span.styles().contains(Markdown.Style.STRIKETHROUGH));
        return text;
    }

    // Comic Sans MS has no italic, and JavaFX then shows the text upright. So the text is slanted
    // here instead, around its baseline so it stays on the line.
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

    // The marker gets its own column, so a long item wraps in line with its text and not under the marker.
    private static HBox listItem(Markdown.ListItem item) {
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
