package no.hal.patience;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

public abstract class Patience<P extends Enum<P>> implements Iterable<Pile> {
    
    private Map<Enum<P>, Collection<Pile>> piless = new HashMap<>();
    private Map<Enum<P>, Pile> piles = new HashMap<>();

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("[" + getClass().getSimpleName() + "\n");
        for (var piles : piless.keySet()) {
            int num = 0;
            for (var pile : piless.get(piles)) {
                builder.append("   " + piles + "." + num + "=" + pile + "\n");
                num++;
            }
        }
        for (var pile : piles.keySet()) {
            builder.append("   " + pile + "=" + piles.get(pile) + "\n");
        }
        builder.append("]");
        return builder.toString();
    }

    protected void putPiles(Enum<P> category, Collection<Pile> piles) {
        this.piless.put(category, piles);
    }
    /**
     * Puts the piles of a category. If removeWhenEmpty is true, a pile of the category is removed from it
     * as soon as an operation has left it without cards, and the listeners are told.
     */
    protected void putPiles(Enum<P> category, Collection<Pile> piles, boolean removeWhenEmpty) {
        if (removeWhenEmpty) {
            this.removeWhenEmpty.add(category);
            this.piless.put(category, new ArrayList<>(piles));
        } else {
            putPiles(category, piles);
        }
    }

    /** Replaces the piles of a category, e.g. when piles that were removed are back, and tells the listeners. */
    protected void setPiles(Enum<P> category, Collection<Pile> piles) {
        this.piless.put(category, removeWhenEmpty.contains(category) ? new ArrayList<>(piles) : piles);
        notifyPilesChanged(category);
    }

    private final Set<Enum<P>> removeWhenEmpty = new HashSet<>();
    private final List<java.util.function.Consumer<Enum<P>>> pilesListeners = new ArrayList<>();

    /** The listener is called with the category when piles have been removed from it or added to it. */
    public void addPilesListener(java.util.function.Consumer<Enum<P>> listener) {
        pilesListeners.add(listener);
    }

    private void notifyPilesChanged(Enum<P> category) {
        new ArrayList<>(pilesListeners).forEach(listener -> listener.accept(category));
    }

    private void removeEmptyPiles() {
        for (Enum<P> category : removeWhenEmpty) {
            if (piless.get(category).removeIf(Pile::isEmpty)) {
                notifyPilesChanged(category);
            }
        }
    }

    protected void putPiles(Enum<P> category, Pile[] piles) {
        putPiles(category, Arrays.asList(piles));
    }

    protected void putPile(Enum<P> name, Pile pile) {
        this.piles.put(name, pile);
    }

    public abstract void initPiles();

    public boolean hasPiles(Enum<P> category) {
        return piless.containsKey(category);
    }

    public Collection<Pile> getPiles(Enum<P> category) {
        if (! piless.containsKey(category)) {
            throw new IllegalArgumentException("The pile category must be one of " + piless.keySet() + ", but was " + category);
        }
        return piless.get(category);
    }

    public boolean hasPile(Enum<P> name) {
        return piles.containsKey(name);
    }

    public Pile getPile(Enum<P> name) {
        if (! piles.containsKey(name)) {
            throw new IllegalArgumentException("The pile name must be one of " + piles.keySet() + ", but was " + name);
        }
        return piles.get(name);
    }

    public Enum<P> getPileKind(Pile pile) {
        for (Enum<P> category : piless.keySet()) {
            if (piless.get(category).contains(pile)) {
                return category;
            }
        }
        for (Enum<P> name : piles.keySet()) {
            if (piles.get(name) == pile) {
                return name;
            }
        }
        return null;
    }

    @Override
    public Iterator<Pile> iterator() {
        var allPiles = new ArrayList<Pile>();
        for (var piles : this.piless.values()) {
            allPiles.addAll(piles);
        }
        allPiles.addAll(piles.values());
        return allPiles.iterator();
    }

    public Collection<Enum<P>> getPileCategories() {
        return Collections.unmodifiableCollection(piless.keySet());
    }

    public Collection<Enum<P>> getPileNames() {
        return Collections.unmodifiableCollection(piles.keySet());
    }

    public Pile getDeck() {
        return null;
    }

    //

    private Collection<PilesOperationRule<P>> pilesOperationRules = null;

    protected void clearPilesOperationRules() {
        if (pilesOperationRules == null) {
            initPilesOperationRules();
        } else {
            pilesOperationRules.clear();
        }
    }

    protected void addPilesOperationRules(Collection<PilesOperationRule<P>> rules) {
        pilesOperationRules.addAll(rules);
    }

    protected void initPilesOperationRules() {
        pilesOperationRules = new ArrayList<>();
    }

    public void updatePiles() {
    }

    /**
     * Update the list of possible operations.
     *
     * @return null if the game can continue, or a boolean indicating success or failure.
     */
    public Boolean updatePilesOperations() {
        if (pilesOperationRules == null) {
            initPilesOperationRules();
        }
        return null;
    }

    //

    protected Collection<Pile> getMoveCardsOperationPiles(Function<AbstractMoveCardsOperationRule<P>, Enum<P>> kind) {
        Collection<Pile> piles = new ArrayList<>();
        for (var rule : pilesOperationRules) {
            if (rule instanceof AbstractMoveCardsOperationRule<P> mcor) {
                var pileKind = kind.apply(mcor);
                if (hasPile(pileKind)) {
                    piles.add(getPile(pileKind));
                } else if (hasPiles(pileKind)) {
                    piles.addAll(getPiles(pileKind));
                }
            }
        }
        return piles;
    }

    public Collection<Pile> getMoveCardsOperationSourcePiles() {
        return getMoveCardsOperationPiles(AbstractMoveCardsOperationRule::getSourcePileKind);
    }

    public Collection<Pile> getMoveCardsOperationTargetPiles() {
        return getMoveCardsOperationPiles(AbstractMoveCardsOperationRule::getTargetPileKind);
    }

    //

    protected PilesOperation findPilesOperation(Function<PilesOperationRule<P>, PilesOperation> fun) {
        for (var rule : pilesOperationRules) {
            PilesOperation op = fun.apply(rule);
            if (op != null) {
                return op;
            }
        }
        return null;
    }

    //

    public PilesOperation findPilesOperation(Pile source, int cardCount) {
        return findPilesOperation(rule -> rule.accept(this, source, cardCount));
    }

    public PilesOperation findPilesOperation(Pile source, int cardCount, Pile target, int targetPos) {
        return findPilesOperation(rule -> rule.accept(this, source, cardCount, target, targetPos));
    }

    /**
     * Finds an operation that moves cards to the target pile, from one of the piles that a rule moves from: the opposite of
     * {@link #findPilesOperation(Pile, int)}, which finds where the cards of a source can go.
     * If the source is a single named pile, all its cards are tried first, as when the waste pile is turned over onto the empty deck.
     */
    public PilesOperation findPilesOperationTo(Pile target) {
        Enum<P> targetKind = getPileKind(target);
        for (var rule : pilesOperationRules) {
            if (rule instanceof AbstractMoveCardsOperationRule<P> mcor && mcor.getTargetPileKind() == targetKind) {
                Enum<P> sourceKind = mcor.getSourcePileKind();
                if (hasPile(sourceKind)) {
                    Pile source = getPile(sourceKind);
                    if (source != target && ! source.isEmpty()) {
                        PilesOperation op = mcor.accept(this, source, source.getCardCount(), target, -1);
                        if (op == null) {
                            op = mcor.accept(this, source, -1, target, -1);
                        }
                        if (op != null) {
                            return op;
                        }
                    }
                } else if (hasPiles(sourceKind)) {
                    for (Pile source : getPiles(sourceKind)) {
                        if (source != target && ! source.isEmpty()) {
                            PilesOperation op = mcor.accept(this, source, -1, target, -1);
                            if (op != null) {
                                return op;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    /** A legal move of the cardCount top cards of the source to the target. */
    public record Move(Pile source, int cardCount, Pile target) {
    }

    /**
     * Finds all the legal moves, one for each pair of a source and a target pile, using the fewest cards that can be moved.
     * Of the empty piles of the same kind, e.g. free cells, only the first is a target, since they are equivalent.
     */
    public List<Move> findMoves() {
        List<Move> moves = new ArrayList<>();
        for (Pile source : new LinkedHashSet<>(getMoveCardsOperationSourcePiles())) {
            moves.addAll(findMoves(source, -1));
        }
        return moves;
    }

    /**
     * Finds the legal moves of cards from the source pile, one for each target pile, as {@link #findMoves()}.
     * If cardCount is positive, only moves of that many cards are found, as when that many cards are held, otherwise
     * the fewest cards that can be moved are used.
     */
    public List<Move> findMoves(Pile source, int cardCount) {
        List<Move> moves = new ArrayList<>();
        Set<Enum<P>> emptyKindsDone = new HashSet<>();
        for (Pile target : new LinkedHashSet<>(getMoveCardsOperationTargetPiles())) {
            if (source == target) {
                continue;
            }
            Enum<P> emptyKind = (target.isEmpty() ? getPileKind(target) : null);
            if (emptyKind != null && emptyKindsDone.contains(emptyKind)) {
                continue;
            }
            int first = (cardCount > 0 ? cardCount : 1), last = (cardCount > 0 ? cardCount : source.getCardCount());
            for (int count = first; count <= Math.min(last, source.getCardCount()); count++) {
                if (findPilesOperation(source, count, target, -1) != null) {
                    moves.add(new Move(source, count, target));
                    if (emptyKind != null) {
                        emptyKindsDone.add(emptyKind);
                    }
                    break;
                }
            }
        }
        return moves;
    }

    public boolean performPilesOperation(PilesOperation op) {
        if (op.canApply()) {
            // an operation that fails halfway, e.g. after the cards are removed and before they are added, must not lose cards
            Map<Pile, List<Card>> pileCards = new HashMap<>();
            Map<Card, Boolean> faceDown = new HashMap<>();
            for (Pile pile : this) {
                pileCards.put(pile, pile.getAllCards());
                pile.getAllCards().forEach(card -> faceDown.put(card, card.isFaceDown()));
            }
            Map<Enum<P>, List<Pile>> pileLists = new HashMap<>();
            removeWhenEmpty.forEach(category -> pileLists.put(category, new ArrayList<>(piless.get(category))));
            try {
                op.apply();
                removeEmptyPiles();
            } catch (RuntimeException | Error e) {
                faceDown.forEach(Card::setFaceDown);
                pileCards.forEach(Pile::restoreAllCards);
                pileLists.forEach((category, piles) -> setPiles(category, piles));
                throw e;
            }
            return true;
        }
        return false;
    }

    public Boolean performPilesOperationAndUpdate(PilesOperation op) {
        if (performPilesOperation(op)) {
            return updatePilesOperations();
        }
        return null;
    }

    //

    public static int count(Predicate<Pile> test, Iterable<Pile> piles) {
        int count = 0;
        for (Pile pile : piles) {
            if (test.test(pile)) {
                count++;
            }
        }
        return count;
    }

    public static boolean every(Predicate<Pile> test, Iterable<Pile> piles) {
        for (Pile pile : piles) {
            if (! test.test(pile)) {
                return false;
            }
        }
        return true;
    }
    public boolean every(Predicate<Pile> test, P category) {
        return Patience.every(test, getPiles(category));
    }

    public static boolean everyCardCount(Predicate<Integer> test, Iterable<Pile> piles) {
        return every(pile -> test.test(pile.getCardCount()), piles);
    }
    public boolean everyCardCount(Predicate<Integer> test, P category) {
        return Patience.everyCardCount(test, getPiles(category));
    }

    public static boolean everyEmpty(Iterable<Pile> piles) {
        return every(Pile::isEmpty, piles);
    }
    public boolean everyEmpty(P category) {
        return Patience.everyEmpty(getPiles(category));
    }
}
