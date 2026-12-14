package no.hal.patience.arresten.core;

import java.util.ArrayList;
import java.util.List;

import no.hal.patience.Card;
import no.hal.patience.MoveCardsOperationRule;
import no.hal.patience.Patience;
import no.hal.patience.Pile;
import no.hal.patience.PilesOperation;
import no.hal.patience.PilesOperationRule;
import no.hal.patience.SuitKind;
import no.hal.patience.util.CardsPredicate;
import no.hal.patience.util.FacesPredicate;
import no.hal.patience.util.SizePredicate;
import no.hal.patience.util.SuitsPredicate;

/**
 * Five rows of cards, each in two halves with the aces between them, and the arrest above the aces. The cards of a half are in a stack,
 * where the outermost card, which is the top card, is free. A free card can go on a suit pile, if it is the next one up from the ace, and on another free card,
 * if it is one lower, whatever the suit, or, in the easier variant, also one higher. Any free card can also go to the arrest, which holds one card.
 * The card in the arrest is free when the top row has no cards on its left or no cards on its right, which makes the card outermost in the row.
 * A stack that is empty is gone, since nothing can go there. Done when all the suit piles are full.
 */
public class Arresten extends Patience<Arresten.PileKinds> {

    static final int ROWS = 5;
    static final int[] LEFT_SIZES = { 5, 5, 5, 5, 5 }, RIGHT_SIZES = { 5, 5, 5, 4, 4 };

    public enum PileKinds {
        suits, left, right, arrest;
    }

    private final boolean upAndDown;
    private Pile[] leftPiles, rightPiles;

    public Arresten() {
        this(false);
    }

    /** If upAndDown is true, a card can also go on a card that is one lower, which makes the game easier. */
    public Arresten(final boolean upAndDown) {
        this.upAndDown = upAndDown;
    }

    @Override
    public void initPiles() {
        Pile deck = Pile.deck();
        Pile[] suits = new Pile[SuitKind.values().length];
        for (var suit : SuitKind.values()) {
            suits[suit.ordinal()] = Pile.empty(SuitsPredicate.same().and(FacesPredicate.increasingFrom(1)));
        }
        for (Card ace : deck.takeCards(card -> card.getFace() == 1)) {
            suits[ace.getSuit().ordinal()].addCards(List.of(ace));
        }
        putPiles(PileKinds.suits, suits);

        // a stack that is empty is gone, since nothing can be put on it
        leftPiles = new Pile[ROWS];
        rightPiles = new Pile[ROWS];
        for (int row = 0; row < ROWS; row++) {
            leftPiles[row] = Pile.of(deck.takeCards(LEFT_SIZES[row]));
            rightPiles[row] = Pile.of(deck.takeCards(RIGHT_SIZES[row]));
        }
        putPiles(PileKinds.left, java.util.Arrays.asList(leftPiles), true);
        putPiles(PileKinds.right, java.util.Arrays.asList(rightPiles), true);
        putPile(PileKinds.arrest, Pile.empty(SizePredicate.atMost(1)));
    }

    /** The row, from the top, of a stack, also when it has been removed. */
    public int rowOf(final Pile pile) {
        for (int row = 0; row < ROWS; row++) {
            if (leftPiles[row] == pile || rightPiles[row] == pile) {
                return row;
            }
        }
        return -1;
    }

    /** The card in the arrest is outermost, and can be moved, when one side of the top row is empty. */
    boolean arrestIsFree() {
        return ! getPile(PileKinds.arrest).isEmpty() && (leftPiles[0].isEmpty() || rightPiles[0].isEmpty());
    }

    private CardsPredicate building() {
        return (upAndDown ? FacesPredicate.decreasing().or(FacesPredicate.increasing()) : FacesPredicate.decreasing());
    }

    /** Moves from the arrest, which is only allowed when the card in it is free. */
    private class ArrestMoveRule extends MoveCardsOperationRule<PileKinds> {
        ArrestMoveRule(final PileKinds target) {
            super(PileKinds.arrest, target, 1);
        }
        @Override
        public PilesOperation accept(final Patience<PileKinds> patience, final Pile source, final int cardCount) {
            return (arrestIsFree() ? super.accept(patience, source, cardCount) : null);
        }
        @Override
        public PilesOperation accept(final Patience<PileKinds> patience, final Pile source, final int cardCount, final Pile target, final int targetPos) {
            return (arrestIsFree() ? super.accept(patience, source, cardCount, target, targetPos) : null);
        }
    }

    /** Moves to the arrest, which is only done by moving the card there, and not as the move a tap finds. */
    private static class ToArrestRule extends MoveCardsOperationRule<PileKinds> {
        ToArrestRule(final PileKinds source) {
            super(source, PileKinds.arrest, 1);
        }
        @Override
        public PilesOperation accept(final Patience<PileKinds> patience, final Pile source, final int cardCount) {
            return null;
        }
    }

    @Override
    public void initPilesOperationRules() {
        super.initPilesOperationRules();
        List<PilesOperationRule<PileKinds>> rules = new ArrayList<>();
        PileKinds[] sides = { PileKinds.left, PileKinds.right };
        for (PileKinds from : sides) {
            rules.add(new MoveCardsOperationRule<PileKinds>(from, PileKinds.suits, 1));
        }
        rules.add(new ArrestMoveRule(PileKinds.suits));
        for (PileKinds from : sides) {
            for (PileKinds to : sides) {
                rules.add(new MoveCardsOperationRule<PileKinds>(from, to, 1)
                    .targetPreCondition(SizePredicate.nonEmpty())
                    .combinedCardsConstraint(building()));
            }
        }
        for (PileKinds to : sides) {
            rules.add(new ArrestMoveRule(to).targetPreCondition(SizePredicate.nonEmpty()).combinedCardsConstraint(building()));
        }
        for (PileKinds from : sides) {
            rules.add(new ToArrestRule(from).targetPreCondition(SizePredicate.empty()));
        }
        addPilesOperationRules(rules);
    }

    @Override
    public Boolean updatePilesOperations() {
        if (everyCardCount(count -> count == 13, PileKinds.suits)) {
            clearPilesOperationRules();
            return true;
        }
        return super.updatePilesOperations();
    }

    public static void main(String[] args) {
        Arresten arresten = new Arresten();
        arresten.initPiles();
        System.out.println(arresten);
    }
}
