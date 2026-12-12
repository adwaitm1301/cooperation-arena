package arena.strategy;

import arena.core.Move;
import arena.core.Strategy;

/** Starts nice, then copies whatever the opponent did last. */
public class TitForTat implements Strategy {

    private Move next = Move.COOPERATE;

    @Override
    public String name() {
        return "TitForTat";
    }

    @Override
    public Move chooseMove() {
        return next;
    }

    @Override
    public void observe(Move myMove, Move opponentMove) {
        next = opponentMove;
    }
}
