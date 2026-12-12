package arena.strategy;

import arena.core.Move;
import arena.core.Strategy;

public class AlwaysCheat implements Strategy {

    @Override
    public String name() {
        return "AlwaysCheat";
    }

    @Override
    public Move chooseMove() {
        return Move.CHEAT;
    }
}
