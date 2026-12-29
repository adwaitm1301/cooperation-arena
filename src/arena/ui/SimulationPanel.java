package arena.ui;

import arena.Settings;
import arena.evolution.Evolution;
import arena.evolution.Species;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;

/** The population tab: choose a setup, then watch it evolve. */
public class SimulationPanel extends JPanel {

    private static final int DELAY_MS = 300;
    public static final double MAX_NOISE = 0.5;

    private final JSpinner[] players;
    private final JSpinner seed;
    private final JSpinner noise;
    private final JSpinner generations = number(Settings.GENERATIONS, 5, 200, 5);
    private final JButton start = new JButton("Start");
    private final JButton step = new JButton("Step");
    private final JButton reset = new JButton("Reset");
    private final JLabel status = new JLabel(" ");
    private final PopulationGraph graph = new PopulationGraph(Settings.GENERATIONS);
    private final Timer timer = new Timer(DELAY_MS, event -> advance());
    private Evolution evolution;

    public SimulationPanel(long initialSeed, double initialNoise) {
        super(new BorderLayout());
        seed = number((int) initialSeed, 0, Integer.MAX_VALUE, 1);
        noise = new JSpinner(new SpinnerNumberModel(initialNoise, 0.0, MAX_NOISE, 0.01));

        List<Species> species = Settings.allSpecies(new Random());
        players = new JSpinner[species.size()];
        JPanel counts = new JPanel(new GridLayout(2, 0, 8, 2));
        for (Species s : species) {
            counts.add(new JLabel(s.name()));
        }
        for (int i = 0; i < players.length; i++) {
            // GenerousTitForTat is the last one and starts at 0, so the default run is the README's.
            int initial = i < players.length - 1 ? Settings.PLAYERS_PER_SPECIES : 0;
            players[i] = number(initial, 0, 25, 1);
            players[i].addChangeListener(event -> restart());
            counts.add(players[i]);
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(new JLabel("Seed"));
        buttons.add(seed);
        buttons.add(new JLabel("Noise"));
        buttons.add(noise);
        buttons.add(new JLabel("Generations"));
        buttons.add(generations);
        buttons.add(start);
        buttons.add(step);
        buttons.add(reset);

        seed.addChangeListener(event -> restart());
        noise.addChangeListener(event -> restart());
        generations.addChangeListener(event -> restart());
        start.addActionListener(event -> toggle());
        step.addActionListener(event -> advance());
        reset.addActionListener(event -> restart());

        JPanel controls = new JPanel(new BorderLayout());
        controls.add(counts, BorderLayout.NORTH);
        controls.add(buttons, BorderLayout.SOUTH);
        add(controls, BorderLayout.NORTH);
        add(graph, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        restart();
    }

    private static JSpinner number(int value, int min, int max, int stepSize) {
        return new JSpinner(new SpinnerNumberModel(value, min, max, stepSize));
    }

    /** Builds a new run from the current settings. */
    private void restart() {
        pause();
        Random random = new Random((Integer) seed.getValue());
        Map<Species, Integer> population = new LinkedHashMap<>();
        List<Species> species = Settings.allSpecies(random);
        for (int i = 0; i < players.length; i++) {
            population.put(species.get(i), (Integer) players[i].getValue());
        }
        graph.reset((Integer) generations.getValue());
        try {
            evolution = new Evolution(population, Settings.ROUNDS, Settings.REPLACED,
                    (Double) noise.getValue(), random);
            evolution.addListener(graph);
            status.setText("Press Start, or Step for one generation at a time.");
        } catch (IllegalArgumentException e) {
            evolution = null;
            status.setText("Add more players: at least " + 2 * Settings.REPLACED + " are needed.");
        }
        start.setEnabled(evolution != null);
        step.setEnabled(evolution != null);
    }

    private void toggle() {
        if (timer.isRunning()) {
            pause();
        } else if (!finished()) {
            timer.start();
            start.setText("Pause");
        }
    }

    private void pause() {
        timer.stop();
        start.setText("Start");
    }

    private void advance() {
        if (finished()) {
            return;
        }
        evolution.step();
        status.setText("Generation " + evolution.generation() + ": " + evolution.counts());
        if (finished()) {
            pause();
        }
    }

    private boolean finished() {
        return evolution == null || evolution.generation() >= (Integer) generations.getValue();
    }
}
