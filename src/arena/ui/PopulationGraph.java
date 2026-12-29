package arena.ui;

import arena.evolution.PopulationListener;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;

/** Line chart of players per species over generations. */
public class PopulationGraph extends JPanel implements PopulationListener {

    private static final Color[] COLORS = {
        new Color(0x0072B2), new Color(0xE69F00), new Color(0xD55E00),
        new Color(0x999999), new Color(0x009E73), new Color(0xCC79A7)
    };
    private static final int LEFT = 50;
    private static final int RIGHT = 200;
    private static final int TOP = 30;
    private static final int BOTTOM = 45;

    private final List<Map<String, Integer>> history = new ArrayList<>();
    private int generations;

    public PopulationGraph(int generations) {
        this.generations = generations;
        setPreferredSize(new Dimension(800, 450));
        setBackground(Color.WHITE);
    }

    /** Clears the chart for a new run. */
    public void reset(int generations) {
        this.generations = generations;
        history.clear();
        repaint();
    }

    @Override
    public void onGeneration(int generation, Map<String, Integer> counts) {
        history.add(counts);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (history.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth() - LEFT - RIGHT;
        int height = getHeight() - TOP - BOTTOM;
        int total = history.get(0).values().stream().mapToInt(Integer::intValue).sum();

        drawAxes(g2, width, height, total);

        int series = 0;
        for (String name : history.get(0).keySet()) {
            g2.setColor(COLORS[series % COLORS.length]);
            // A different line width per series keeps overlapping lines visible.
            g2.setStroke(new BasicStroke(6f - series, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int gen = 1; gen < history.size(); gen++) {
                g2.drawLine(x(gen - 1, width), y(history.get(gen - 1).get(name), height, total),
                        x(gen, width), y(history.get(gen).get(name), height, total));
            }
            int legendY = TOP + 20 * series + 10;
            g2.fillRect(LEFT + width + 20, legendY - 8, 14, 8);
            g2.setColor(Color.BLACK);
            g2.drawString(name + ": " + history.get(history.size() - 1).get(name), LEFT + width + 40, legendY);
            series++;
        }
        g2.dispose();
    }

    private void drawAxes(Graphics2D g2, int width, int height, int total) {
        FontMetrics font = g2.getFontMetrics();
        g2.setColor(Color.BLACK);
        g2.drawString("Players per strategy, generation " + (history.size() - 1), LEFT, TOP - 10);
        for (int players = 0; players <= total; players += 5) {
            int py = y(players, height, total);
            g2.setColor(new Color(0xDDDDDD));
            g2.drawLine(LEFT, py, LEFT + width, py);
            g2.setColor(Color.BLACK);
            String label = String.valueOf(players);
            g2.drawString(label, LEFT - 8 - font.stringWidth(label), py + 4);
        }
        // About ten labels at most, so long runs stay readable.
        int labelStep = Math.max(5, generations / 50 * 5);
        for (int gen = 0; gen <= generations; gen += labelStep) {
            String label = String.valueOf(gen);
            g2.drawString(label, x(gen, width) - font.stringWidth(label) / 2, TOP + height + 18);
        }
        g2.drawString("generation", LEFT + width / 2 - 30, TOP + height + 36);
        g2.drawLine(LEFT, TOP, LEFT, TOP + height);
        g2.drawLine(LEFT, TOP + height, LEFT + width, TOP + height);
    }

    private int x(int generation, int width) {
        return LEFT + generation * width / generations;
    }

    private int y(int players, int height, int total) {
        return TOP + height - players * height / total;
    }
}
