package arena.learning;

import arena.core.Move;
import java.util.Random;

/**
 * The learner's long-term memory: for every state and move, an estimate of how
 * good it is to play that move there. A state is what happened last round.
 */
public class QTable {

    /** State before the first round of a match. */
    public static final int START = 0;
    public static final int STATES = 5;

    private final double[][] values = new double[STATES][Move.values().length];

    /** All values start at zero. */
    public QTable() {
    }

    /** Every state starts with the same two values. */
    public QTable(double cooperateValue, double cheatValue) {
        for (double[] row : values) {
            row[Move.COOPERATE.ordinal()] = cooperateValue;
            row[Move.CHEAT.ordinal()] = cheatValue;
        }
    }

    public static int state(Move mine, Move theirs) {
        return 1 + 2 * mine.ordinal() + theirs.ordinal();
    }

    public double value(int state, Move move) {
        return values[state][move.ordinal()];
    }

    /** The move with the higher value; ties are broken at random. */
    public Move best(int state, Random random) {
        double cooperate = value(state, Move.COOPERATE);
        double cheat = value(state, Move.CHEAT);
        if (cooperate == cheat) {
            return random.nextBoolean() ? Move.COOPERATE : Move.CHEAT;
        }
        return cooperate > cheat ? Move.COOPERATE : Move.CHEAT;
    }

    /**
     * The Q-learning update. Moves the old estimate a step of size alpha towards
     * "points just received + gamma * best value of the next state".
     */
    public void update(int state, Move move, double reward, int nextState, double alpha, double gamma) {
        double future = Math.max(value(nextState, Move.COOPERATE), value(nextState, Move.CHEAT));
        double target = reward + gamma * future;
        values[state][move.ordinal()] += alpha * (target - value(state, move));
    }
}
