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

The arguments are the random seed and an optional noise level (`java -cp out arena.App 1 0.05`). A window shows the population live and the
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

## Noise

With noise `p`, every chosen move is flipped with probability `p`. Both players
see and are scored on the move that was actually played.

Setup: 500 seeds (1 to 500) at each noise level, 100 generations per run.
A strategy "survives" if it still has at least one player at the end.

```
javac -d out -sourcepath src src/arena/experiment/NoiseExperiment.java
java -cp out arena.experiment.NoiseExperiment
```

This rewrites [`results/noise_runs.csv`](results/noise_runs.csv) (every run) and
[`results/noise_summary.csv`](results/noise_summary.csv) (includes min and max).

**Runs in which the strategy survived**

| Noise p | TitForTat | Grudger | AlwaysCooperate | AlwaysCheat | Random |
|---|---|---|---|---|---|
| 0.0 | 37.2% | 79.6% | 8.2% | 0.0% | 0.0% |
| 0.01 | 50.8% | 49.4% | 20.4% | 0.0% | 0.0% |
| 0.05 | 88.2% | 11.8% | 5.8% | 0.0% | 0.0% |
| 0.1 | 69.8% | 30.2% | 0.0% | 0.0% | 0.0% |
| 0.2 | 0.0% | 25.2% | 0.0% | 74.8% | 0.0% |

**Players at the end, mean ± standard deviation (out of 25)**

| Noise p | TitForTat | Grudger | AlwaysCooperate | AlwaysCheat | Random |
|---|---|---|---|---|---|
| 0.0 | 6.30 ± 9.68 | 17.25 ± 10.42 | 1.45 ± 5.38 | 0.00 ± 0.00 | 0.00 ± 0.00 |
| 0.01 | 10.80 ± 11.27 | 12.28 ± 12.45 | 1.92 ± 4.08 | 0.00 ± 0.00 | 0.00 ± 0.00 |
| 0.05 | 21.39 ± 8.29 | 2.95 ± 8.07 | 0.66 ± 2.73 | 0.00 ± 0.00 | 0.00 ± 0.00 |
| 0.1 | 17.45 ± 11.49 | 7.55 ± 11.49 | 0.00 ± 0.00 | 0.00 ± 0.00 | 0.00 ± 0.00 |
| 0.2 | 0.00 ± 0.00 | 6.30 ± 10.86 | 0.00 ± 0.00 | 18.70 ± 10.86 | 0.00 ± 0.00 |

What the numbers show:

- With no noise or 1% noise, TitForTat and Grudger are the main survivors.
- At 5% and 10% noise, TitForTat survives far more often than Grudger.
- At 20% noise TitForTat never survives, and AlwaysCheat survives in most runs.
- AlwaysCheat and Random never survive at 10% noise or below.

The standard deviations are large because runs tend to end with one strategy
holding most or all of the places, so the mean sits between very different outcomes.

My interpretation (not tested separately): a single accidental cheat makes
Grudger hostile for the rest of the match, while TitForTat can recover. At high
noise, forgiving stops paying and Grudger behaves almost like AlwaysCheat.

## Design

- `Strategy` is an interface; each behaviour is its own class.
- `Species` pairs a name with a factory, so every match gets fresh objects.
- `Evolution` tells `PopulationListener`s about each generation (Observer pattern).
  The Swing graph and the console printer are two listeners.

## Limitations

- The population is tiny (25), so chance has a big effect.
- Only five hand-written strategies, and no mutation: a strategy that dies out never comes back.
- Fixed match length and payoffs. Results may differ with longer matches.
- Noise results cover five levels and one population setup, measured at generation 100;
  some runs still had more than one strategy at that point.
