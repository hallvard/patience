package no.hal.patience.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import no.hal.patience.Patience;
import no.hal.patience.Pile;
import no.hal.patience.PilesOperation;
import no.hal.patience.allaces.core.AllAces;
import no.hal.patience.allonboard.core.AllOnBoard;
import no.hal.patience.fourxfour.core.FourXFour;
import no.hal.patience.freecell.core.FreeCell;
import no.hal.patience.idiot.core.Idiot;
import no.hal.patience.solitaire.core.Solitaire;
import no.hal.patience.twodownoneup.core.TwoDownOneUp;

/** Plays random taps and drags on the rules, and checks that the number of cards is the same, and that nothing throws. */
public class FuzzCheck {

    static int total(Patience<?> game) {
        int n = 0;
        for (Pile pile : game) {
            n += pile.getCardCount();
        }
        return n;
    }

    public static void main(String[] args) {
        List<java.util.function.Supplier<Patience<?>>> games = List.of(
            Solitaire::new, FreeCell::new, Idiot::new, AllAces::new, AllOnBoard::new, TwoDownOneUp::new, FourXFour::new);
        for (var factory : games) {
            String name = factory.get().getClass().getSimpleName();
            int problems = 0, moves = 0, shadowed = 0, heldMismatch = 0, movesChecked = 0;
            for (int seed = 0; seed < 25 && problems < 3; seed++) {
                Random random = new Random(seed);
                Patience<?> game = factory.get();
                game.initPiles();
                game.updatePilesOperations();
                int cards = total(game);
                for (int step = 0; step < 400; step++) {
                    // holding the cards of a move must show that move, and only moves from that source
                    for (var move : game.findMoves()) {
                        var held = game.findMoves(move.source(), move.cardCount());
                        if (! held.contains(move) || held.stream().anyMatch(m -> m.source() != move.source() || m.cardCount() != move.cardCount())) {
                            problems++;
                            heldMismatch++;
                            System.out.println(name + " seed " + seed + " step " + step + ": holding " + move + " gives " + held);
                        }
                    }
                    if (random.nextInt(200) == 0) {
                        movesChecked++;
                    }
                    List<Pile> sources = new ArrayList<>(game.getMoveCardsOperationSourcePiles());
                    List<Pile> targets = new ArrayList<>(game.getMoveCardsOperationTargetPiles());
                    Pile source = sources.get(random.nextInt(sources.size()));
                    if (source.isEmpty()) { continue; }
                    int count = 1 + random.nextInt(source.getCardCount());
                    String what = "";
                    try {
                        PilesOperation op = null;
                        switch (random.nextInt(3)) {
                            case 0 -> { what = "tap source " + source + " count " + count; op = source.isEmpty() ? null : game.findPilesOperation(source, count <= 1 ? -1 : count); }
                            case 1 -> { Pile t = targets.get(random.nextInt(targets.size())); what = "drop " + count + " of " + source + " on " + t; op = game.findPilesOperation(source, count, t, -1); }
                            default -> { Pile t = targets.get(random.nextInt(targets.size())); what = "tap target " + t; op = game.findPilesOperationTo(t); }
                        }
                        if (op != null && op instanceof no.hal.patience.MoveCardsOperation mco && what.startsWith("tap source")) {
                            // does a tap choose the move that turns the pile over, although the card could go somewhere else?
                            for (Pile t : targets) {
                                if (t != mco.getTarget() && t != source && "deck".equals(String.valueOf(game.getPileKind(mco.getTarget())))
                                    && game.getPileKind(mco.getTarget()) != game.getPileKind(t) && game.findPilesOperation(source, mco.getCount(), t, -1) != null) {
                                    shadowed++;
                                    break;
                                }
                            }
                        }
                        if (op != null) {
                            moves++;
                            Boolean result = game.performPilesOperationAndUpdate(op);
                            if (total(game) != cards) {
                                problems++;
                                System.out.println(name + " seed " + seed + " step " + step + ": " + cards + " -> " + total(game) + " cards after " + what + " (" + op + ")");
                                break;
                            }
                            if (result != null) {
                                break;
                            }
                        }
                    } catch (RuntimeException e) {
                        problems++;
                        System.out.println(name + " seed " + seed + " step " + step + ": " + e + " in " + what);
                        e.printStackTrace(System.out);
                        break;
                    }
                }
            }
            System.out.println(name + ": " + moves + " moves, " + problems + " problems, " + shadowed + " taps that move to an empty pile although another target accepts");
        }
    }
}
