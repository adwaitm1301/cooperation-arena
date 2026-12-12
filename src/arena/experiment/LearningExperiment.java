package arena.experiment;

import arena.core.Match;
import arena.core.Strategy;
import arena.learning.MoveCounter;
import arena.learning.QLearner;
import arena.learning.QTable;
import arena.learning.Training;
import arena.strategy.AlwaysCheat;
import arena.strategy.AlwaysCooperate;
import arena.strategy.Grudger;
import arena.strategy.RandomStrategy;
import arena.strategy.TitForTat;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Function;

/**
 * Trains Q-learners over many seeds, then tests them with exploring and
 * learning switched off. Writes results/qlearning_runs.csv and
 * results/qlearning_summary.csv.
 */
public final class LearningExperiment {

    static final int SEEDS = 200;
    static final int TEST_ROUNDS = 100;
    static final double GAMMA = 0.95;
    static final double[] GAMMAS = {0.0, 0.2, 0.3, 0.45, 0.6, 0.75, 0.9, 0.95};
    static final int LONG_TRAINING = 10; // times the standard number of matches
    static final double[] LONG_GAMMAS = {0.9, 0.95};

    /** Cooperation percentages and points per round in one test match. */
    record Outcome(double learnerCooperation, double opponentCooperation,
            double learnerPoints, double opponentPoints) {
    }

    private LearningExperiment() {
    }

    public static void main(String[] args) throws IOException {
        Path folder = Path.of("results");
        Files.createDirectories(folder);
        try (PrintWriter runs = writer(folder.resolve("qlearning_runs.csv"));
                PrintWriter summary = writer(folder.resolve("qlearning_summary.csv"))) {
            runs.print("opponent,gamma,matches,seed,learner_cooperation,opponent_cooperation,"
                    + "learner_points,opponent_points\n");
            summary.print("opponent,gamma,matches,mean_cooperation,sd,mean_points,"
                    + "both_cooperate_percent,both_cheat_percent,other_percent\n");

            // 1. One learner against each fixed strategy.
            List<Function<Random, Strategy>> opponents = List.of(
                    r -> new TitForTat(),
                    r -> new Grudger(),
                    r -> new AlwaysCooperate(),
                    r -> new AlwaysCheat(),
                    RandomStrategy::new);
            for (Function<Random, Strategy> opponent : opponents) {
                String name = opponent.apply(new Random()).name();
                report(name, GAMMA, 1, againstFixed(opponent, GAMMA), runs, summary);
            }
            // 2. How much the future matters, against TitForTat.
            for (double gamma : GAMMAS) {
                if (gamma != GAMMA) {
                    report("TitForTat", gamma, 1, againstFixed(r -> new TitForTat(), gamma), runs, summary);
                }
            }
            // 3. Two learners together.
            for (double gamma : GAMMAS) {
                report("QLearner", gamma, 1, twoLearners(gamma, 1), runs, summary);
            }
            // 4. Is more training enough to change the result?
            for (double gamma : LONG_GAMMAS) {
                report("QLearner", gamma, LONG_TRAINING, twoLearners(gamma, LONG_TRAINING), runs, summary);
            }
        }
    }

    private static List<Outcome> againstFixed(Function<Random, Strategy> opponent, double gamma) {
        List<Outcome> outcomes = new ArrayList<>();
        for (int seed = 1; seed <= SEEDS; seed++) {
            Random random = new Random(seed);
            QTable table = new QTable();
            Training.standard(gamma).train(table, epsilon -> opponent.apply(random), random);
            outcomes.add(test(table, opponent.apply(random), gamma, random));
        }
        return outcomes;
    }

    private static List<Outcome> twoLearners(double gamma, int trainingFactor) {
        List<Outcome> outcomes = new ArrayList<>();
        for (int seed = 1; seed <= SEEDS; seed++) {
            Random random = new Random(seed);
            QTable first = new QTable();
            QTable second = new QTable();
            Training training = Training.standard(gamma).longer(trainingFactor);
            training.train(first,
                    epsilon -> new QLearner(second, epsilon, training.alpha(), gamma, random), random);
            outcomes.add(test(first, new QLearner(second, 0, 0, gamma, random), gamma, random));
        }
        return outcomes;
    }

    private static Outcome test(QTable table, Strategy opponent, double gamma, Random random) {
        MoveCounter learner = new MoveCounter(new QLearner(table, 0, 0, gamma, random));
        MoveCounter other = new MoveCounter(opponent);
        Match.Result result = Match.play(learner, other, TEST_ROUNDS);
        return new Outcome(learner.cooperationPercent(), other.cooperationPercent(),
                (double) result.scoreA() / TEST_ROUNDS, (double) result.scoreB() / TEST_ROUNDS);
    }

    private static void report(String opponent, double gamma, int trainingFactor,
            List<Outcome> outcomes, PrintWriter runs, PrintWriter summary) {
        int matches = Training.standard(gamma).longer(trainingFactor).matches();
        int seed = 1;
        for (Outcome o : outcomes) {
            runs.print(String.format(Locale.ROOT, "%s,%s,%d,%d,%.0f,%.0f,%.2f,%.2f\n", opponent, gamma,
                    matches, seed++, o.learnerCooperation(), o.opponentCooperation(),
                    o.learnerPoints(), o.opponentPoints()));
        }
        Stats cooperation = Stats.of(outcomes.stream().mapToDouble(Outcome::learnerCooperation).toArray());
        Stats points = Stats.of(outcomes.stream().mapToDouble(Outcome::learnerPoints).toArray());
        // "Cooperate" and "cheat" mean at least 90% of test rounds.
        double bothCooperate = percent(outcomes.stream()
                .filter(o -> o.learnerCooperation() >= 90 && o.opponentCooperation() >= 90).count());
        double bothCheat = percent(outcomes.stream()
                .filter(o -> o.learnerCooperation() <= 10 && o.opponentCooperation() <= 10).count());
        String row = String.format(Locale.ROOT, "%s,%s,%d,%.1f,%.1f,%.2f,%.1f,%.1f,%.1f", opponent, gamma, matches,
                cooperation.mean(), cooperation.sd(), points.mean(),
                bothCooperate, bothCheat, 100 - bothCooperate - bothCheat);
        summary.print(row + "\n");
        System.out.println(row);
    }

    private static double percent(long count) {
        return 100.0 * count / SEEDS;
    }

    private static PrintWriter writer(Path path) throws IOException {
        return new PrintWriter(Files.newBufferedWriter(path, StandardCharsets.UTF_8));
    }
}
