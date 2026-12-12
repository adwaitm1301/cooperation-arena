package arena.learning;

import arena.core.Match;
import arena.core.Strategy;
import java.util.Random;
import java.util.function.DoubleFunction;

/** How a learner is trained: many matches, exploring less and less. */
public record Training(int matches, int rounds, double alpha, double gamma,
        double firstEpsilon, double lastEpsilon) {

    public static Training standard(double gamma) {
        return new Training(2000, 50, 0.1, gamma, 1.0, 0.01);
    }

    public Training longer(int factor) {
        return new Training(matches * factor, rounds, alpha, gamma, firstEpsilon, lastEpsilon);
    }

    /**
     * @param opponent makes a fresh opponent for each match; it is given the
     *                 current exploration rate so a second learner can use it too
     */
    public void train(QTable table, DoubleFunction<Strategy> opponent, Random random) {
        for (int i = 0; i < matches; i++) {
            double epsilon = epsilon(i);
            Match.play(new QLearner(table, epsilon, alpha, gamma, random), opponent.apply(epsilon), rounds);
        }
    }

    /** Falls in a straight line from the first value to the last. */
    double epsilon(int match) {
        if (matches == 1) {
            return firstEpsilon;
        }
        return firstEpsilon + (lastEpsilon - firstEpsilon) * match / (matches - 1);
    }
}
