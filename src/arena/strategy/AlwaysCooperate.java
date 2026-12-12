package arena.strategy;

import arena.core.Move;
import arena.core.Strategy;

public class AlwaysCooperate implements Strategy {

    @Override
    public String name() {
        return "AlwaysCooperate";
    }

    @Override
    public Move chooseMove() {
        return Move.COOPERATE;
    }
}
