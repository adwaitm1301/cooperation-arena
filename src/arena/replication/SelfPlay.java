package arena.replication;

import arena.core.Move;
import arena.learning.QTable;
import java.util.Random;

/**
 * Q-learning with one round of memory, written from Algorithm 1 of Bertrand et
 * al., "Self-Play Q-Learners Can Provably Collude in the Iterated Prisoner's
 * Dilemma" (ICML 2025). One long game, starting as if both had just cheated.
 */
public final class SelfPlay {

    /** The two tables at the end; with a shared table they are the same object. */
    public record Tables(QTable first, QTable second) {
    }

    private SelfPlay() {
    }

    public static Tables run(Setup setup, double alpha, double epsilon, Random random) {
        QTable first = newTable(setup);
        QTable second = setup.sharedTable() ? first : newTable(setup);
        Move last1 = Move.CHEAT;
        Move last2 = Move.CHEAT;

        for (int step = 0; step < setup.steps(); step++) {
            int state1 = QTable.state(last1, last2);
            int state2 = setup.swapSecond() ? QTable.state(last2, last1) : state1;
            Move move1 = choose(first, state1, epsilon, random);
            Move move2 = choose(second, state2, epsilon, random);

            int next1 = QTable.state(move1, move2);
            first.update(state1, move1, setup.game().reward(move1, move2), next1, alpha, setup.gamma());
            if (!setup.sharedTable()) {
                int next2 = setup.swapSecond() ? QTable.state(move2, move1) : next1;
                second.update(state2, move2, setup.game().reward(move2, move1), next2, alpha, setup.gamma());
            }
            last1 = move1;
            last2 = move2;
        }
        return new Tables(first, second);
    }

    /** As in the paper: with chance epsilon play the move that looks worse. */
    private static Move choose(QTable table, int state, double epsilon, Random random) {
        Move best = table.best(state, random);
        return random.nextDouble() < epsilon ? best.opposite() : best;
    }

    /**
     * The hopeful start is the value of each move against a coin-flip opponent,
     * which makes cheating look slightly better everywhere at first.
     */
    static QTable newTable(Setup setup) {
        if (!setup.hopefulStart()) {
            return new QTable();
        }
        Game game = setup.game();
        double gamma = setup.gamma();
        double cheatNow = (game.bothCheat() + game.temptation()) / 2;
        double cooperateNow = (game.sucker() + game.bothCooperate()) / 2;
        double cheat = cheatNow / (1 - gamma);
        double cooperate = cooperateNow + gamma * cheat;
        return new QTable(cooperate, cheat);
    }
}
