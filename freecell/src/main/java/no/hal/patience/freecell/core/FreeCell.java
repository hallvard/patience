package no.hal.patience.freecell.core;

import java.util.List;

import no.hal.patience.Card;
import no.hal.patience.MoveCardsOperation;
import no.hal.patience.MoveCardsOperationRule;
import no.hal.patience.Patience;
import no.hal.patience.Pile;
import no.hal.patience.PilesOperationRule;
import no.hal.patience.SuitKind;
import no.hal.patience.util.CardsPredicate;
import no.hal.patience.util.FacesPredicate;
import no.hal.patience.util.SizePredicate;
import no.hal.patience.util.SuitsPredicate;

public class FreeCell extends Patience<FreeCell.PileKinds> {
    
    private final Pile[] suits = new Pile[SuitKind.values().length];
    private final Pile[] freeCells = new Pile[4];
    private final Pile[] stacks = new Pile[8];

    public enum PileKinds {
        suits, freeCells, stacks;
    }

    /** How cards are built down on the stacks: on a card of the other color, or, as in Ulrich, of the same suit. */
    public enum Building {
        ALTERNATING_COLORS(SuitsPredicate.alternatingColor()), SAME_SUIT(SuitsPredicate.same());

        private final CardsPredicate suits;

        Building(final CardsPredicate suits) {
            this.suits = suits;
        }

        /** Cards that are one lower than the one before, in the suits of this building. */
        public CardsPredicate sequence() {
            return suits.and(FacesPredicate.decreasing());
        }
    }

    private final Building building;

    public FreeCell() {
        this(Building.ALTERNATING_COLORS);
    }

    public FreeCell(final Building building) {
        this.building = building;
    }

    @Override
    public void initPiles() {
        CardsPredicate suitsConstraint = SuitsPredicate.same().and(FacesPredicate.increasingFrom(1));
        for (var suit : SuitKind.values()) {
            suits[suit.ordinal()] = Pile.empty(suitsConstraint);
        }
        putPiles(PileKinds.suits, suits);

        CardsPredicate freeCellsConstraint = SizePredicate.atMost(1);
        for (int i = 0; i < freeCells.length; i++) {
            freeCells[i] = Pile.empty(freeCellsConstraint);
        }
        putPiles(PileKinds.freeCells, freeCells);

        Pile deck = Pile.deck();
        for (int i = 0; i < stacks.length; i++) {
            List<Card> cards = deck.takeCards((deck.getCardCount() + stacks.length - i - 1) / (stacks.length - i));
            stacks[i] = Pile.of(cards);
        }
        putPiles(PileKinds.stacks, stacks);
    }

    private int getFeeCellsCount() {
        int count = 0;
        for (int i = 0; i < freeCells.length; i++) {
            if (freeCells[i].isEmpty()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public void initPilesOperationRules() {
        super.initPilesOperationRules();
        final CardsPredicate sequence = building.sequence();
        final CardsPredicate movable = sequence.and(CardsPredicate.of(cards -> cards.size() <= getFeeCellsCount() + 1));
        PilesOperationRule<PileKinds> stacksToSuitsRule = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.suits)
                .options(new MoveCardsOperation.Options().reversed());
        PilesOperationRule<PileKinds> freeCellsToSuitsRule = new MoveCardsOperationRule<PileKinds>(PileKinds.freeCells, PileKinds.suits, 1);
        PilesOperationRule<PileKinds> stacksToFreeCellsRule = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.freeCells, 1)
                .targetPreCondition(SizePredicate.empty());
        PilesOperationRule<PileKinds> freeCellsToStacksRule = new MoveCardsOperationRule<PileKinds>(PileKinds.freeCells, PileKinds.stacks, 1)
                .combinedCardsConstraint(sequence);
        PilesOperationRule<PileKinds> stacksToStacksRule = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.stacks, -1)
                .movedCardsConstraint(movable)
                .combinedCardsConstraint(sequence);
        // any card, or a sequence that can be moved, can go to an empty stack
        PilesOperationRule<PileKinds> stacksToEmptyStacksRule = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.stacks)
                .movedCardsConstraint(movable)
                .targetPreCondition(SizePredicate.empty());
        PilesOperationRule<PileKinds> freeCellsToEmptyStacksRule = new MoveCardsOperationRule<PileKinds>(PileKinds.freeCells, PileKinds.stacks, 1)
                .targetPreCondition(SizePredicate.empty());
        addPilesOperationRules(List.of(
            stacksToSuitsRule, freeCellsToSuitsRule,
            stacksToFreeCellsRule, freeCellsToStacksRule,
            stacksToStacksRule, stacksToEmptyStacksRule, freeCellsToEmptyStacksRule
        ));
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
        FreeCell freeCell = new FreeCell();
        freeCell.initPiles();
        System.out.println(freeCell);
    }
}