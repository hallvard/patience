package no.hal.patience.twodownoneup.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import no.hal.patience.Card;
import no.hal.patience.CardKind;
import no.hal.patience.MoveCardsOperation;
import no.hal.patience.MoveCardsOperationRule;
import no.hal.patience.Patience;
import no.hal.patience.Pile;
import no.hal.patience.PilesOperationRule;
import no.hal.patience.Redealable;
import no.hal.patience.SuitKind;
import no.hal.patience.util.CardsPredicate;
import no.hal.patience.util.FacesPredicate;
import no.hal.patience.util.SuitsPredicate;

public class TwoDownOneUp extends Patience<TwoDownOneUp.PileKinds> implements Redealable {
    
    private static int CARDS_PR_STACK = 3;

    private final Pile[] suits = new Pile[SuitKind.values().length];
    private final Pile[] stacks = new Pile[(CardKind.values().length + CARDS_PR_STACK - 1) / CARDS_PR_STACK];

    public enum PileKinds {
        suits, stacks;
    }

    @Override
    public void initPiles() {
        CardsPredicate constraint = SuitsPredicate.same().and(FacesPredicate.increasingFrom(1));
        for (var suit : SuitKind.values()) {
            suits[suit.ordinal()] = Pile.empty(constraint);
        }
        putPiles(PileKinds.suits, Arrays.asList(suits));
        
        Pile deck = Pile.deck();
        for (int i = 0; i < stacks.length; i++) {
            List<Card> cards = deck.takeCards(CARDS_PR_STACK);
            for (int j = 0; j < cards.size() - 1; j++) {
                cards.get(j).setFaceDown(true);
            }
            stacks[i] = Pile.of(cards);
        }
        // a stack without cards is removed, and put back when the cards are dealt again
        putPiles(PileKinds.stacks, Arrays.asList(stacks), true);
    }

    private int redealsLeft = 2;

    @Override
    public int getRedealsLeft() {
        return redealsLeft;
    }

    /** The cards on the stacks are shuffled and dealt again, three on each stack, with the top card face up. */
    @Override
    public boolean redeal() {
        List<Card> cards = new ArrayList<>();
        for (Pile stack : stacks) {
            cards.addAll(stack.takeCards(stack.getCardCount()));
        }
        Collections.shuffle(cards);
        for (Pile stack : stacks) {
            List<Card> stackCards = new ArrayList<>(cards.subList(0, Math.min(CARDS_PR_STACK, cards.size())));
            cards.subList(0, stackCards.size()).clear();
            for (int i = 0; i < stackCards.size(); i++) {
                stackCards.get(i).setFaceDown(i < stackCards.size() - 1);
            }
            stack.addCards(stackCards);
        }
        setPiles(PileKinds.stacks, Arrays.stream(stacks).filter(stack -> ! stack.isEmpty()).toList());
        redealsLeft--;
        return true;
    }

    private PilesOperationRule<PileKinds> stacksToSuitsRule = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.suits)
            .options(new MoveCardsOperation.Options().reversed().autoRevealTopCard())
            .movedCardsConstraint(CardsPredicate.faceUp());
    private PilesOperationRule<PileKinds> stacksToStacksRule1 = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.stacks)
            .options(new MoveCardsOperation.Options().reversed().autoRevealTopCard())
            .movedCardsConstraint(CardsPredicate.faceUp().and(FacesPredicate.increasing()))
            .targetPreCondition(CardsPredicate.faceUp().ofTopCard())
            .combinedCardsConstraint(SuitsPredicate.same().and(FacesPredicate.decreasing()));
    private PilesOperationRule<PileKinds> stacksToStacksRule2 = new MoveCardsOperationRule<PileKinds>(PileKinds.stacks, PileKinds.stacks)
            .options(new MoveCardsOperation.Options().reversed().autoRevealTopCard())
            .movedCardsConstraint(CardsPredicate.faceUp().and(FacesPredicate.decreasing()))
            .targetPreCondition(CardsPredicate.faceUp().ofTopCard())
            .combinedCardsConstraint(SuitsPredicate.same().and(FacesPredicate.increasing()));

    @Override
    public void initPilesOperationRules() {
        super.initPilesOperationRules();
        addPilesOperationRules(List.of(
            stacksToSuitsRule,
            stacksToStacksRule1, stacksToStacksRule2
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
        TwoDownOneUp twoDownOneUp = new TwoDownOneUp();
        twoDownOneUp.initPiles();
        System.out.println(twoDownOneUp);
    }
}