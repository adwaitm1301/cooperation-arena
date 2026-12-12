package arena;

import arena.evolution.Evolution;
import arena.ui.PopulationGraph;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Runs the arena with a live graph.
 * Usage: java -cp out arena.App [seed]
 */
public final class App {

    private static final int DELAY_MS = 300;

    private App() {
    }

    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 1;
        SwingUtilities.invokeLater(() -> show(seed));
    }

    private static void show(long seed) {
        Random random = new Random(seed);
        Evolution evolution = new Evolution(Settings.species(random),
                Settings.PLAYERS_PER_SPECIES, Settings.ROUNDS, Settings.REPLACED, random);

        PopulationGraph graph = new PopulationGraph(Settings.GENERATIONS);
        evolution.addListener(graph);
        evolution.addListener((generation, counts) -> System.out.println(generation + " " + counts));

        JFrame frame = new JFrame("Evolution of Cooperation Arena (seed " + seed + ")");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(graph);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // A Swing timer steps on the UI thread, so no extra threading is needed.
        Timer timer = new Timer(DELAY_MS, null);
        timer.addActionListener(event -> {
            evolution.step();
            if (evolution.generation() >= Settings.GENERATIONS) {
                timer.stop();
            }
        });
        timer.start();
    }
}
