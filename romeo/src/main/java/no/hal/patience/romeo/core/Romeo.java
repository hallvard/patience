package no.hal.patience.romeo.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import no.hal.patience.AbstractMoveCardsOperationRule;
import no.hal.patience.Card;
import no.hal.patience.MoveCardsOperation;
import no.hal.patience.MoveCardsOperationRule;
import no.hal.patience.Patience;
import no.hal.patience.Pile;
import no.hal.patience.PilesOperationRule;
import no.hal.patience.PilesOperation;
import no.hal.patience.SuitKind;
import no.hal.patience.util.CardsPredicate;
import no.hal.patience.util.FacesPredicate;
import no.hal.patience.util.SizePredicate;
import no.hal.patience.util.SuitsPredicate;

/**
 * Two decks. The aces and kings of one deck start eight suit piles: the aces are built up in the suit to the king, and the kings down in the suit
 * to the ace. The rest of the cards are shuffled together, and eight of them are the helper piles, which can be built on one card at a time,
 * up or down by one in the same suit, and can be moved to an empty place. The other cards are turned one at a time on the waste pile, and the top
 * card can be played like a free card. Tapping the empty deck turns the waste over onto it, to deal again. Done when all the cards are in the eight suit piles.
 */
public class Romeo extends Patience<Romeo.PileKinds> {

    static final int HELPERS = 8;

    public enum PileKinds {
        up, down, helpers, deck, waste;
    }

    @Override
    public void initPiles() {
        Pile first = Pile.deck();
        List<Card> aces = first.takeCards(card -> card.getFace() == 1);
        List<Card> kings = first.takeCards(card -> card.getFace() == 13);
        List<Card> rest = new ArrayList<>(first.getAllCards());
        rest.addAll(Pile.deck().getAllCards());
        Collections.shuffle(rest);

        CardsPredicate upConstraint = SuitsPredicate.same().and(FacesPredicate.increasingFrom(1));
        CardsPredicate downConstraint = SuitsPredicate.same().and(FacesPredicate.decreasingFrom(13));
        Pile[] up = new Pile[aces.size()], down = new Pile[kings.size()];
        for (int i = 0; i < up.length; i++) {
            up[i] = Pile.empty(upConstraint);
            up[i].addCards(List.of(aces.get(i)));
            down[i] = Pile.empty(downConstraint);
            down[i].addCards(List.of(kings.get(i)));
        }
        putPiles(PileKinds.up, up);
        putPiles(PileKinds.down, down);

        // an empty helper place is somewhere to put a card, so it stays
        Pile[] helpers = new Pile[HELPERS];
        for (int i = 0; i < helpers.length; i++) {
            helpers[i] = Pile.of(rest.remove(rest.size() - 1));
        }
        putPiles(PileKinds.helpers, helpers);

        Pile deck = Pile.of(rest);
        deck.getAllCards().forEach(card -> card.setFaceDown(true));
        putPile(PileKinds.deck, deck);
        putPile(PileKinds.waste, Pile.empty());
    }

    private static final CardsPredicate NEXT_IN_THE_SUIT = SuitsPredicate.same().and(FacesPredicate.decreasing().or(FacesPredicate.increasing()));

    /** A rule that is not used for the move a tap finds, as a card is only moved to an empty place by moving it there. */
    private static class NotForTapsRule extends MoveCardsOperationRule<PileKinds> {
        NotForTapsRule(final PileKinds source, final PileKinds target) {
            super(source, target, 1);
        }
        @Override
        public PilesOperation accept(final Patience<PileKinds> patience, final Pile source, final int cardCount) {
            return null;
        }
    }

    /** Tapping the empty deck turns the waste over onto it, so the cards are dealt again in the same order. */
    private AbstractMoveCardsOperationRule<PileKinds> redealRule() {
        return new AbstractMoveCardsOperationRule<PileKinds>(PileKinds.waste, PileKinds.deck, -1) {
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
                        Collections.reverse(cards);
                        cards.forEach(card -> card.setFaceDown(true));
                        to.addCards(cards);
                    }
                };
            }
        }.sourcePreCondition(SizePredicate.nonEmpty()).targetPreCondition(SizePredicate.empty());
    }

    @Override
    public void initPilesOperationRules() {
        super.initPilesOperationRules();
        List<PilesOperationRule<PileKinds>> rules = new ArrayList<>();
        PileKinds[] sources = { PileKinds.helpers, PileKinds.waste };
        for (PileKinds from : sources) {
            rules.add(new MoveCardsOperationRule<PileKinds>(from, PileKinds.up, 1));
            rules.add(new MoveCardsOperationRule<PileKinds>(from, PileKinds.down, 1));
        }
        for (PileKinds from : sources) {
            rules.add(new MoveCardsOperationRule<PileKinds>(from, PileKinds.helpers, 1)
                .targetPreCondition(SizePredicate.nonEmpty())
                .combinedCardsConstraint(NEXT_IN_THE_SUIT));
        }
        rules.add(new MoveCardsOperationRule<PileKinds>(PileKinds.waste, PileKinds.helpers, 1).targetPreCondition(SizePredicate.empty()));
        rules.add(new NotForTapsRule(PileKinds.helpers, PileKinds.helpers).targetPreCondition(SizePredicate.empty()));
        rules.add(new MoveCardsOperationRule<PileKinds>(PileKinds.deck, PileKinds.waste, 1)
            .options(new MoveCardsOperation.Options().turning()));
        rules.add(redealRule());
        addPilesOperationRules(rules);
    }

    @Override
    public Boolean updatePilesOperations() {
        if (everyCardCount(count -> count == 13, PileKinds.up) && everyCardCount(count -> count == 13, PileKinds.down)) {
            clearPilesOperationRules();
            return true;
        }
        return super.updatePilesOperations();
    }

    public static void main(String[] args) {
        Romeo romeo = new Romeo();
        romeo.initPiles();
        System.out.println(romeo);
    }
}
