# Evolution of Cooperation Arena

A small multi-agent simulation in plain Java (no libraries). Strategies play the
repeated prisoner's dilemma against each other, and the population evolves:
low scorers are removed and high scorers are copied. A Q-learning player is
then tested against these strategies and against another learner, and a published
Q-learning experiment is replicated.

**Main result:** with 5% of moves flipped by mistake, TitForTat survived in
88.2% of 500 runs and Grudger in 11.8%. With no mistakes it was the other way
round (37.2% against 79.6%). [Details](#noise).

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

Needs JDK 17 or newer. On Windows:

```
.\run.bat
```

On macOS or Linux: `sh run.sh`. Both compile the code and open the window. You
can add a random seed and a noise level, for example `.\run.bat 1 0.05`.

**Population tab:** choose how many players of each strategy, the seed, noise and
number of generations, then press Start (or Step, one generation at a time).
GenerousTitForTat starts at 0 players, so the default run is the one below.
In the app it forgives 10% of the time.

**One match tab:** pick two players and see every round. Moves changed by noise
are marked as mistakes. Player A can also be a Q-learner, which first trains
against B without noise.

![Two TitForTats with mistakes, round by round](docs/match.png)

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

**Why?** I expected that one accidental cheat turns Grudger hostile for the rest
of the match, while TitForTat can recover. To check, two of the same strategy
played 10,000 matches of 10 rounds, and I counted the moves they *chose* to make:

| Noise p | TitForTat: chose cooperate | TitForTat: points per round | Grudger: chose cooperate | Grudger: points per round |
|---|---|---|---|---|
| 0.0 | 100.0% | 3.000 | 100.0% | 3.000 |
| 0.01 | 96.0% | 2.947 | 92.8% | 2.856 |
| 0.05 | 82.8% | 2.744 | 69.4% | 2.420 |
| 0.1 | 72.3% | 2.561 | 51.0% | 2.137 |
| 0.2 | 62.4% | 2.381 | 33.2% | 1.984 |

Grudgers lose friendliness much faster than TitForTats. This compares each
strategy with its own kind; it does not by itself explain every survival number
above. This check takes over 10 minutes to run, mostly because of a second check
used in the replication section:

```
javac -d out -sourcepath src src/arena/experiment/ClaimsExperiment.java
java -cp out arena.experiment.ClaimsExperiment
```

## Does forgiving help?

`GenerousTitForTat` extends `TitForTat`: when it would copy a cheat, it
cooperates instead with probability `f` (the forgiveness). The idea is from
Nowak and Sigmund, [*Tit for tat in heterogeneous populations*](https://doi.org/10.1038/355250a0),
Nature 1992. 1/3 is the value often quoted for these points; I have not checked
it in the original paper.

I repeated the noise experiment (same seeds, same 100 generations) with
TitForTat swapped for the generous one. At `f` = 0 it behaves exactly like
TitForTat, and the numbers match the table above.

```
javac -d out -sourcepath src src/arena/experiment/GenerousExperiment.java
java -cp out arena.experiment.GenerousExperiment
```

Data: [`results/generous_summary.csv`](results/generous_summary.csv) and
[`results/generous_pairs.csv`](results/generous_pairs.csv).

**Runs in which it survived**

| Noise p | f = 0 (TitForTat) | f = 0.1 | f = 1/3 |
|---|---|---|---|
| 0.0 | 37.2% | 22.4% | 18.8% |
| 0.01 | 50.8% | 56.4% | 4.4% |
| 0.05 | 88.2% | 63.2% | 0.0% |
| 0.1 | 69.8% | 5.0% | 0.0% |
| 0.2 | 0.0% | 0.0% | 0.0% |

Forgiving mostly made it survive **less** often. The one gain was small
forgiveness (0.1) at 1% noise.

**Why? Points per round** (average of 10,000 matches of 10 rounds, noise 0.05)

| f | Two of the same kind | It, against Grudger | Grudger, against it |
|---|---|---|---|
| 0 | 2.744 | 2.393 | 2.554 |
| 0.1 | 2.803 | 2.393 | 2.658 |
| 1/3 | 2.884 | 2.373 | 2.870 |

Forgiveness does what it promises between two of the same kind: they earn more.
But Grudger earns much more from a forgiving opponent, while the forgiving
player gains nothing against Grudger. Selection here compares players with each
other, so feeding a rival costs more than the better teamwork brings in.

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

## Replicating a paper

Bertrand, Duque, Calvano and Gidel, [*Self-Play Q-Learners Can Provably Collude
in the Iterated Prisoner's Dilemma*](https://arxiv.org/abs/2312.08484), ICML 2025
([their code](https://github.com/QB3/cooperation-prisoners-dilemma)). The Java
here is written from their Algorithm 1; no code is copied.

**Their claim, simply:** a Q-learner playing against itself can learn *Pavlov*
(cooperate if you both did the same thing last round, otherwise cheat). It needs
hopeful starting values and works more often with a small step size and little
exploration.

**Setup:** one shared table, payoffs from their Table 3 with g = 1.8, gamma 0.6,
2000 steps, starting just after a round where both cheated. With probability
epsilon a player takes the move that looks worse. 1000 runs per setting (they
use 100).

```
javac -d out -sourcepath src src/arena/experiment/ReplicationExperiment.java
java -cp out arena.experiment.ReplicationExperiment
```

Full results: [`results/replication_summary.csv`](results/replication_summary.csv).

### Their setup: runs ending in Pavlov + lose-shift

Their theorem counts either of these as cooperative (lose-shift cooperates only
after both cheated).

| epsilon | alpha 0.03 | alpha 0.05 | alpha 0.1 |
|---|---|---|---|
| 0.01 | 93.9% + 0.0% | 99.3% + 0.0% | 98.8% + 0.0% |
| 0.02 | 97.6% + 0.0% | 98.5% + 0.0% | 97.4% + 0.0% |
| 0.05 | 95.6% + 0.0% | 95.1% + 0.1% | 95.3% + 0.2% |
| 0.1 | 91.6% + 0.2% | 90.3% + 1.5% | 87.8% + 7.3% |
| 0.12 | 89.9% + 0.9% | 88.0% + 3.2% | 83.9% + 11.6% |
| 0.15 | 88.3% + 4.1% | 84.2% + 9.3% | 65.0% + 27.8% |
| 0.18 | 81.4% + 11.7% | 73.4% + 20.5% | 43.7% + 42.6% |
| 0.2 | 69.4% + 20.7% | 60.1% + 29.0% | 35.4% + 43.6% |

- **Matches:** cooperation is very common with little exploration and drops as
  exploration grows. At high exploration (0.18 and 0.2), step sizes 0.03 and 0.05 did better than 0.1.
- **Does not match:** the paper says there is no cooperation at epsilon 0.2. In my
  runs most seeds still ended in Pavlov or lose-shift. I don't know why.
- I compare the trend, not point by point: I read their grid off the figure's axis
  and found no exact rule for counting a run as cooperative.

### Changing one thing at a time (alpha 0.1, epsilon 0.05)

| Setup | Pavlov | Lose-shift | Always cheat | Always cooperate | Anything else | Moves that were cooperative |
|---|---|---|---|---|---|---|
| Paper's setup | 95.3% | 0.2% | 0.0% | 4.3% | 0.2% | 99.8% |
| Notebook's second player | 2.2% | 0.0% | 0.0% | 77.6% | 20.2% | 98.1% |
| Zero starting values | 24.4% | 25.3% | 2.5% | 19.3% | 28.5% | 69.6% |
| Two separate tables | 11.3% | 1.1% | 0.7% | 38.6% | 48.3% | 89.5% |
| Payoffs 5/3/1/0 | 83.3% | 12.7% | 0.5% | 1.1% | 2.4% | 91.6% |

"Always cooperate" means it forgives everything, so it is easy to exploit.

- Each change to the learner made Pavlov much less common.
- "Notebook's second player": their Algorithm 1 has each player read the last
  round from its own side. In the tabular notebook in their repository, both
  players read it the same way. That one difference changed the outcome a lot. I
  have not checked which version produced their figures.
- With 5/3/1/0 payoffs, Pavlov still appeared often.

### Does Pavlov last? (share of runs ending in Pavlov, alpha 0.1)

| epsilon | Paper payoffs, 2000 steps | Paper payoffs, 100,000 | 5/3/1/0, 2000 | 5/3/1/0, 100,000 |
|---|---|---|---|---|
| 0.01 | 98.8% | 98.9% | 76.4% | 98.2% |
| 0.02 | 97.4% | 100.0% | 85.9% | 96.2% |
| 0.05 | 95.3% | 99.1% | 83.3% | 60.5% |
| 0.1 | 87.8% | 72.9% | 24.1% | 0.0% |
| 0.12 | 83.9% | 48.7% | 8.0% | 0.3% |
| 0.15 | 65.0% | 37.1% | 2.9% | 0.3% |
| 0.18 | 43.7% | 31.8% | 1.4% | 0.3% |
| 0.2 | 35.4% | 25.5% | 0.3% | 0.1% |

By the paper's condition, gamma must be at least (T - R) / (R - P) for Pavlov to
be stable. That is 0.125 with their payoffs and 1 with 5/3/1/0, which gamma can
never reach. Still, with 5/3/1/0 and very little exploration, most runs were in
Pavlov even after 100,000 steps.

To see whether the shared table is the reason, I ran the same 100,000 steps with
two separate tables (1000 runs; "Pavlov" means both ended there):

| epsilon | Shared table | Two separate tables |
|---|---|---|
| 0.01 | 98.2% | 0.2% |
| 0.02 | 96.2% | 0.6% |
| 0.05 | 60.5% | 0.1% |

So the shared table is what keeps Pavlov there. My guess at the mechanism (not
tested): when cheating starts to look better, both copies cheat together, get
punished, and switch back. Data:
[`results/claims_shared_table.csv`](results/claims_shared_table.csv) and, for the
noise check above, [`results/claims_pairs.csv`](results/claims_pairs.csv).

## Project layout

| Folder | What is in it |
|---|---|
| `src/arena/core` | Moves, payoffs, the `Strategy` interface, matches |
| `src/arena/strategy` | The hand-written strategies |
| `src/arena/evolution` | The changing population |
| `src/arena/learning` | Q-learning player and its training |
| `src/arena/replication` | The paper replication |
| `src/arena/experiment` | Programs that write the files in `results/` |
| `src/arena/ui` | The Swing window |
| `test/arena` | Tests |

## Design

- `Strategy` is an interface; each behaviour is its own class.
- `GenerousTitForTat` extends `TitForTat` and overrides only `chooseMove`.
- `Species` pairs a name with a factory, so every match gets fresh objects.
- `Evolution` tells `PopulationListener`s about each generation (Observer pattern).
  The Swing graph and the console printer are two listeners.
- `QLearner` implements the same `Strategy` interface, so the match code did not
  change for it.
- `MoveCounter` wraps any strategy to count its cooperation (Decorator pattern);
  `MatchLog` uses the same idea to record each round for the match tab.

## Limitations

- The population is tiny (25), so chance has a big effect.
- Only hand-written strategies (five in the main arena), and no mutation: a strategy that dies out never comes back.
- Only three forgiveness values were tried, and only against this mix of strategies.
- Fixed match length and payoffs. Results may differ with longer matches.
- Noise results cover five levels and one population setup, measured at generation 100;
  some runs still had more than one strategy at that point.
- The learner only remembers one round back and never knows when a match ends.
- The learner is not part of the evolving population.
- Only one learning rate, exploration schedule and match length were tried, so
  the two-learner percentages should not be read as general.
- Q-learning assumes a fixed environment, which is not true when the opponent is
  also learning.
- The replication covers the tabular experiment only, not the paper's deep
  Q-learning. Policies are read from the table at the final step, which can still
  be changing.
