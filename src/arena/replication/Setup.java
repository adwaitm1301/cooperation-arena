package arena.replication;

/**
 * One version of the experiment. The paper's version is {@link #paper()}; each
 * "with" method changes exactly one thing about it.
 *
 * @param sharedTable   one table playing against itself, as in the paper
 * @param swapSecond    the second player reads the last round from its own side
 *                      (the paper's Algorithm 1); false copies the authors' notebook
 * @param hopefulStart  the paper's starting values; false starts at zero
 */
public record Setup(Game game, boolean sharedTable, boolean swapSecond, boolean hopefulStart,
        double gamma, int steps) {

    public static Setup paper() {
        return new Setup(Game.paper(1.8), true, true, true, 0.6, 2000);
    }

    public Setup withGame(Game other) {
        return new Setup(other, sharedTable, swapSecond, hopefulStart, gamma, steps);
    }

    public Setup withSeparateTables() {
        return new Setup(game, false, swapSecond, hopefulStart, gamma, steps);
    }

    public Setup withNotebookSecondPlayer() {
        return new Setup(game, sharedTable, false, hopefulStart, gamma, steps);
    }

    public Setup withSteps(int other) {
        return new Setup(game, sharedTable, swapSecond, hopefulStart, gamma, other);
    }

    public Setup withZeroStart() {
        return new Setup(game, sharedTable, swapSecond, false, gamma, steps);
    }
}
