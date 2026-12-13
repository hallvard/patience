package no.hal.patience.castle.core;

import java.util.ArrayList;
import java.util.List;

import no.hal.patience.AbstractMoveCardsOperationRule;
import no.hal.patience.Card;
import no.hal.patience.MoveCardsOperation;
import no.hal.patience.MoveCardsOperationRule;
import no.hal.patience.Patience;
import no.hal.patience.Pile;
import no.hal.patience.PilesOperation;
import no.hal.patience.PilesOperationRule;
import no.hal.patience.util.CardsPredicate;
import no.hal.patience.util.FacesPredicate;
import no.hal.patience.util.SizePredicate;

/**
 * Seven rows of cards, where row n has n cards and each card is covered by the two cards below it, in the next row.
 * Two uncovered cards that add up to 13 (ace is 1, jack 11, queen 12) are removed, and so is an uncovered king. The cards
 * that are not in the castle are turned one by one, and the top one can be used as an uncovered card. Done when the castle is gone.
 */
public class Castle extends Patience<Castle.PileKinds> {

    public static final int ROWS = 7;

    public enum PileKinds {
        castle, deck, waste, discard;
    }

    // the piles of the castle, row by row, so row r starts at r * (r + 1) / 2
    private final Pile[][] rows = new Pile[ROWS][];

    /** The index in the list of castle piles. */
    public static int index(final int row, final int col) {
        return row * (row + 1) / 2 + col;
    }

    /** The index of a pile of the castle, as in {@link #index(int, int)}, which stays the same when piles are removed. */
    public int indexOf(final Pile pile) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col <= row; col++) {
                if (rows[row][col] == pile) {
                    return index(row, col);
                }
            }
        }
        return -1;
    }

    @Override
    public void initPiles() {
        Pile deck = Pile.deck(true);
        List<Pile> castle = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            rows[row] = new Pile[row + 1];
            for (int col = 0; col <= row; col++) {
                List<Card> cards = deck.takeCards(1);
                // only the bottom row is uncovered
                cards.get(0).setFaceDown(row < ROWS - 1);
                rows[row][col] = Pile.of(cards);
                castle.add(rows[row][col]);
            }
        }
        // a pile is removed when its card is, so the others keep their places by their index
        putPiles(PileKinds.castle, castle, true);
        putPile(PileKinds.deck, deck);
        putPile(PileKinds.waste, Pile.empty());
        putPile(PileKinds.discard, Pile.empty());
    }

    /** Turns the cards that no longer have a card below them, in the two places that cover them. */
    void revealUncoveredCards() {
        for (int row = 0; row < ROWS - 1; row++) {
            for (int col = 0; col <= row; col++) {
                if (rows[row + 1][col].isEmpty() && rows[row + 1][col + 1].isEmpty()) {
                    rows[row][col].revealTopCard();
                }
            }
        }
    }

    private static final CardsPredicate NON_EMPTY = SizePredicate.nonEmpty();
    private static final CardsPredicate TOP_CARD_UP = CardsPredicate.faceUp().ofTopCard();
    private static final CardsPredicate SUM_IS_13 = cards -> cards.stream().mapToInt(Card::getFace).sum() == 13;

    /** Removes a king, which is 13 on its own. */
    private AbstractMoveCardsOperationRule<PileKinds> kingRule(final PileKinds source) {
        return new AbstractMoveCardsOperationRule<PileKinds>(source, PileKinds.discard, 1) {
            @Override
            public PilesOperation createPilesOperation(final Pile from, final int cardCount, final Pile to, final int targetPos) {
                return new RemoveCardsOperation(Castle.this, to, from);
            }
        }.sourcePreCondition(NON_EMPTY).movedCardsConstraint(CardsPredicate.faceUp().and(FacesPredicate.sameAs(13)));
    }

    /** Removes the top card of the source together with the top card of the target, if they are both uncovered and add up to 13. */
    private AbstractMoveCardsOperationRule<PileKinds> pairRule(final PileKinds source, final PileKinds target) {
        return new AbstractMoveCardsOperationRule<PileKinds>(source, target, 1) {
            @Override
            public PilesOperation createPilesOperation(final Pile from, final int cardCount, final Pile to, final int targetPos) {
                return new RemoveCardsOperation(Castle.this, getPile(PileKinds.discard), from, to);
            }
        }.sourcePreCondition(NON_EMPTY).movedCardsConstraint(CardsPredicate.faceUp())
            .targetPreCondition(TOP_CARD_UP).combinedCardsConstraint(SUM_IS_13);
    }

    private final PilesOperationRule<PileKinds> dealRule = new MoveCardsOperationRule<PileKinds>(PileKinds.deck, PileKinds.waste, 1)
            .options(new MoveCardsOperation.Options().turning());

    /** Tapping the empty deck turns the waste over onto it, so the cards are dealt again in the same order. */
    private final PilesOperationRule<PileKinds> redealRule = new AbstractMoveCardsOperationRule<PileKinds>(PileKinds.waste, PileKinds.deck, -1) {
        @Override
        public PilesOperation createPilesOperation(final Pile from, final int cardCount, final Pile to, final int targetPos) {
            return new PilesOperation() {
                @Override
                public boolean canApply() {
                    return to.isEmpty() && ! from.isEmpty();
                }
                @Override
                public void apply() {
                    List<Card> cards = new ArrayList<>(from.takeCards(from.getCardCount()));
                    java.util.Collections.reverse(cards);
                    cards.forEach(card -> card.setFaceDown(true));
                    to.addCards(cards);
                }
            };
        }
    }.sourcePreCondition(NON_EMPTY).targetPreCondition(SizePredicate.empty());

    @Override
    public void initPilesOperationRules() {
        super.initPilesOperationRules();
        addPilesOperationRules(List.of(
            kingRule(PileKinds.castle), kingRule(PileKinds.waste),
            pairRule(PileKinds.castle, PileKinds.castle), pairRule(PileKinds.waste, PileKinds.castle), pairRule(PileKinds.castle, PileKinds.waste),
            dealRule, redealRule
        ));
    }

    @Override
    public Boolean updatePilesOperations() {
        if (everyEmpty(PileKinds.castle)) {
            clearPilesOperationRules();
            return true;
        }
        return super.updatePilesOperations();
    }

    public static void main(String[] args) {
        Castle castle = new Castle();
        castle.initPiles();
        System.out.println(castle);
    }
}
