package arena;

import arena.ui.MatchPanel;
import arena.ui.SimulationPanel;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/**
 * Opens the arena window: one tab for the evolving population, one for a single match.
 * Usage: java -cp out arena.App [seed] [noise]
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        String problem = argumentProblem(args);
        if (problem != null) {
            System.err.println(problem);
            System.err.println("Usage: java -cp out arena.App [seed] [noise]");
            System.exit(1);
        }
        int seed = args.length > 0 ? Integer.parseInt(args[0]) : 1;
        double noise = args.length > 1 ? Double.parseDouble(args[1]) : 0;
        SwingUtilities.invokeLater(() -> window(seed, noise).setVisible(true));
    }

    /** Says what is wrong with the command line, or returns null if it is fine. */
    static String argumentProblem(String[] args) {
        try {
            if (args.length > 0 && Integer.parseInt(args[0]) < 0) {
                return "The seed must be 0 or more.";
            }
            if (args.length > 1) {
                double noise = Double.parseDouble(args[1]);
                // Written this way round so that "NaN" is rejected too.
                if (!(noise >= 0 && noise <= SimulationPanel.MAX_NOISE)) {
                    return "Noise must be from 0 to " + SimulationPanel.MAX_NOISE + ".";
                }
            }
        } catch (NumberFormatException e) {
            return "The seed must be a whole number and noise a number.";
        }
        return null;
    }

    static JFrame window(int seed, double noise) {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Population", new SimulationPanel(seed, noise));
        tabs.addTab("One match", new MatchPanel());

        JFrame frame = new JFrame("Evolution of Cooperation Arena");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(tabs);
        frame.pack();
        frame.setLocationRelativeTo(null);
        return frame;
    }
}
