package cse.chalmers.grou05.studentcommunicationapp.view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

/**
 * Shows some content in a card on top of the app, in the same window, like dialogs in Discord or Slack.
 * What's behind is darkened and disabled. Closes on a click outside the card, Esc and the close button.
 */
public class ModalOverlay extends StackPane {
    /** Kept free around the card when the window is too low for all of it.*/
    private static final double MARGIN = 48;
    private static final double CORNER_RADIUS = 16;

    private final Node behind;
    private final StackPane card;
    /** What had the focus before opening, so it gets it back when closing.*/
    private Node focusBeforeOpening;

    /** behind is what the backdrop covers.*/
    public ModalOverlay(Region content, Node behind) {
        this.behind = behind;

        Region backdrop = new Region();
        backdrop.getStyleClass().add("modal-backdrop");
        backdrop.setOnMouseClicked(event -> close());

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Button closeButton = new Button("×");
        closeButton.getStyleClass().add("modal-close");
        closeButton.setTooltip(new Tooltip("Close (Esc)"));
        closeButton.setOnAction(event -> close());
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);

        card = new StackPane(scroll, closeButton);
        card.getStyleClass().add("modal-card");
        // The height is set in layoutChildren.
        card.setMaxWidth(Region.USE_PREF_SIZE);
        card.setClip(roundedCorners(card));

        // A filter, so Esc closes the card wherever in it the focus is.
        addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                close();
                event.consume();
            }
        });

        getChildren().addAll(backdrop, card);
        setVisible(false);
    }

    /** The card is as tall as its content, but never taller than the window: then it scrolls.*/
    @Override
    protected void layoutChildren() {
        double contentHeight = card.prefHeight(card.prefWidth(-1));
        card.setMaxHeight(Math.max(0, Math.min(contentHeight, getHeight() - MARGIN)));
        super.layoutChildren();
    }

    public boolean isOpen() {
        return isVisible();
    }

    public void open() {
        if (isOpen()) {
            return;
        }
        focusBeforeOpening = getScene() == null ? null : getScene().getFocusOwner();
        behind.setDisable(true);
        setVisible(true);
        requestFocus();
    }

    public void close() {
        if (!isOpen()) {
            return;
        }
        setVisible(false);
        behind.setDisable(false);
        if (focusBeforeOpening != null && focusBeforeOpening.getScene() == getScene()) {
            focusBeforeOpening.requestFocus();
        }
        focusBeforeOpening = null;
    }

    /** Keeps the rounded corners also for content that is scrolled under the card's edge.*/
    private static Rectangle roundedCorners(Region card) {
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(card.widthProperty());
        clip.heightProperty().bind(card.heightProperty());
        clip.setArcWidth(CORNER_RADIUS * 2);
        clip.setArcHeight(CORNER_RADIUS * 2);
        return clip;
    }
}
