package no.hal.patience.fx;

import javafx.event.Event;
import javafx.event.EventType;

/** Fired from the piles parent when handling input failed, so any ancestor can show the error. It bubbles up the scene graph. */
public class GameErrorEvent extends Event {

    public static final EventType<GameErrorEvent> GAME_ERROR = new EventType<>(Event.ANY, "GAME_ERROR");

    private final Throwable error;

    public GameErrorEvent(final Throwable error) {
        super(GAME_ERROR);
        this.error = error;
    }

    public Throwable getError() {
        return error;
    }
}
