---
id: break-even-loop
title: A profit out of nothing
level: 4
concepts: [bellman-ford, logarithms]
lookalikes: [dijkstra, greedy, topological]
tier: cs
minutes: 35
signature: def can_profit(rates: list[list[float]]) -> bool:
tell: Gains multiply around a circle; with logarithms, "product above 1" becomes "sum below 0", a negative cycle.
transfer: true
related: [cheapest-with-few-changes, marks-on-a-ruler]
---
# Statement
In a trading game there are n goods. `rates[i][j]` says how many units of good `j` you get for one unit of good `i`. Any fraction of a unit can be traded, and `rates[i][i]` is always 1.

You may begin with one unit of any good. Return `True` if some sequence of trades brings you back to the same good with more than you started with, and `False` otherwise.

The rates are given so that the best round trip either returns at most 1 unit or at least 1.001 units. Differences in the last decimal places are only rounding.

# Constraints
- 1 ≤ n ≤ 80
- 0.001 ≤ rates[i][j] ≤ 1000

# Hints
1. What do you own after three trades with the rates 2, 0.5 and 1.1? Which operation combines the rates?
2. Algorithms for routes add up costs. Which function turns a product into a sum?
3. Give each trade the cost −log(rate). What does a profitable round trip look like then?
4. It is a cycle with a negative total. Bellman-Ford finds it: if the values still improve in round n, there is one. The profit may begin anywhere, so start with 0 at every good.

# Coach
## You take the best rate at each step. Is that enough to find a profit?
- ( ) Yes, large factors give large products :: A large first factor can lead to a good from which all trades are bad.
- (x) No, a bad trade can be part of a good circle :: With the rates 0.5 and 3, the product is 1.5, although the first trade looks like a loss.
- ( ) Yes, if you try every good as a start :: The choice at each step remains short-sighted, whatever the start.

## Which costs make this a question about negative cycles?
- ( ) 1 − rate :: Sums of these say nothing about products. For 0.5 and 1.9 the costs add up to −0.4, but the product is 0.95, a loss.
- ( ) log(rate) :: Then profit means a positive sum. Finding positive cycles is the same task, but shortest-path code looks for negative ones.
- (x) −log(rate) :: The product exceeds 1 exactly when the sum of the logarithms exceeds 0, so when the sum of the costs is below 0.

## Why is Dijkstra not an option?
- (x) Rates above 1 give negative costs :: Dijkstra settles vertices too early then, and it cannot notice a negative cycle.
- ( ) Logarithms are not whole numbers :: Dijkstra works with any non-negative numbers.
- ( ) Every good can be traded for every other :: Density is no obstacle, and the array version is made for dense graphs.

# Brute
time: O(n!)
space: O(n)
Try all round trips that visit no good twice, and multiply the rates. That is enough, because a round trip with repetitions falls apart into smaller ones, and one of these must be profitable.

```python
def can_profit(rates):
    n = len(rates)

    def trade(start, v, amount, used):
        if amount * rates[v][start] > 1 + 1e-9 and v != start:
            return True
        for w in range(start + 1, n):
            if w not in used and trade(start, w, amount * rates[v][w],
                                       used | {w}):
                return True
        return False

    return any(trade(s, s, 1.0, {s}) for s in range(n))
```

# Optimal
time: O(n³)
space: O(n²)
Bellman-Ford with the costs −log(rate), started with 0 everywhere. This is like an extra start that leads to every good for free. If a round improves nothing by more than a tiny tolerance, there is no profit. If the values still improve after n rounds, there is one.

```python
from math import log

def can_profit(rates):
    n = len(rates)
    cost = [[-log(r) for r in row] for row in rates]
    value = [0.0] * n
    for _ in range(n):
        changed = False
        for a in range(n):
            for b in range(n):
                offer = value[a] + cost[a][b]
                if offer < value[b] - 1e-9:
                    value[b] = offer
                    changed = True
        if not changed:
            return False
    return True
```

# Idiomatic
time: O(n³)
space: O(n²)
Floyd-Warshall with multiplication instead of addition, and `max` instead of `min`. `best[i][j]` is the largest amount of j that one unit of i brings so far. A profit shows itself on the diagonal. No logarithms are needed.

```python
def can_profit(rates):
    n = len(rates)
    best = [row[:] for row in rates]
    for k in range(n):
        through = best[k]
        for i in range(n):
            x = best[i][k]
            best[i] = [max(a, x * b)
                       for a, b in zip(best[i], through)]
        if any(best[i][i] > 1 + 1e-6 for i in range(n)):
            return True
    return False
```

# Correctness
For positive numbers, r₁ × r₂ × ... > 1 holds exactly when −log r₁ − log r₂ − ... < 0. So a profitable round trip is a cycle with negative cost.

**A negative cycle never lets the rounds end.** If no edge of the cycle improved anything, then value[b] ≤ value[a] + cost[a][b] for each of its edges. Adding these up cancels all values and leaves 0 ≤ cost of the cycle. Contradiction. The tolerance does not disturb this: a profit of at least 0.1 percent makes the sum at most −0.0009, far below 80 × 0.000000001.

**Without a negative cycle the rounds end.** A best route visits each good at most once, so it has at most n − 1 edges. After n − 1 rounds all values are final, and round n changes nothing.

# Wrong turns
- Checking only trades there and back. A profit may need three or more goods.
- Starting with one good and infinity for the others, in games where not every trade is offered. A circle that the start cannot reach is then missed.
- Comparing without a tolerance. A product of exactly 1 becomes 0.9999999999999999 or 1.0000000000000002.

# Interview
- How do you return the sequence of trades? => Store for each good from where it was last improved. Go back n steps from a good improved in the last round, which leads onto the circle, then follow it around.
- What if each trade costs a fee of 0.1 percent? => Multiply every rate by 0.999 before you begin.
- How do you find the **most** profitable circle? => "Most" per circle is a different and harder question. For simple circles it contains the longest path problem.

# Edge cases
- A single good: no trade, so no profit.
- All rates 1: a circle of product exactly 1 is no profit.
- Two goods whose rates are exact inverses.
- A profit that needs all n goods.

# Bug
tag: missed-case
Only round trips over two goods are examined. A dealer avoids such obvious mistakes. Profits usually hide in circles of three or more goods, such as 2 × 2 × 0.5 with product 2.

```python
def can_profit(rates):
    n = len(rates)
    for i in range(n):
        for j in range(i + 1, n):
            if rates[i][j] * rates[j][i] > 1 + 1e-9:
                return True
    return False
```

# Tests
```tests
entry = "can_profit"
examples = [
    (([[1, 2, 1], [0.5, 1, 2], [1, 0.5, 1]],), True, "0 to 1 to 2 to 0: 2 × 2 × 1 = 4"),
    (([[1, 4], [0.25, 1]],), False, "there and back gives exactly 1"),
    (([[1, 0.5], [3, 1]],), True, "0.5 × 3 = 1.5, although the first trade looks bad"),
]
edges = [(([[1,],],), "single"), (([[1, 1, 1], [1, 1, 1], [1, 1, 1]],), "all-equal"), (([[1, 3, 9], [0.3333333333333333, 1, 3], [0.1111111111111111, 0.3333333333333333, 1]],), "rounding"), (([[1, 0.5, 0.5, 1.5], [1.2, 1, 0.5, 0.5], [0.5, 1.2, 1, 0.5], [0.5, 0.5, 1.2, 1]],), "needs-all"), (([[1, 0.9], [0.9, 1]],), "always-loses")]
def gen(rng):
    n = rng.randint(1, 5)
    price = [rng.choice([1, 2, 3, 5, 7]) for _ in range(n)]
    loss = [0.5, 0.8, 1, 1, 1] + ([1.25] if rng.random() < 0.6 else [])
    return ([[1 if i == j else price[i] / price[j] * rng.choice(loss) for j in range(n)] for i in range(n)],)
def big(rng, n):
    price = [rng.uniform(1, 9) for _ in range(n)]
    return ([[1 if i == j else price[i] / price[j] * rng.uniform(0.9, 0.999) for j in range(n)] for i in range(n)],)
sizes = [12, 35, 80]
```
