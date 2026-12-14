package arena.experiment;

import arena.Settings;
import arena.evolution.Evolution;
import arena.evolution.Species;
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
 * Runs the arena over many seeds at several noise levels.
 * Writes results/noise_runs.csv (one row per run) and results/noise_summary.csv.
 */
public final class NoiseExperiment {

    static final double[] NOISE_LEVELS = {0.0, 0.01, 0.05, 0.10, 0.20};
    static final int SEEDS = 500;
    static final int GENERATIONS = 100;

    private NoiseExperiment() {
    }

    public static void main(String[] args) throws IOException {
        Path folder = Path.of("results");
        Files.createDirectories(folder);
        List<String> names = Settings.species(new Random()).stream().map(s -> s.name()).toList();

        try (PrintWriter runs = writer(folder.resolve("noise_runs.csv"));
                PrintWriter summary = writer(folder.resolve("noise_summary.csv"))) {
            runs.print("noise,seed," + String.join(",", names) + "\n");
            summary.print("noise,strategy,mean_players,sd,min,max,survived_percent\n");

            for (double noise : NOISE_LEVELS) {
                List<Map<String, Integer>> results = new ArrayList<>();
                for (int seed = 1; seed <= SEEDS; seed++) {
                    Map<String, Integer> counts = run(seed, noise);
                    results.add(counts);
                    StringBuilder row = new StringBuilder(noise + "," + seed);
                    for (String name : names) {
                        row.append(',').append(counts.get(name));
                    }
                    runs.print(row + "\n");
                }

                System.out.println("noise " + noise);
                for (String name : names) {
                    double[] values = results.stream().mapToDouble(c -> c.get(name)).toArray();
                    Stats stats = Stats.of(values);
                    double survived = 100.0 * results.stream().filter(c -> c.get(name) > 0).count() / SEEDS;
                    String row = String.format(Locale.ROOT, "%s,%s,%.2f,%.2f,%.0f,%.0f,%.1f",
                            noise, name, stats.mean(), stats.sd(), stats.min(), stats.max(), survived);
                    summary.print(row + "\n");
                    System.out.println("  " + row);
                }
            }
        }
    }

    static Map<String, Integer> run(long seed, double noise) {
        return run(seed, noise, Settings::species);
    }

    static Map<String, Integer> run(long seed, double noise, Function<Random, List<Species>> lineup) {
        Random random = new Random(seed);
        Evolution evolution = new Evolution(lineup.apply(random), Settings.PLAYERS_PER_SPECIES,
                Settings.ROUNDS, Settings.REPLACED, noise, random);
        for (int i = 0; i < GENERATIONS; i++) {
            evolution.step();
        }
        return evolution.counts();
    }

    private static PrintWriter writer(Path path) throws IOException {
        return new PrintWriter(Files.newBufferedWriter(path, StandardCharsets.UTF_8));
    }
}
