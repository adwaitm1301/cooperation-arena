package arena.strategy;

import arena.core.Move;
import arena.core.Strategy;
import java.util.Random;

/** Flips a coin every round. The Random is passed in so runs can be repeated. */
public class RandomStrategy implements Strategy {

    private final Random random;

    public RandomStrategy(Random random) {
        this.random = random;
    }

    @Override
    public String name() {
        return "Random";
    }

    @Override
    public Move chooseMove() {
        return random.nextBoolean() ? Move.COOPERATE : Move.CHEAT;
    }
}
