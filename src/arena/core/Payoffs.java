package arena.core;

/** Points for one round: 5 / 3 / 1 / 0. */
public final class Payoffs {

    public static final int TEMPTATION = 5; // I cheat, they cooperate
    public static final int REWARD = 3;     // both cooperate
    public static final int PUNISHMENT = 1; // both cheat
    public static final int SUCKER = 0;     // I cooperate, they cheat

    private Payoffs() {
    }

    public static int score(Move mine, Move theirs) {
        if (mine == Move.COOPERATE) {
            return theirs == Move.COOPERATE ? REWARD : SUCKER;
        }
        return theirs == Move.COOPERATE ? TEMPTATION : PUNISHMENT;
    }
}
