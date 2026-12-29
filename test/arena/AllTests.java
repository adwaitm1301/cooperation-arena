package arena;

import arena.core.Match;
import arena.core.MatchLog;
import arena.core.Move;
import arena.core.Payoffs;
import arena.core.Strategy;
import arena.evolution.Evolution;
import arena.evolution.Species;
import arena.experiment.Stats;
import arena.learning.QLearner;
import arena.learning.QTable;
import arena.learning.Training;
import arena.replication.Game;
import arena.replication.Policy;
import arena.replication.SelfPlay;
import arena.replication.Setup;
import arena.strategy.AlwaysCheat;
import arena.strategy.AlwaysCooperate;
import arena.strategy.GenerousTitForTat;
import arena.strategy.Grudger;
import arena.strategy.RandomStrategy;
import arena.strategy.TitForTat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/** Plain Java tests. Exits with code 1 if any check fails. */
public final class AllTests {

    private static int checks;
    private static int failures;

    public static void main(String[] args) {
        payoffs();
        titForTat();
        generousTitForTat();
        grudger();
        simpleStrategies();
        matchScores();
        evolutionReplacesPlayers();
        evolutionNotifiesListeners();
        evolutionIsRepeatable();
        noiseFlipsMoves();
        stats();
        qTable();
        qLearnerFreezes();
        qLearnerExploitsSimpleOpponents();
        matchLog();
        unevenStart();
        commandLine();
        replicationGame();
        replicationPolicies();
        replicationReachesPavlov();

        System.out.println(checks + " checks, " + failures + " failures");
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void payoffs() {
        check("both cooperate", 3, Payoffs.score(Move.COOPERATE, Move.COOPERATE));
        check("I cheat them", 5, Payoffs.score(Move.CHEAT, Move.COOPERATE));
        check("I get cheated", 0, Payoffs.score(Move.COOPERATE, Move.CHEAT));
        check("both cheat", 1, Payoffs.score(Move.CHEAT, Move.CHEAT));
    }

    private static void titForTat() {
        Strategy s = new TitForTat();
        check("TitForTat starts nice", Move.COOPERATE, s.chooseMove());
        s.observe(Move.COOPERATE, Move.CHEAT);
        check("TitForTat copies cheat", Move.CHEAT, s.chooseMove());
        s.observe(Move.CHEAT, Move.COOPERATE);
        check("TitForTat forgives", Move.COOPERATE, s.chooseMove());
    }

    private static void generousTitForTat() {
        Strategy never = new GenerousTitForTat(0, null);
        check("generous starts nice", Move.COOPERATE, never.chooseMove());
        never.observe(Move.COOPERATE, Move.CHEAT);
        check("forgiveness 0 is plain TitForTat", Move.CHEAT, never.chooseMove());

        Strategy always = new GenerousTitForTat(1, new Random(1));
        always.observe(Move.COOPERATE, Move.CHEAT);
        check("forgiveness 1 always lets it go", Move.COOPERATE, always.chooseMove());

        Strategy third = new GenerousTitForTat(1.0 / 3, new Random(1));
        third.observe(Move.COOPERATE, Move.CHEAT);
        int forgiven = 0;
        for (int i = 0; i < 3000; i++) {
            if (third.chooseMove() == Move.COOPERATE) {
                forgiven++;
            }
        }
        check("forgives about a third of the time", true, forgiven > 900 && forgiven < 1100);

        boolean rejected = false;
        try {
            new GenerousTitForTat(1.5, new Random(1));
        } catch (IllegalArgumentException e) {
            rejected = true;
        }
        check("rejects forgiveness above 1", true, rejected);
    }

    private static void grudger() {
        Strategy s = new Grudger();
        check("Grudger starts nice", Move.COOPERATE, s.chooseMove());
        s.observe(Move.COOPERATE, Move.CHEAT);
        s.observe(Move.CHEAT, Move.COOPERATE);
        check("Grudger never forgives", Move.CHEAT, s.chooseMove());
    }

    private static void simpleStrategies() {
        check("AlwaysCooperate", Move.COOPERATE, new AlwaysCooperate().chooseMove());
        check("AlwaysCheat", Move.CHEAT, new AlwaysCheat().chooseMove());

        Strategy random = new RandomStrategy(new Random(1));
        int cooperations = 0;
        for (int i = 0; i < 1000; i++) {
            if (random.chooseMove() == Move.COOPERATE) {
                cooperations++;
            }
        }
        check("Random plays both moves about equally", true, cooperations > 400 && cooperations < 600);
    }

    private static void matchScores() {
        check("TFT vs cheat", new Match.Result(9, 14),
                Match.play(new TitForTat(), new AlwaysCheat(), 10));
        check("cooperators", new Match.Result(30, 30),
                Match.play(new TitForTat(), new Grudger(), 10));
    }

    private static void evolutionReplacesPlayers() {
        Evolution e = new Evolution(
                List.of(Species.of(AlwaysCooperate::new), Species.of(AlwaysCheat::new)),
                5, 10, 2, new Random(1));
        e.step();
        check("2 cooperators removed", 3, e.counts().get("AlwaysCooperate"));
        check("2 cheaters copied", 7, e.counts().get("AlwaysCheat"));
        e.step();
        e.step();
        e.step();
        check("cooperators die out but stay listed", 0, e.counts().get("AlwaysCooperate"));
        check("population size is constant", 10, e.counts().get("AlwaysCheat"));
    }

    private static void evolutionNotifiesListeners() {
        Evolution e = new Evolution(Settings.species(new Random(1)), 5, 10, 5, new Random(1));
        List<Integer> seen = new ArrayList<>();
        e.addListener((generation, counts) -> seen.add(generation));
        e.step();
        e.step();
        check("listener sees start and every step", List.of(0, 1, 2), seen);
    }

    private static void evolutionIsRepeatable() {
        check("same seed, same result", run(7), run(7));
    }

    private static void noiseFlipsMoves() {
        check("opposite", Move.CHEAT, Move.COOPERATE.opposite());
        check("full noise turns cooperators into cheaters", new Match.Result(10, 10),
                Match.play(new AlwaysCooperate(), new AlwaysCooperate(), 10, 1.0, new Random(1)));
        check("zero noise changes nothing", new Match.Result(30, 30),
                Match.play(new AlwaysCooperate(), new AlwaysCooperate(), 10, 0.0, null));

        // Most rounds stay at 3 points each, so over a long match the average
        // drops only a little, to about 2.89.
        Match.Result noisy = Match.play(
                new AlwaysCooperate(), new AlwaysCooperate(), 10000, 0.1, new Random(1));
        double average = (noisy.scoreA() + noisy.scoreB()) / 20000.0;
        check("10% noise lowers the average to about 2.89", true, average > 2.86 && average < 2.92);
    }

    private static void stats() {
        Stats s = Stats.of(new double[] {2, 4, 4, 6});
        check("mean", 4.0, s.mean());
        check("sample sd", true, Math.abs(s.sd() - Math.sqrt(8.0 / 3)) < 1e-9);
        check("min", 2.0, s.min());
        check("max", 6.0, s.max());
    }

    private static void qTable() {
        QTable table = new QTable();
        int next = QTable.state(Move.COOPERATE, Move.COOPERATE);
        table.update(QTable.START, Move.CHEAT, 5, next, 0.1, 0.9);
        check("first update is alpha * reward", 0.5, table.value(QTable.START, Move.CHEAT));
        table.update(next, Move.COOPERATE, 3, QTable.START, 0.5, 0.9);
        check("update adds discounted future", true,
                Math.abs(table.value(next, Move.COOPERATE) - 0.5 * (3 + 0.9 * 0.5)) < 1e-9);
        check("picks the higher value", Move.CHEAT, table.best(QTable.START, new Random(1)));

        List<Integer> states = new ArrayList<>(List.of(QTable.START));
        for (Move mine : Move.values()) {
            for (Move theirs : Move.values()) {
                states.add(QTable.state(mine, theirs));
            }
        }
        check("each situation has its own state", List.of(0, 1, 2, 3, 4), states);
    }

    private static void qLearnerFreezes() {
        QTable table = new QTable();
        Match.play(new QLearner(table, 0, 0, 0.9, new Random(1)), new AlwaysCooperate(), 20);
        check("alpha 0 learns nothing", 0.0, table.value(QTable.START, Move.CHEAT));
    }

    private static void qLearnerExploitsSimpleOpponents() {
        for (Strategy opponent : List.of(new AlwaysCooperate(), new AlwaysCheat())) {
            QTable table = new QTable();
            Training.standard(0.9).train(table, epsilon -> opponent, new Random(1));
            Match.Result result = Match.play(
                    new QLearner(table, 0, 0, 0.9, new Random(1)), opponent, 10);
            int expected = opponent instanceof AlwaysCooperate ? 50 : 10;
            check("learner cheats " + opponent.name(), expected, result.scoreA());
        }
    }

    private static void matchLog() {
        List<MatchLog.Round> log = MatchLog.play(new TitForTat(), new AlwaysCheat(), 3, 0, null);
        check("log has every round", 3, log.size());
        check("first round", new MatchLog.Round(Move.COOPERATE, Move.CHEAT, false, false, 0, 5), log.get(0));
        check("second round", new MatchLog.Round(Move.CHEAT, Move.CHEAT, false, false, 1, 1), log.get(1));
        MatchLog.Round noisy = MatchLog.play(
                new AlwaysCooperate(), new AlwaysCooperate(), 1, 1.0, new Random(1)).get(0);
        check("noise is marked", new MatchLog.Round(Move.CHEAT, Move.CHEAT, true, true, 1, 1), noisy);
    }

    private static void unevenStart() {
        Random random = new Random(1);
        Map<Species, Integer> start = new LinkedHashMap<>();
        for (Species s : Settings.allSpecies(random)) {
            start.put(s, s.name().equals("GenerousTitForTat") ? 0 : 5);
        }
        Evolution e = new Evolution(start, Settings.ROUNDS, Settings.REPLACED, 0, random);
        for (int i = 0; i < Settings.GENERATIONS; i++) {
            e.step();
        }
        // The app's default setup must give the run described in the README.
        check("README run: Grudger", 16, e.counts().get("Grudger"));
        check("README run: TitForTat", 9, e.counts().get("TitForTat"));
        check("unused species stays at 0", 0, e.counts().get("GenerousTitForTat"));
    }

    private static void commandLine() {
        check("no arguments are fine", null, App.argumentProblem(new String[] {}));
        check("seed and noise are fine", null, App.argumentProblem(new String[] {"3", "0.05"}));
        check("negative seed", true, App.argumentProblem(new String[] {"-1"}) != null);
        check("too much noise", true, App.argumentProblem(new String[] {"1", "0.9"}) != null);
        check("NaN noise", true, App.argumentProblem(new String[] {"1", "NaN"}) != null);
        check("not a number", true, App.argumentProblem(new String[] {"abc"}) != null);
    }

    private static void replicationGame() {
        Game paper = Game.paper(1.8);
        check("paper temptation", 3.8, paper.reward(Move.CHEAT, Move.COOPERATE));
        check("paper sucker", 1.8, paper.reward(Move.COOPERATE, Move.CHEAT));
        check("paper threshold is 0.125", true, Math.abs(paper.pavlovThreshold() - 0.125) < 1e-9);
        check("5/3/1/0 threshold is 1", 1.0, Game.classic().pavlovThreshold());
    }

    private static void replicationPolicies() {
        check("cooperates whatever happened", Policy.ALWAYS_COOPERATE, Policy.of(new QTable(2, 1)));
        check("starting table cheats", Policy.ALWAYS_CHEAT, Policy.of(new QTable(1, 2)));
        QTable table = new QTable(1, 2);
        table.update(QTable.state(Move.CHEAT, Move.CHEAT), Move.COOPERATE, 100, 0, 1, 0);
        check("cooperates only after mutual cheating", Policy.LOSE_SHIFT, Policy.of(table));
        table.update(QTable.state(Move.COOPERATE, Move.COOPERATE), Move.COOPERATE, 100, 0, 1, 0);
        check("Pavlov", Policy.PAVLOV, Policy.of(table));
    }

    /** Theorem 3.2 of the paper: with no exploration the learner ends at Pavlov. */
    private static void replicationReachesPavlov() {
        SelfPlay.Tables tables = SelfPlay.run(Setup.paper(), 0.1, 0, new Random(1));
        check("shared table", true, tables.first() == tables.second());
        check("ends at Pavlov", Policy.PAVLOV, Policy.of(tables.first()));
    }

    private static Map<String, Integer> run(long seed) {
        Random random = new Random(seed);
        Evolution e = new Evolution(Settings.species(random), 5, 10, 5, random);
        for (int i = 0; i < 10; i++) {
            e.step();
        }
        return e.counts();
    }

    private static void check(String name, Object expected, Object actual) {
        checks++;
        if (!Objects.equals(expected, actual)) {
            failures++;
            System.out.println("FAIL " + name + ": expected " + expected + " but got " + actual);
        }
    }
}
