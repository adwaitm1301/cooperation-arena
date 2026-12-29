package arena.experiment;

import arena.Settings;
import arena.core.MatchLog;
import arena.core.Move;
import arena.core.Strategy;
import arena.replication.Game;
import arena.replication.Policy;
import arena.replication.SelfPlay;
import arena.replication.Setup;
import arena.strategy.Grudger;
import arena.strategy.TitForTat;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Checks two explanations the README offers for earlier results.
 * Writes results/claims_pairs.csv and results/claims_shared_table.csv.
 */
public final class ClaimsExperiment {

    static final int MATCHES = 10_000;
    static final int RUNS = 1000;
    static final double[] EPSILONS = {0.01, 0.02, 0.05};

    private ClaimsExperiment() {
    }

    public static void main(String[] args) throws IOException {
        Path folder = Path.of("results");
        Files.createDirectories(folder);
        // 1. How friendly do pairs stay when moves get flipped?
        try (PrintWriter out = writer(folder.resolve("claims_pairs.csv"))) {
            out.print("strategy,noise,chose_cooperate_percent,points_per_round\n");
            for (Supplier<Strategy> strategy : java.util.List.<Supplier<Strategy>>of(TitForTat::new,
                    Grudger::new)) {
                for (double noise : NoiseExperiment.NOISE_LEVELS) {
                    String row = pair(strategy, noise);
                    out.print(row + "\n");
                    System.out.println(row);
                }
            }
        }
        // 2. Is the shared table what keeps Pavlov alive with 5/3/1/0?
        try (PrintWriter out = writer(folder.resolve("claims_shared_table.csv"))) {
            out.print("table,epsilon,pavlov_percent\n");
            Setup shared = Setup.paper().withGame(Game.classic()).withSteps(ReplicationExperiment.LONG_STEPS);
            for (double epsilon : EPSILONS) {
                for (Setup setup : new Setup[] {shared, shared.withSeparateTables()}) {
                    int pavlov = 0;
                    for (int seed = 1; seed <= RUNS; seed++) {
                        SelfPlay.Tables t = SelfPlay.run(setup, 0.1, epsilon, new Random(seed));
                        if (Policy.of(t.first()) == Policy.PAVLOV && Policy.of(t.second()) == Policy.PAVLOV) {
                            pavlov++;
                        }
                    }
                    String row = String.format(Locale.ROOT, "%s,%s,%.1f",
                            setup.sharedTable() ? "shared" : "separate", epsilon, 100.0 * pavlov / RUNS);
                    out.print(row + "\n");
                    System.out.println(row);
                }
            }
        }
    }

    /** Two of the same strategy over many arena-length matches. */
    private static String pair(Supplier<Strategy> strategy, double noise) {
        Random random = new Random(1);
        long friendly = 0;
        long points = 0;
        for (int i = 0; i < MATCHES; i++) {
            for (MatchLog.Round r : MatchLog.play(strategy.get(), strategy.get(), Settings.ROUNDS, noise, random)) {
                // What each player meant to do, before noise.
                friendly += (chose(r.moveA(), r.flippedA()) == Move.COOPERATE ? 1 : 0)
                        + (chose(r.moveB(), r.flippedB()) == Move.COOPERATE ? 1 : 0);
                points += r.pointsA() + r.pointsB();
            }
        }
        double moves = 2.0 * MATCHES * Settings.ROUNDS;
        return String.format(Locale.ROOT, "%s,%s,%.1f,%.3f",
                strategy.get().name(), noise, 100 * friendly / moves, points / moves);
    }

    private static Move chose(Move played, boolean flipped) {
        return flipped ? played.opposite() : played;
    }

    private static PrintWriter writer(Path path) throws IOException {
        return new PrintWriter(Files.newBufferedWriter(path, StandardCharsets.UTF_8));
    }
}
