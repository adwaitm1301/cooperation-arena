package arena.core;

/**
 * A way of playing the repeated prisoner's dilemma.
 * One object plays one match, so it can safely keep memory in its fields.
 */
public interface Strategy {

    String name();

    Move chooseMove();

    /** Called after every round. Strategies without memory ignore it. */
    default void observe(Move myMove, Move opponentMove) {
    }
}
