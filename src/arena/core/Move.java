package arena.core;

/** The two things a player can do in one round. */
public enum Move {
    COOPERATE,
    CHEAT;

    public Move opposite() {
        return this == COOPERATE ? CHEAT : COOPERATE;
    }
}
