package no.hal.patience.maja.core;

import java.util.List;

import no.hal.patience.Card;
import no.hal.patience.MoveCardsOperationRule;
import no.hal.patience.Patience;
import no.hal.patience.Pile;
import no.hal.patience.PilesOperationRule;
import no.hal.patience.SuitKind;
import no.hal.patience.util.CardsPredicate;
import no.hal.patience.util.FacesPredicate;
import no.hal.patience.util.SizePredicate;
import no.hal.patience.util.SuitsPredicate;

/**
 * Ten stacks are dealt face up, with 8, 8, 8, 7, 6, 5, 4, 3, 2 and 1 cards, like rows of 10, 9, 8, ... 3 cards laid on top of each other, each row
 * starting at the left. The top card of a stack is free. A free card can go to a suit pile, if it is the next one up in the suit,
 * or on another stack, if it is one lower and has the other colour, or on an empty stack. Only one card is moved at a time.
 * The suit piles are built from ace to king, and the game is done when all the cards are there.
 */
public class Maja extends Patience<Maja.PileKinds> {

    /** The number of cards in each stack. */
    static final int[] STACK_SIZES = { 8, 8, 8, 7, 6, 5, 4, 3, 2, 1 };

    public enum PileKinds {
        suits, stacks;
    }

    @Override
    public void initPiles() {
        CardsPredicate constraint = SuitsPredicate.same().and(FacesPredicate.increasingFrom(1));
        Pile[] suits = new Pile[SuitKind.values().length];
        for (var suit : SuitKind.values()) {
            suits[suit.ordinal()] = Pile.empty(constraint);
        }
        putPiles(PileKinds.suits, suits);

        Pile deck = Pile.deck();
        // a stack that is empty is a place to move a card to, so it stays
        Pile[] stacks = new Pile[STACK_SIZES.length];
        for (int i = 0; i < stacks.length; i++) {
            List<Card> cards = deck.takeCards(STACK_SIZES[i]);
            stacks[i] = Pile.of(cards);
        }
        putPiles(PileKinds.stacks, stacks);
    }

    private final PilesOperationRule<PileKinds> stacksToSuitsRule = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.suits, 1);
    private final PilesOperationRule<PileKinds> stacksToStacksRule = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.stacks, 1)
            .targetPreCondition(SizePredicate.nonEmpty())
            .combinedCardsConstraint(SuitsPredicate.alternatingColor().and(FacesPredicate.decreasing()));
    private final PilesOperationRule<PileKinds> stacksToEmptyStacksRule = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.stacks, 1)
            .targetPreCondition(SizePredicate.empty());

    @Override
    public void initPilesOperationRules() {
        super.initPilesOperationRules();
        addPilesOperationRules(List.of(stacksToSuitsRule, stacksToStacksRule, stacksToEmptyStacksRule));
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
        Maja maja = new Maja();
        maja.initPiles();
        System.out.println(maja);
    }
}
