package arena.evolution;

import java.util.Map;

/** Observer: told how many players each species has after every generation. */
public interface PopulationListener {

    void onGeneration(int generation, Map<String, Integer> counts);
}
