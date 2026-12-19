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
        int seed = args.length > 0 ? Integer.parseInt(args[0]) : 1;
        double noise = args.length > 1 ? Double.parseDouble(args[1]) : 0;
        SwingUtilities.invokeLater(() -> window(seed, noise).setVisible(true));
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
