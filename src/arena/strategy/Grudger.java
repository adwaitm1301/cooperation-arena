package arena.strategy;

import arena.core.Move;
import arena.core.Strategy;

/** Cooperates until the opponent cheats once, then cheats for the rest of the match. */
public class Grudger implements Strategy {

    private boolean betrayed;

    @Override
    public String name() {
        return "Grudger";
    }

    @Override
    public Move chooseMove() {
        return betrayed ? Move.CHEAT : Move.COOPERATE;
    }

    @Override
    public void observe(Move myMove, Move opponentMove) {
        if (opponentMove == Move.CHEAT) {
            betrayed = true;
        }
    }
}
