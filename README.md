# Evolution of Cooperation Arena

A small multi-agent simulation in plain Java (no libraries). Strategies play the
repeated prisoner's dilemma against each other, and the population evolves:
low scorers are removed and high scorers are copied.

![Population per strategy over 30 generations, seed 1](docs/graph.png)

## Rules

| You / them | Cooperate | Cheat |
|------------|-----------|-------|
| **Cooperate** | 3 | 0 |
| **Cheat**     | 5 | 1 |

- 25 players to start: 5 of each strategy.
- Each generation every pair plays a 10-round match, with fresh strategy objects.
- Then the 5 lowest scorers are removed and the 5 highest are copied. Ties are broken at random.

| Strategy | Behaviour |
|----------|-----------|
| TitForTat | Cooperates first, then copies the opponent's last move |
| AlwaysCooperate | Always cooperates |
| AlwaysCheat | Always cheats |
| Random | Coin flip every round |
| Grudger | Cooperates until cheated once, then always cheats |

## Run it

Needs JDK 17 or newer.

```
javac -d out -sourcepath src src/arena/App.java
java -cp out arena.App 1
```

The last argument is the random seed. A window shows the population live and the
console prints the counts.

## Tests

No JUnit, just a `main` method that exits with code 1 on failure.

```
javac -d out -sourcepath src test/arena/AllTests.java
java -cp out arena.AllTests
```

## One run (seed 1)

The graph above. AlwaysCheat rises from 5 to 7 players in the first generation
and is gone by generation 3. After 30 generations there are 16 Grudgers and
9 TitForTats. This is a single run, not a general result.

Without mistakes, TitForTat and Grudger always cooperate with each other, so
once only they are left their scores tie and the split just drifts with the
random tie-breaking.

## Design

- `Strategy` is an interface; each behaviour is its own class.
- `Species` pairs a name with a factory, so every match gets fresh objects.
- `Evolution` tells `PopulationListener`s about each generation (Observer pattern).
  The Swing graph and the console printer are two listeners.

## Limitations

- The population is tiny (25), so chance has a big effect.
- Only five hand-written strategies, and no mutation: a strategy that dies out never comes back.
- Fixed match length and payoffs.
