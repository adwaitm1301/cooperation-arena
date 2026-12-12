package arena.evolution;

import arena.core.Strategy;
import java.util.function.Supplier;

/** A kind of player: its name plus a factory that makes a fresh Strategy for each match. */
public record Species(String name, Supplier<Strategy> factory) {

    public static Species of(Supplier<Strategy> factory) {
        return new Species(factory.get().name(), factory);
    }

    public Strategy create() {
        return factory.get();
    }
}
