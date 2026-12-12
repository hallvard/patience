package no.hal.patience.fx;

import javafx.event.Event;
import javafx.event.EventType;

/** Fired at the piles parent of a game to turn the display of the legal moves (as arrows) on or off. */
public class ShowHintsEvent extends Event {

    public static final EventType<ShowHintsEvent> SHOW_HINTS = new EventType<>(Event.ANY, "SHOW_HINTS");

    private final boolean show;

    public ShowHintsEvent(final boolean show) {
        super(SHOW_HINTS);
        this.show = show;
    }

    public boolean isShow() {
        return show;
    }
}
