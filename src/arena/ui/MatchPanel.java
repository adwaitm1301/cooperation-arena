package arena.ui;

import arena.Settings;
import arena.core.MatchLog;
import arena.core.Move;
import arena.core.Strategy;
import arena.evolution.Species;
import arena.learning.QLearner;
import arena.learning.QTable;
import arena.learning.Training;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** The match tab: two players, every round shown. */
public class MatchPanel extends JPanel {

    private static final String LEARNER = "QLearner (trains against B first)";
    private static final double GAMMA = 0.95;

    private final JComboBox<String> playerA = new JComboBox<>();
    private final JComboBox<String> playerB = new JComboBox<>();
    private final JSpinner rounds = new JSpinner(new SpinnerNumberModel(Settings.ROUNDS, 1, 100, 1));
    private final JSpinner noise = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 0.5, 0.01));
    private final JSpinner seed = new JSpinner(new SpinnerNumberModel(1, 0, Integer.MAX_VALUE, 1));
    private final JLabel total = new JLabel(" ");
    private final DefaultTableModel table = new DefaultTableModel(
            new String[] {"Round", "A plays", "B plays", "A gets", "B gets"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public MatchPanel() {
        super(new BorderLayout());
        for (Species s : Settings.allSpecies(new Random())) {
            playerA.addItem(s.name());
            playerB.addItem(s.name());
        }
        playerA.addItem(LEARNER);
        playerB.setSelectedItem("AlwaysCheat");

        JButton play = new JButton("Play match");
        play.addActionListener(event -> play());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("A"));
        controls.add(playerA);
        controls.add(new JLabel("B"));
        controls.add(playerB);
        controls.add(new JLabel("Rounds"));
        controls.add(rounds);
        controls.add(new JLabel("Noise"));
        controls.add(noise);
        controls.add(new JLabel("Seed"));
        controls.add(seed);
        controls.add(play);

        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(table)), BorderLayout.CENTER);
        add(total, BorderLayout.SOUTH);
        play();
    }

    private void play() {
        Random random = new Random((Integer) seed.getValue());
        List<Species> species = Settings.allSpecies(random);
        Species b = species.get(playerB.getSelectedIndex());
        Strategy a = LEARNER.equals(playerA.getSelectedItem())
                ? trained(b, random)
                : species.get(playerA.getSelectedIndex()).create();

        table.setRowCount(0);
        int scoreA = 0;
        int scoreB = 0;
        int number = 1;
        for (MatchLog.Round r : MatchLog.play(a, b.create(), (Integer) rounds.getValue(),
                (Double) noise.getValue(), random)) {
            table.addRow(new Object[] {number++, describe(r.moveA(), r.flippedA()),
                describe(r.moveB(), r.flippedB()), r.pointsA(), r.pointsB()});
            scoreA += r.pointsA();
            scoreB += r.pointsB();
        }
        total.setText("Total: A = " + scoreA + ", B = " + scoreB);
    }

    /** Trains a learner against B without noise, then freezes what it learned. */
    private static Strategy trained(Species opponent, Random random) {
        QTable learned = new QTable();
        Training.standard(GAMMA).train(learned, epsilon -> opponent.create(), random);
        return new QLearner(learned, 0, 0, GAMMA, random);
    }

    private static String describe(Move move, boolean flipped) {
        String text = move == Move.COOPERATE ? "cooperate" : "cheat";
        return flipped ? text + "  (mistake)" : text;
    }
}
