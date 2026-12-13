package no.hal.patience.fan.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import no.hal.patience.Card;
import no.hal.patience.CardKind;
import no.hal.patience.MoveCardsOperation;
import no.hal.patience.AbstractMoveCardsOperationRule;
import no.hal.patience.MoveCardsOperationRule;
import no.hal.patience.Patience;
import no.hal.patience.Pile;
import no.hal.patience.PilesOperation;
import no.hal.patience.PilesOperationRule;
import no.hal.patience.Redealable;
import no.hal.patience.SuitKind;
import no.hal.patience.util.CardsPredicate;
import no.hal.patience.util.FacesPredicate;
import no.hal.patience.util.SuitsPredicate;

public class Fan extends Patience<Fan.PileKinds> implements Redealable {
    
    private static int CARDS_PR_FAN = 4;

    private final Pile[] suits = new Pile[SuitKind.values().length];
    private final Pile[] fans = new Pile[(CardKind.values().length + CARDS_PR_FAN - 1) / CARDS_PR_FAN];

    public enum PileKinds {
        suits, fans;
    }

    @Override
    public void initPiles() {
        CardsPredicate constraint = SuitsPredicate.same().and(FacesPredicate.increasingFrom(1));
        for (var suit : SuitKind.values()) {
            suits[suit.ordinal()] = Pile.empty(constraint);
        }
        putPiles(PileKinds.suits, Arrays.asList(suits));
        
        Pile deck = Pile.deck();
        for (int i = 0; i < fans.length; i++) {
            fans[i] = Pile.of(deck.takeCards(CARDS_PR_FAN));
        }
        // a fan without cards is removed, and put back when the cards are dealt again
        putPiles(PileKinds.fans, Arrays.asList(fans), true);
    }

    private int redealsLeft = 2;

    @Override
    public int getRedealsLeft() {
        return redealsLeft;
    }

    /** The cards on the fans are shuffled and dealt again, four on each fan. */
    @Override
    public boolean redeal() {
        List<Card> cards = new ArrayList<>();
        for (Pile fan : fans) {
            cards.addAll(fan.takeCards(fan.getCardCount()));
        }
        Collections.shuffle(cards);
        for (Pile fan : fans) {
            List<Card> fanCards = new ArrayList<>(cards.subList(0, Math.min(CARDS_PR_FAN, cards.size())));
            cards.subList(0, fanCards.size()).clear();
            fan.addCards(fanCards);
        }
        setPiles(PileKinds.fans, Arrays.stream(fans).filter(fan -> ! fan.isEmpty()).toList());
        redealsLeft--;
        return true;
    }

    private PilesOperationRule<PileKinds> fansToSuitsRule = new MoveCardsOperationRule<PileKinds>(PileKinds.fans, PileKinds.suits)
            .options(new MoveCardsOperation.Options().reversed().autoRevealTopCard())
            .movedCardsConstraint(CardsPredicate.faceUp());
    private PilesOperationRule<PileKinds> fansToFansRule1 = new MoveCardsOperationRule<PileKinds>(PileKinds.fans, PileKinds.fans)
            .options(new MoveCardsOperation.Options().reversed().autoRevealTopCard())
            .movedCardsConstraint(CardsPredicate.faceUp().and(FacesPredicate.increasing()))
            .targetPreCondition(CardsPredicate.faceUp().ofTopCard())
            .combinedCardsConstraint(SuitsPredicate.same().and(FacesPredicate.decreasing()));
    private PilesOperationRule<PileKinds> fansToFansRule2 = new MoveCardsOperationRule<PileKinds>(PileKinds.fans, PileKinds.fans)
            .options(new MoveCardsOperation.Options().reversed().autoRevealTopCard())
            .movedCardsConstraint(CardsPredicate.faceUp().and(FacesPredicate.decreasing()))
            .targetPreCondition(CardsPredicate.faceUp().ofTopCard())
            .combinedCardsConstraint(SuitsPredicate.same().and(FacesPredicate.increasing()));

    /**
     * A king on top of a fan can be moved to the bottom of the same fan. It is only found for the bottom position, which a gesture
     * gives, and not when looking for a pile to move to, as in hints and taps.
     */
    private PilesOperationRule<PileKinds> kingToBottomRule = new AbstractMoveCardsOperationRule<PileKinds>(PileKinds.fans, PileKinds.fans, 1) {
        @Override
        public PilesOperation createPilesOperation(final Pile source, final int cardCount, final Pile target, final int targetPos) {
            return new MoveCardsOperation(source, cardCount, target, targetPos);
        }
        // taps look for any target of the cards, which must not find this rule
        @Override
        public PilesOperation accept(final Patience<PileKinds> patience, final Pile source, final int cardCount) {
            return null;
        }
        @Override
        public PilesOperation accept(final Patience<PileKinds> patience, final Pile source, final int cardCount, final Pile target, final int targetPos) {
            return (source == target && targetPos == 0 ? super.accept(patience, source, cardCount, target, targetPos) : null);
        }
    }.movedCardsConstraint(CardsPredicate.faceUp().and(FacesPredicate.sameAs(13)));

    @Override
    public void initPilesOperationRules() {
        super.initPilesOperationRules();
        addPilesOperationRules(List.of(
            fansToSuitsRule,
            fansToFansRule1, fansToFansRule2, kingToBottomRule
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
        Fan twoDownOneUp = new Fan();
        twoDownOneUp.initPiles();
        System.out.println(twoDownOneUp);
    }
}