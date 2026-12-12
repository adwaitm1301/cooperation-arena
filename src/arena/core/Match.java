package arena.core;

import java.util.Random;

/**
 * Plays a fixed number of rounds between two strategies.
 * With noise p, each chosen move is flipped with probability p. Both players
 * see and are scored on what was actually played, not what was intended.
 */
public final class Match {

    public record Result(int scoreA, int scoreB) {
    }

    private Match() {
    }

    public static Result play(Strategy a, Strategy b, int rounds) {
        return play(a, b, rounds, 0, null);
    }

    public static Result play(Strategy a, Strategy b, int rounds, double noise, Random random) {
        int scoreA = 0;
        int scoreB = 0;
        for (int i = 0; i < rounds; i++) {
            // Both choose before either one observes, so moves are simultaneous.
            Move moveA = disturb(a.chooseMove(), noise, random);
            Move moveB = disturb(b.chooseMove(), noise, random);
            scoreA += Payoffs.score(moveA, moveB);
            scoreB += Payoffs.score(moveB, moveA);
            a.observe(moveA, moveB);
            b.observe(moveB, moveA);
        }
        return new Result(scoreA, scoreB);
    }

    private static Move disturb(Move move, double noise, Random random) {
        // No random number is drawn without noise, so noise-free runs stay unchanged.
        return noise > 0 && random.nextDouble() < noise ? move.opposite() : move;
    }
}
