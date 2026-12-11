package no.hal.patience.fx;

import javafx.event.Event;
import javafx.event.EventType;

/** Fired from the piles parent when a game is finished, so any ancestor can show a message. It bubbles up the scene graph. */
public class GameFinishedEvent extends Event {

    public static final EventType<GameFinishedEvent> GAME_FINISHED = new EventType<>(Event.ANY, "GAME_FINISHED");

    private final boolean won;

    public GameFinishedEvent(final boolean won) {
        super(GAME_FINISHED);
        this.won = won;
    }

    public boolean isWon() {
        return won;
    }
}
