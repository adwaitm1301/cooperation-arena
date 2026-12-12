package arena.learning;

import arena.core.Move;
import arena.core.Payoffs;
import arena.core.Strategy;
import java.util.Random;

/**
 * A Q-learning player. Like every strategy it is fresh each match; what it has
 * learned lives in the QTable that is handed to it.
 */
public class QLearner implements Strategy {

    private final QTable table;
    private final double epsilon;
    private final double alpha;
    private final double gamma;
    private final Random random;
    private int state = QTable.START;

    /**
     * @param epsilon chance of trying a random move instead of the best known one
     * @param alpha   learning rate; 0 freezes the table
     * @param gamma   how much future points count, from 0 up to (not including) 1
     */
    public QLearner(QTable table, double epsilon, double alpha, double gamma, Random random) {
        this.table = table;
        this.epsilon = epsilon;
        this.alpha = alpha;
        this.gamma = gamma;
        this.random = random;
    }

    @Override
    public String name() {
        return "QLearner";
    }

    @Override
    public Move chooseMove() {
        if (random.nextDouble() < epsilon) {
            return random.nextBoolean() ? Move.COOPERATE : Move.CHEAT;
        }
        return table.best(state, random);
    }

    @Override
    public void observe(Move myMove, Move opponentMove) {
        int nextState = QTable.state(myMove, opponentMove);
        table.update(state, myMove, Payoffs.score(myMove, opponentMove), nextState, alpha, gamma);
        state = nextState;
    }
}
