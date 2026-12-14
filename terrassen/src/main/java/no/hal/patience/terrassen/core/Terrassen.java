package no.hal.patience.terrassen.core;

import java.util.ArrayList;
import java.util.List;

import no.hal.patience.AbstractMoveCardsOperationRule;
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
 * Seven stacks are dealt face up, with 7, 6, 5, 4, 3, 2 and 1 cards, like rows of seven cards laid under each other. The next card from the deck is the
 * base card, and starts a suit pile. The other three cards of its value start the other suit piles, which are all built up in the suit,
 * from king to ace, to thirteen cards each. The top card of a stack is free, and can go to a suit pile, or on a stack, if it is one lower and has the other color.
 * A sequence of cards that is built like that can be moved together, and a stack that is empty takes any card or sequence.
 * When there is nothing more to do, a card from the deck is dealt on each stack. Done when the suit piles are full.
 */
public class Terrassen extends Patience<Terrassen.PileKinds> {

    static final int STACKS = 7;

    public enum PileKinds {
        suits, deck, stacks;
    }

    @Override
    public void initPiles() {
        Pile deck = Pile.deck();
        // the base card is not taken from what is left after the stacks, but it is as random
        Card base = chooseBase(deck);
        // a stack that is empty is a place to move cards to, so it stays
        Pile[] stacks = new Pile[STACKS];
        for (int i = 0; i < stacks.length; i++) {
            stacks[i] = Pile.of(deck.takeCards(STACKS - i));
        }
        putPiles(PileKinds.stacks, stacks);

        final int baseFace = base.getFace();
        // the cards in a suit pile are of one suit, and go up from the base value, to the king and on from the ace
        CardsPredicate suitConstraint = cards -> {
            for (int i = 0; i < cards.size(); i++) {
                if (i == 0 ? cards.get(0).getFace() != baseFace
                    : cards.get(i).getSuit() != cards.get(i - 1).getSuit() || cards.get(i).getFace() != cards.get(i - 1).getFace() % 13 + 1) {
                    return false;
                }
            }
            return true;
        };
        Pile[] suits = new Pile[SuitKind.values().length];
        for (var suit : SuitKind.values()) {
            suits[suit.ordinal()] = Pile.empty(suitConstraint);
        }
        suits[base.getSuit().ordinal()].addCards(List.of(base));
        putPiles(PileKinds.suits, suits);

        deck.getAllCards().forEach(card -> card.setFaceDown(true));
        putPile(PileKinds.deck, deck);
    }

    /** The base card is the next one from the deck. */
    protected Card chooseBase(final Pile deck) {
        return deck.takeCard();
    }

    private static final CardsPredicate SEQUENCE = SuitsPredicate.alternatingColor().and(FacesPredicate.decreasing());

    private final PilesOperationRule<PileKinds> stacksToSuitsRule = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.suits, 1);
    private final PilesOperationRule<PileKinds> stacksToStacksRule = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.stacks)
            .movedCardsConstraint(SEQUENCE)
            .targetPreCondition(SizePredicate.nonEmpty())
            .combinedCardsConstraint(SEQUENCE);
    private final PilesOperationRule<PileKinds> stacksToEmptyStacksRule = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.stacks)
            .movedCardsConstraint(SEQUENCE)
            .targetPreCondition(SizePredicate.empty());

    /** Deals a card from the deck on each of the stacks, which is done by tapping the deck, and not by moving cards from it. */
    private final PilesOperationRule<PileKinds> dealRule = new AbstractMoveCardsOperationRule<PileKinds>(PileKinds.deck, PileKinds.stacks, 1) {
        @Override
        public PilesOperation createPilesOperation(final Pile deck, final int cardCount, final Pile target, final int targetPos) {
            return new PilesOperation() {
                @Override
                public boolean canApply() {
                    return ! deck.isEmpty();
                }
                @Override
                public void apply() {
                    for (Pile stack : new ArrayList<>(getPiles(PileKinds.stacks))) {
                        if (! deck.isEmpty()) {
                            List<Card> cards = deck.takeCards(1);
                            cards.forEach(card -> card.setFaceDown(false));
                            stack.addCards(cards);
                        }
                    }
                }
            };
        }
        @Override
        public PilesOperation accept(final Patience<PileKinds> patience, final Pile source, final int cardCount, final Pile target, final int targetPos) {
            return null;
        }
    }.sourcePreCondition(SizePredicate.nonEmpty());

    @Override
    public void initPilesOperationRules() {
        super.initPilesOperationRules();
        addPilesOperationRules(List.of(stacksToSuitsRule, stacksToStacksRule, stacksToEmptyStacksRule, dealRule));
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
        Terrassen terrassen = new Terrassen();
        terrassen.initPiles();
        System.out.println(terrassen);
    }
}
