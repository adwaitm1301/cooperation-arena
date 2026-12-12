# Evolution of Cooperation Arena

A small multi-agent simulation in plain Java (no libraries). Strategies play the
repeated prisoner's dilemma against each other, and the population evolves:
low scorers are removed and high scorers are copied. A Q-learning player is
then tested against these strategies and against another learner.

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

## Q-learning player

### In simple words

The learner keeps a scorecard. For each situation (what both players did last
round, plus "match just started") and each move, it stores a guess: "how well
will things go if I play this move here?"

After every round it nudges the guess towards what really happened: the points
it just got, plus how good the new situation looks. Early in training it often
picks random moves to try things out, and does this less and less over time.

A setting called **gamma** says how much it cares about later rounds. At 0 only
this round counts. Close to 1, the future counts almost as much as now.

### The formula

For state `s`, move `a`, points `r` and next state `s'`:

```
Q(s,a)  <-  Q(s,a) + alpha * ( r + gamma * max Q(s',a') - Q(s,a) )
                                              a'
```

`alpha` is the size of the nudge (the learning rate).

### Setup

- alpha 0.1; exploration falls in a straight line from 1.0 to 0.01.
- Training: 2000 matches of 50 rounds. Each match has a fresh learner object and
  opponent; only the scorecard (`QTable`) carries over.
- Test: one match of 100 rounds with learning and exploration switched off.
- 200 seeds (1 to 200) for every setting.

```
javac -d out -sourcepath src src/arena/experiment/LearningExperiment.java
java -cp out arena.experiment.LearningExperiment
```

Raw data: [`results/qlearning_runs.csv`](results/qlearning_runs.csv),
summary: [`results/qlearning_summary.csv`](results/qlearning_summary.csv).

### Does it learn to cooperate? (gamma 0.95)

| Opponent | Learner cooperates | Learner points per round |
|---|---|---|
| TitForTat | 100.0% | 3.00 |
| Grudger | 100.0% | 3.00 |
| AlwaysCooperate | 0.0% | 5.00 |
| AlwaysCheat | 0.0% | 1.00 |
| Random | 2.3% | 2.96 |

It cooperates where cooperating pays (TitForTat, Grudger) and cheats where it
cannot be punished (AlwaysCooperate) or cooperating gets nothing back
(AlwaysCheat). Against Random, cheating is the best play, and the learner
mostly does.

### Predicting the switch against TitForTat

Three ways to play TitForTat, with their total value when later points are
shrunk by gamma each round:

| Way of playing | Points | Value |
|---|---|---|
| Always cheat | 5, 1, 1, 1, ... | `5 + gamma / (1 - gamma)` |
| Take turns cheating and cooperating | 5, 0, 5, 0, ... | `5 / (1 - gamma^2)` |
| Always cooperate | 3, 3, 3, ... | `3 / (1 - gamma)` |

Comparing them, the best choice changes at gamma = 1/4 and gamma = 2/3.

| gamma | Best play on paper | Learner cooperated |
|---|---|---|
| 0.0 | always cheat (0%) | 0.0% |
| 0.2 | always cheat (0%) | 0.0% |
| 0.3 | take turns (50%) | 50.0% |
| 0.45 | take turns (50%) | 50.0% |
| 0.6 | take turns (50%) | 50.0% |
| 0.75 | always cooperate (100%) | 100.0% |
| 0.9 | always cooperate (100%) | 100.0% |
| 0.95 | always cooperate (100%) | 100.0% |

The learner matched the prediction at every value tried.

### Two learners

A seed counts as "both cooperate" if each learner cooperated in at least 90% of
test rounds, and "both cheat" if each cooperated in at most 10%.

| gamma | Training matches | Both cooperate | Both cheat | Anything else |
|---|---|---|---|---|
| 0.0 | 2000 | 0.0% | 100.0% | 0.0% |
| 0.2 | 2000 | 0.0% | 100.0% | 0.0% |
| 0.3 | 2000 | 0.0% | 100.0% | 0.0% |
| 0.45 | 2000 | 0.0% | 100.0% | 0.0% |
| 0.6 | 2000 | 0.0% | 100.0% | 0.0% |
| 0.75 | 2000 | 1.5% | 98.0% | 0.5% |
| 0.9 | 2000 | 33.0% | 49.5% | 17.5% |
| 0.95 | 2000 | 3.0% | 76.0% | 21.0% |
| 0.9 | 20000 | 57.5% | 37.0% | 5.5% |
| 0.95 | 20000 | 72.5% | 19.0% | 8.5% |

- At gamma 0.6 and below, they always ended up cheating each other.
- With 2000 matches, gamma 0.9 gave more cooperation than 0.95. I added the
  20000-match runs to see whether training length was the reason. With ten times
  the training, 0.95 came out ahead, so the earlier drop depended on the short training.
- Even then, some seeds end with both cheating. Unlike TitForTat, the other
  learner keeps changing while you learn, so there is no guarantee of where the
  pair will end up.

## Design

- `Strategy` is an interface; each behaviour is its own class.
- `Species` pairs a name with a factory, so every match gets fresh objects.
- `Evolution` tells `PopulationListener`s about each generation (Observer pattern).
  The Swing graph and the console printer are two listeners.
- `QLearner` implements the same `Strategy` interface, so the match code did not
  change for it.
- `MoveCounter` wraps any strategy to count its cooperation (Decorator pattern).

## Limitations

- The population is tiny (25), so chance has a big effect.
- Only five hand-written strategies, and no mutation: a strategy that dies out never comes back.
- Fixed match length and payoffs. Results may differ with longer matches.
- Noise results cover five levels and one population setup, measured at generation 100;
  some runs still had more than one strategy at that point.
- The learner only remembers one round back and never knows when a match ends.
- The learner is not part of the evolving population.
- Only one learning rate, exploration schedule and match length were tried, so
  the two-learner percentages should not be read as general.
- Q-learning assumes a fixed environment, which is not true when the opponent is
  also learning.
