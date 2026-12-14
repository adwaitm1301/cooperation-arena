package arena.experiment;

import arena.Settings;
import arena.core.Match;
import arena.core.Strategy;
import arena.evolution.Species;
import arena.strategy.GenerousTitForTat;
import arena.strategy.Grudger;
import arena.strategy.TitForTat;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

/**
 * Does forgiving help under noise? Repeats the noise experiment with TitForTat
 * swapped for GenerousTitForTat, and measures points in single matches against its own kind and against Grudger.
 * Writes results/generous_summary.csv and results/generous_pairs.csv.
 */
public final class GenerousExperiment {

    static final double[] FORGIVENESS = {0.0, 0.1, 1.0 / 3};
    static final int PAIR_MATCHES = 10_000;

    private GenerousExperiment() {
    }

    public static void main(String[] args) throws IOException {
        Path folder = Path.of("results");
        Files.createDirectories(folder);

        try (PrintWriter summary = writer(folder.resolve("generous_summary.csv"));
                PrintWriter pairs = writer(folder.resolve("generous_pairs.csv"))) {
            summary.print("forgiveness,noise,strategy,mean_players,sd,survived_percent\n");
            pairs.print("forgiveness,noise,with_own_kind,against_grudger,grudger_against_it\n");

            for (double forgiveness : FORGIVENESS) {
                for (double noise : NoiseExperiment.NOISE_LEVELS) {
                    List<Map<String, Integer>> results = new ArrayList<>();
                    for (int seed = 1; seed <= NoiseExperiment.SEEDS; seed++) {
                        results.add(NoiseExperiment.run(seed, noise, lineup(forgiveness)));
                    }
                    for (String name : results.get(0).keySet()) {
                        double[] values = results.stream().mapToDouble(c -> c.get(name)).toArray();
                        Stats stats = Stats.of(values);
                        double survived = 100.0 * results.stream().filter(c -> c.get(name) > 0).count()
                                / results.size();
                        String row = String.format(Locale.ROOT, "%.3f,%s,%s,%.2f,%.2f,%.1f",
                                forgiveness, noise, name, stats.mean(), stats.sd(), survived);
                        summary.print(row + "\n");
                        System.out.println(row);
                    }
                    Function<Random, Strategy> generous =
                            random -> new GenerousTitForTat(forgiveness, random);
                    double[] own = pointsPerRound(generous, generous, noise);
                    double[] versus = pointsPerRound(generous, random -> new Grudger(), noise);
                    String row = String.format(Locale.ROOT, "%.3f,%s,%.3f,%.3f,%.3f",
                            forgiveness, noise, (own[0] + own[1]) / 2, versus[0], versus[1]);
                    pairs.print(row + "\n");
                    System.out.println("pair " + row);
                }
            }
        }
    }

    /** The default five species, with TitForTat swapped for the generous one. */
    static Function<Random, List<Species>> lineup(double forgiveness) {
        return random -> {
            List<Species> species = new ArrayList<>(Settings.species(random));
            species.replaceAll(s -> s.name().equals(new TitForTat().name())
                    ? Species.of(() -> new GenerousTitForTat(forgiveness, random))
                    : s);
            return species;
        };
    }

    /** Average points per round of each side over many arena-length noisy matches. */
    static double[] pointsPerRound(Function<Random, Strategy> first, Function<Random, Strategy> second,
            double noise) {
        Random random = new Random(1);
        double scoreA = 0;
        double scoreB = 0;
        for (int i = 0; i < PAIR_MATCHES; i++) {
            Match.Result result = Match.play(
                    first.apply(random), second.apply(random), Settings.ROUNDS, noise, random);
            scoreA += result.scoreA();
            scoreB += result.scoreB();
        }
        double rounds = (double) PAIR_MATCHES * Settings.ROUNDS;
        return new double[] {scoreA / rounds, scoreB / rounds};
    }

    private static PrintWriter writer(Path path) throws IOException {
        return new PrintWriter(Files.newBufferedWriter(path, StandardCharsets.UTF_8));
    }
}
