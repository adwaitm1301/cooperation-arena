package arena.replication;

import arena.core.Move;
import arena.core.Payoffs;

/** A prisoner's dilemma payoff table, so this experiment can use values other than 5/3/1/0. */
public record Game(double bothCooperate, double sucker, double temptation, double bothCheat) {

    /** Table 3 of Bertrand et al., with 1 &lt; g &lt; 2. */
    public static Game paper(double g) {
        return new Game(2 * g, g, 2 + g, 2);
    }

    /** The payoffs used in the rest of this project. */
    public static Game classic() {
        return new Game(Payoffs.REWARD, Payoffs.SUCKER, Payoffs.TEMPTATION, Payoffs.PUNISHMENT);
    }

    public double reward(Move mine, Move theirs) {
        if (mine == Move.COOPERATE) {
            return theirs == Move.COOPERATE ? bothCooperate : sucker;
        }
        return theirs == Move.COOPERATE ? temptation : bothCheat;
    }

    /** Pavlov against Pavlov can only be stable if gamma is at least this. */
    public double pavlovThreshold() {
        return (temptation - bothCooperate) / (bothCooperate - bothCheat);
    }
}
