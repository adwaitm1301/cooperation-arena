package arena.core;

/** Plays a fixed number of rounds between two strategies. */
public final class Match {

    public record Result(int scoreA, int scoreB) {
    }

    private Match() {
    }

    public static Result play(Strategy a, Strategy b, int rounds) {
        int scoreA = 0;
        int scoreB = 0;
        for (int i = 0; i < rounds; i++) {
            // Both choose before either one observes, so moves are simultaneous.
            Move moveA = a.chooseMove();
            Move moveB = b.chooseMove();
            scoreA += Payoffs.score(moveA, moveB);
            scoreB += Payoffs.score(moveB, moveA);
            a.observe(moveA, moveB);
            b.observe(moveB, moveA);
        }
        return new Result(scoreA, scoreB);
    }
}
