package arena.evolution;

import arena.core.Match;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Each generation everyone plays everyone, then the lowest scorers are
 * removed and the highest scorers are copied.
 */
public class Evolution {

    private final List<Species> species;
    private final List<Species> population = new ArrayList<>();
    private final List<PopulationListener> listeners = new ArrayList<>();
    private final int rounds;
    private final int replaced;
    private final double noise;
    private final Random random;
    private int generation;

    public Evolution(List<Species> species, int playersPerSpecies, int rounds, int replaced, Random random) {
        this(species, playersPerSpecies, rounds, replaced, 0, random);
    }

    public Evolution(List<Species> species, int playersPerSpecies, int rounds, int replaced,
            double noise, Random random) {
        this(sameCount(species, playersPerSpecies), rounds, replaced, noise, random);
    }

    /**
     * Starts with a different number of players for each species. The map's order
     * is the order of play, so pass an ordered map for repeatable runs.
     */
    public Evolution(Map<Species, Integer> start, int rounds, int replaced, double noise, Random random) {
        this.species = List.copyOf(start.keySet());
        for (Species s : species) {
            for (int i = 0; i < start.get(s); i++) {
                population.add(s);
            }
        }
        if (replaced < 0 || 2 * replaced > population.size()) {
            throw new IllegalArgumentException("cannot replace " + replaced + " of " + population.size());
        }
        this.rounds = rounds;
        this.replaced = replaced;
        this.noise = noise;
        this.random = random;
    }

    private static Map<Species, Integer> sameCount(List<Species> species, int players) {
        Map<Species, Integer> start = new LinkedHashMap<>();
        for (Species s : species) {
            start.put(s, players);
        }
        return start;
    }

    public void addListener(PopulationListener listener) {
        listeners.add(listener);
        listener.onGeneration(generation, counts());
    }

    public void step() {
        int[] scores = playEveryone();

        List<Integer> ranking = new ArrayList<>();
        for (int i = 0; i < population.size(); i++) {
            ranking.add(i);
        }
        // Shuffle first: the sort keeps equal scores in their current order,
        // so this makes ties random instead of favouring one species.
        Collections.shuffle(ranking, random);
        ranking.sort(Comparator.comparingInt((Integer i) -> scores[i]));

        List<Species> next = new ArrayList<>();
        for (int i : ranking.subList(replaced, ranking.size())) {
            next.add(population.get(i));
        }
        for (int i : ranking.subList(ranking.size() - replaced, ranking.size())) {
            next.add(population.get(i));
        }
        population.clear();
        population.addAll(next);

        generation++;
        Map<String, Integer> counts = counts();
        for (PopulationListener listener : listeners) {
            listener.onGeneration(generation, counts);
        }
    }

    /** Players per species, including species that have died out. */
    public Map<String, Integer> counts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Species s : species) {
            counts.put(s.name(), 0);
        }
        for (Species s : population) {
            counts.merge(s.name(), 1, Integer::sum);
        }
        return counts;
    }

    public int generation() {
        return generation;
    }

    private int[] playEveryone() {
        int[] scores = new int[population.size()];
        for (int i = 0; i < population.size(); i++) {
            for (int j = i + 1; j < population.size(); j++) {
                Match.Result result = Match.play(
                        population.get(i).create(), population.get(j).create(), rounds, noise, random);
                scores[i] += result.scoreA();
                scores[j] += result.scoreB();
            }
        }
        return scores;
    }
}
