package arena;

import arena.evolution.Species;
import arena.strategy.AlwaysCheat;
import arena.strategy.AlwaysCooperate;
import arena.strategy.GenerousTitForTat;
import arena.strategy.Grudger;
import arena.strategy.RandomStrategy;
import arena.strategy.TitForTat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The default arena, shared by the app and the experiments. */
public final class Settings {

    public static final int PLAYERS_PER_SPECIES = 5;
    public static final int ROUNDS = 10;
    public static final int REPLACED = 5;
    public static final int GENERATIONS = 30;

    /** Forgiveness used for GenerousTitForTat in the app. */
    public static final double FORGIVENESS = 0.1;

    private Settings() {
    }

    /** The default five plus GenerousTitForTat, for the app's controls. */
    public static List<Species> allSpecies(Random random) {
        List<Species> all = new ArrayList<>(species(random));
        all.add(Species.of(() -> new GenerousTitForTat(FORGIVENESS, random)));
        return all;
    }

    public static List<Species> species(Random random) {
        return List.of(
                Species.of(TitForTat::new),
                Species.of(AlwaysCooperate::new),
                Species.of(AlwaysCheat::new),
                Species.of(() -> new RandomStrategy(random)),
                Species.of(Grudger::new));
    }
}
