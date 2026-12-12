package arena.experiment;

import arena.core.Move;
import arena.learning.QTable;
import arena.replication.Game;
import arena.replication.Policy;
import arena.replication.SelfPlay;
import arena.replication.Setup;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Random;

/**
 * Replicates the step size / exploration experiment of Bertrand et al. (their
 * Figure 4), then changes one thing at a time. Writes results/replication_summary.csv.
 */
public final class ReplicationExperiment {

    static final int RUNS = 1000;
    static final int TEST_ROUNDS = 100;
    static final int LONG_STEPS = 100_000; // the paper stops at 2000
    static final double[] ALPHAS = {0.03, 0.05, 0.1};
    static final double[] EPSILONS = {0.01, 0.02, 0.05, 0.1, 0.12, 0.15, 0.18, 0.2};

    private ReplicationExperiment() {
    }

    public static void main(String[] args) throws IOException {
        Path folder = Path.of("results");
        Files.createDirectories(folder);
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(
                folder.resolve("replication_summary.csv"), StandardCharsets.UTF_8))) {
            out.print("setup,alpha,epsilon,pavlov_percent,lose_shift_percent,always_cheat_percent,"
                    + "grim_percent,always_cooperate_percent,other_percent,test_cooperation_percent\n");
            Setup paper = Setup.paper();
            for (double alpha : ALPHAS) {
                for (double epsilon : EPSILONS) {
                    report(out, "paper", paper, alpha, epsilon);
                }
            }
            for (double epsilon : EPSILONS) {
                report(out, "notebook_second_player", paper.withNotebookSecondPlayer(), 0.1, epsilon);
                report(out, "zero_start", paper.withZeroStart(), 0.1, epsilon);
                report(out, "separate_tables", paper.withSeparateTables(), 0.1, epsilon);
                report(out, "payoffs_5310", paper.withGame(Game.classic()), 0.1, epsilon);
                report(out, "long_run", paper.withSteps(LONG_STEPS), 0.1, epsilon);
                report(out, "payoffs_5310_long_run",
                        paper.withGame(Game.classic()).withSteps(LONG_STEPS), 0.1, epsilon);
            }
        }
    }

    private static void report(PrintWriter out, String name, Setup setup, double alpha, double epsilon) {
        int[] found = new int[Policy.values().length];
        double cooperation = 0;
        for (int seed = 1; seed <= RUNS; seed++) {
            SelfPlay.Tables tables = SelfPlay.run(setup, alpha, epsilon, new Random(seed));
            Policy first = Policy.of(tables.first());
            // Two different behaviours count as "other".
            found[(first == Policy.of(tables.second()) ? first : Policy.OTHER).ordinal()]++;
            cooperation += testCooperation(tables, new Random(seed));
        }
        StringBuilder row = new StringBuilder(name + "," + alpha + "," + epsilon);
        for (int count : found) {
            row.append(String.format(Locale.ROOT, ",%.1f", 100.0 * count / RUNS));
        }
        row.append(String.format(Locale.ROOT, ",%.1f", cooperation / RUNS));
        out.print(row + "\n");
        System.out.println(row);
    }

    /** Percentage of moves that are cooperative when both play their best moves, without exploring. */
    private static double testCooperation(SelfPlay.Tables tables, Random random) {
        Move last1 = Move.CHEAT;
        Move last2 = Move.CHEAT;
        int cooperations = 0;
        for (int round = 0; round < TEST_ROUNDS; round++) {
            Move move1 = tables.first().best(QTable.state(last1, last2), random);
            Move move2 = tables.second().best(QTable.state(last2, last1), random);
            cooperations += (move1 == Move.COOPERATE ? 1 : 0) + (move2 == Move.COOPERATE ? 1 : 0);
            last1 = move1;
            last2 = move2;
        }
        return 100.0 * cooperations / (2 * TEST_ROUNDS);
    }
}
