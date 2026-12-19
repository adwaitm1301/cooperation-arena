package arena.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** A match with every round written down, so it can be shown move by move. */
public final class MatchLog {

    /** A flipped move is one that noise changed. */
    public record Round(Move moveA, Move moveB, boolean flippedA, boolean flippedB,
            int pointsA, int pointsB) {
    }

    private MatchLog() {
    }

    public static List<Round> play(Strategy a, Strategy b, int rounds, double noise, Random random) {
        Recorder first = new Recorder(a);
        Recorder second = new Recorder(b);
        Match.play(first, second, rounds, noise, random);

        List<Round> log = new ArrayList<>();
        for (int i = 0; i < rounds; i++) {
            Move moveA = first.played.get(i);
            Move moveB = second.played.get(i);
            log.add(new Round(moveA, moveB,
                    moveA != first.chosen.get(i), moveB != second.chosen.get(i),
                    Payoffs.score(moveA, moveB), Payoffs.score(moveB, moveA)));
        }
        return log;
    }

    /** Decorator: remembers what a strategy chose and what was actually played. */
    private static final class Recorder implements Strategy {

        private final Strategy inner;
        private final List<Move> chosen = new ArrayList<>();
        private final List<Move> played = new ArrayList<>();

        Recorder(Strategy inner) {
            this.inner = inner;
        }

        @Override
        public String name() {
            return inner.name();
        }

        @Override
        public Move chooseMove() {
            Move move = inner.chooseMove();
            chosen.add(move);
            return move;
        }

        @Override
        public void observe(Move myMove, Move opponentMove) {
            played.add(myMove);
            inner.observe(myMove, opponentMove);
        }
    }
}
