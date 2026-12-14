package arena.strategy;

import arena.core.Move;
import java.util.Random;

/**
 * TitForTat that sometimes lets a cheat go. When it would copy a cheat, it
 * cooperates instead with probability forgiveness.
 */
public class GenerousTitForTat extends TitForTat {

    private final double forgiveness;
    private final Random random;

    public GenerousTitForTat(double forgiveness, Random random) {
        if (forgiveness < 0 || forgiveness > 1) {
            throw new IllegalArgumentException("forgiveness must be from 0 to 1, got " + forgiveness);
        }
        this.forgiveness = forgiveness;
        this.random = random;
    }

    @Override
    public String name() {
        return "GenerousTitForTat";
    }

    @Override
    public Move chooseMove() {
        Move move = super.chooseMove();
        // No random number is drawn at forgiveness 0, so it then behaves exactly like TitForTat.
        if (move == Move.CHEAT && forgiveness > 0 && random.nextDouble() < forgiveness) {
            return Move.COOPERATE;
        }
        return move;
    }
}
