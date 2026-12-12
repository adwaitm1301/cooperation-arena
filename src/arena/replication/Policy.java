package arena.replication;

import arena.core.Move;
import arena.learning.QTable;

/** Names the behaviour a table has settled on: what it would play after each kind of round. */
public enum Policy {
    PAVLOV, LOSE_SHIFT, ALWAYS_CHEAT, GRIM, ALWAYS_COOPERATE, OTHER;

    public static Policy of(QTable table) {
        boolean cc = prefersCooperate(table, Move.COOPERATE, Move.COOPERATE);
        boolean cd = prefersCooperate(table, Move.COOPERATE, Move.CHEAT);
        boolean dc = prefersCooperate(table, Move.CHEAT, Move.COOPERATE);
        boolean dd = prefersCooperate(table, Move.CHEAT, Move.CHEAT);
        if (cc && cd && dc && dd) {
            return ALWAYS_COOPERATE;
        }
        if (cd || dc) {
            return OTHER;
        }
        if (cc) {
            return dd ? PAVLOV : GRIM;
        }
        return dd ? LOSE_SHIFT : ALWAYS_CHEAT;
    }

    private static boolean prefersCooperate(QTable table, Move mine, Move theirs) {
        int state = QTable.state(mine, theirs);
        return table.value(state, Move.COOPERATE) > table.value(state, Move.CHEAT);
    }
}
