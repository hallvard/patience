package no.hal.patience.nestor.core;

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
import no.hal.patience.util.SizePredicate;

/**
 * 48 cards are dealt face up in eight columns of six, where the cards in a column have different values, and the last four are the reserve.
 * Only the lowest card of a column is free, and two free cards of the same value are removed. The reserve cards are turned one by one,
 * and the top one can be used as a free card. Done when all the cards have been removed.
 */
public class Nestor extends Patience<Nestor.PileKinds> {

    public static final int COLUMNS = 8, ROWS = 6;

    public enum PileKinds {
        stacks, deck, waste, discard;
    }

    @Override
    public void initPiles() {
        Pile deck;
        List<Pile> stacks;
        do {
            deck = Pile.deck();
            stacks = dealColumns(deck);
        } while (stacks == null);
        // the rest is the reserve, face down
        deck.getAllCards().forEach(card -> card.setFaceDown(true));
        // a column is removed when it is empty, as nothing can be put on it
        putPiles(PileKinds.stacks, stacks, true);
        putPile(PileKinds.deck, deck);
        putPile(PileKinds.waste, Pile.empty());
        putPile(PileKinds.discard, Pile.empty());
    }

    /** Deals row by row, and a card of a value that is already in its column goes to the bottom of the deck. Null if it can't be done. */
    private static List<Pile> dealColumns(final Pile deck) {
        List<List<Card>> columns = new ArrayList<>();
        for (int col = 0; col < COLUMNS; col++) {
            columns.add(new ArrayList<>());
        }
        for (int num = 0; num < COLUMNS * ROWS; num++) {
            List<Card> column = columns.get(num % COLUMNS);
            Card card = null;
            for (int tries = 0; card == null && tries <= deck.getCardCount(); tries++) {
                Card candidate = deck.takeCard();
                if (column.stream().noneMatch(other -> other.getFace() == candidate.getFace())) {
                    card = candidate;
                } else {
                    deck.insertCards(0, List.of(candidate));
                }
            }
            if (card == null) {
                return null;
            }
            column.add(card);
        }
        List<Pile> stacks = new ArrayList<>();
        columns.forEach(column -> stacks.add(Pile.of(column)));
        return stacks;
    }

    private static final CardsPredicate NON_EMPTY = SizePredicate.nonEmpty();
    private static final CardsPredicate SAME_FACE = cards -> cards.get(0).getFace() == cards.get(1).getFace();

    /** Removes the top card of the source together with the top card of the target, if they have the same value. */
    private AbstractMoveCardsOperationRule<PileKinds> pairRule(final PileKinds source, final PileKinds target) {
        return new AbstractMoveCardsOperationRule<PileKinds>(source, target, 1) {
            @Override
            public PilesOperation createPilesOperation(final Pile from, final int cardCount, final Pile to, final int targetPos) {
                return new RemovePairOperation(getPile(PileKinds.discard), from, to);
            }
        }.sourcePreCondition(NON_EMPTY).targetPreCondition(NON_EMPTY).combinedCardsConstraint(SAME_FACE);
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
            pairRule(PileKinds.stacks, PileKinds.stacks), pairRule(PileKinds.waste, PileKinds.stacks), pairRule(PileKinds.stacks, PileKinds.waste),
            dealRule, redealRule
        ));
    }

    @Override
    public Boolean updatePilesOperations() {
        if (getPiles(PileKinds.stacks).isEmpty() && getPile(PileKinds.deck).isEmpty() && getPile(PileKinds.waste).isEmpty()) {
            clearPilesOperationRules();
            return true;
        }
        return super.updatePilesOperations();
    }

    public static void main(String[] args) {
        Nestor nestor = new Nestor();
        nestor.initPiles();
        System.out.println(nestor);
    }
}
