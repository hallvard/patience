package no.hal.patience;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

public class PerformOperationTest {

    enum Kinds { a, b }

    private static class TestGame extends Patience<Kinds> {
        Pile a, b;
        @Override
        public void initPiles() {
            a = Pile.of(Card.cards("S1", "S2", "S3"));
            b = Pile.empty();
            putPile(Kinds.a, a);
            putPile(Kinds.b, b);
        }
    }

    @Test
    public void anOperationThatFailsHalfwayLeavesThePilesAsTheyWere() {
        TestGame game = new TestGame();
        game.initPiles();
        List<Card> before = game.a.getAllCards();
        PilesOperation failing = new PilesOperation() {
            @Override
            public boolean canApply() {
                return true;
            }
            @Override
            public void apply() {
                // the cards are removed, turned, and then adding them fails
                var moved = game.a.takeCards(2);
                moved.forEach(Card::turn);
                throw new IllegalStateException("failed after the cards were removed");
            }
        };
        assertThrows(IllegalStateException.class, () -> game.performPilesOperation(failing));
        assertEquals(before, game.a.getAllCards());
        assertEquals(0, game.b.getCardCount());
        assertEquals(false, game.a.getTopCard().isFaceDown());
        assertEquals(false, game.a.getAllCards().get(1).isFaceDown());
    }
}
