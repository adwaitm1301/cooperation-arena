package arena.learning;

import arena.core.Move;
import arena.core.Strategy;

/** Wraps a strategy and counts how often it actually cooperated. */
public class MoveCounter implements Strategy {

    private final Strategy inner;
    private int rounds;
    private int cooperations;

    public MoveCounter(Strategy inner) {
        this.inner = inner;
    }

    @Override
    public String name() {
        return inner.name();
    }

    @Override
    public Move chooseMove() {
        return inner.chooseMove();
    }

    @Override
    public void observe(Move myMove, Move opponentMove) {
        rounds++;
        if (myMove == Move.COOPERATE) {
            cooperations++;
        }
        inner.observe(myMove, opponentMove);
    }

    public double cooperationPercent() {
        return rounds == 0 ? 0 : 100.0 * cooperations / rounds;
    }
}
