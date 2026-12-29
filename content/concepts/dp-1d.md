---
id: dp-1d
claim: Most one-dimensional problems differ in one thing only: how far back the last decision can reach.
minutes: 24
---
## say: The best stretch
A shop writes down its profit per day. Some days lose money. Which run of consecutive days earned the most in total?

`[3, -5, 4, -1, 2, -6, 1]`

Trying every start and every end means about n²/2 stretches. Many of them share their beginning, so ask the question from [[dp-transitions]]: take the best stretch **ending on day i**. What was its last decision?

Either it started today, or it continued the best stretch that ended yesterday. Nothing else is possible.

## predict: Ending here
`here` is the best total of a stretch that ends on the current day. What is printed?

```python
profit = [3, -5, 4, -1, 2, -6, 1]
here, trail = 0, []
for x in profit:
    here = max(x, here + x)
    trail.append(here)
print(trail)
```

- ( ) [3, 3, 4, 4, 5, 5, 5] :: Those are the best totals found *so far*. They do not have to end on the current day.
- (x) [3, -2, 4, 3, 5, -1, 1] :: Day 2 continues 3 − 5 = −2, since −5 alone is worse. Day 3 starts fresh, because −2 would only drag the 4 down.
- ( ) [3, -2, 2, 1, 3, -3, -2] :: That is the running total. It never restarts, so the early loss follows it for ever.

## say: "Ending at i" or "within the first i"
These are two different sentences, and both are useful.

**Ending at i** forces day `i` to be part of the solution. You need that when the next step has to attach to it, as in a stretch or an increasing sequence. The answer is then the best over **all** cells.

**Within the first i** lets day `i` be unused. The answer is the **last** cell.

Mixing them up is the most common mistake in this lesson. Write your sentence down and check the last line of your code against it.

## watch: Two numbers are enough
`here` needs only yesterday's value, so no table is required. `best` remembers the largest one seen.

```python
def best_stretch(profit):
    here = best = profit[0]
    for x in profit[1:]:
        here = max(x, here + x)    # restart or continue
        best = max(best, here)
    return best

print(best_stretch([3, -5, 4, -1, 2, -6, 1]))
```

## quiz: Why is restarting safe?
On day i we drop the old stretch whenever its total is negative. Could dropping it ruin a better answer later?

- ( ) Yes, a later day could turn the total positive again :: Then the later days are doing the work. Without the negative beginning, the total would be even higher.
- ( ) No, because the profits after a loss are always larger :: Nothing in the input promises that.
- (x) No, cutting off a negative beginning always helps :: Whatever follows, removing a negative prefix raises the total. This exchange argument is the proof.

## key: How far back can the last decision reach?
**One or two cells:** keep two variables. O(n).

**A fixed set of distances:** loop over the distances. O(n · distances).

**Any earlier cell:** loop over all j < i. O(n²).

Ask this first. It fixes the loops, the running time and the memory.

## quiz: Classify the reach
You split a word into dictionary words. `ok(i)` means "the first i letters can be split". The dictionary's longest word has 20 letters. How far back does the last decision reach?

- (x) Up to 20 cells: the longest word :: The last decision is "which word ends here". Its length is the reach, so the loops cost n · 20.
- ( ) One cell: only the newest letter counts :: A single letter tells you nothing. The last decision is a whole word.
- ( ) All earlier cells, always :: That is correct but wasteful. A word longer than 20 letters cannot be in the dictionary.

## order: Fewest square numbers
Every whole number is a sum of squares: 12 = 4 + 4 + 4. Build the table of the fewest squares for each total. The last decision is the last square used.

```python
from math import isqrt
def fewest_squares(n):
    best = [0] * (n + 1)
    for total in range(1, n + 1):
        roots = range(1, isqrt(total) + 1)
        best[total] = 1 + min(best[total - r * r] for r in roots)
    return best[n]
print(fewest_squares(12))
```

```distract
    best = [0] * n
        best[total] = 1 + best[total - isqrt(total) ** 2]
```

## fix: A year with only losses
The function must return the best total of a **non-empty** stretch. For `[-4, -2, -7]` it returns 0, although every stretch loses money.

- hint: Which stretch has total 0 here? Does it contain any day at all?
- hint: Look at the starting values. They describe an empty stretch, which is not allowed.

```python
def best_stretch(profit):
    here = best = 0
    for x in profit:
        here = max(x, here + x)
        best = max(best, here)
    return best
```

```tests
entry = "best_stretch"
cases = [(([-4, -2, -7],), -2, "only losses"), (([3, -5, 4, -1, 2, -6, 1],), 5), (([6],), 6, "one day"), (([-1],), -1, "one loss"), (([2, 3, 4],), 9, "all days")]
```

```solution
def best_stretch(profit):
    here = best = profit[0]
    for x in profit[1:]:
        here = max(x, here + x)
        best = max(best, here)
    return best
```

## say: A position and a mode
Sometimes the position alone fails the sufficiency test from [[dp-state]].

You buy and sell one collectible as often as you like, and each sale costs a fee. On day 10, two pasts differ in one way: one of you **holds** the item, the other does not. Their futures differ, so the state is (day, holding).

Two modes give two values per day. Draw the modes as circles and the actions as arrows:

- free → free: wait
- free → holding: buy, pay the price
- holding → holding: wait
- holding → free: sell, earn the price minus the fee

Each arrow is one transition. This picture is called a **state machine**, and it turns a messy story into a few `max` lines.

## fill: Trading with a fee
`free` is the most money when you hold nothing at the end of the day, `hold` when you hold the item. Fill in the arrows.

- hint: Which two arrows end in "free"? Which two end in "holding"?
- hint: Buying costs today's price, starting from yesterday's `free`. The tuple assignment makes sure both lines read yesterday's values.

```python
def trade(prices, fee):
    free, hold = 0, -prices[0]
    for p in prices[1:]:
        free, hold = max(free, ___), max(hold, ___)
    return ___
```

```tests
entry = "trade"
cases = [(([1, 3, 2, 8, 4, 9], 2), 8), (([5, 4, 3], 1), 0, "falling"), (([2, 6], 5), 0, "fee too high"), (([1, 9], 1), 7), (([4], 0), 0, "one day")]
```

```solution
def trade(prices, fee):
    free, hold = 0, -prices[0]
    for p in prices[1:]:
        free, hold = max(free, hold + p - fee), max(hold, free - p)
    return free
```

## quiz: Which final value is the answer?
After the last day you have `free` and `hold`. Why return only `free`?

- ( ) Because `hold` is always negative :: It can be positive after several good trades.
- (x) Because an unsold item was a wasted purchase :: Take the plan that ends holding and delete its last purchase. It ends free, with more money.
- ( ) Because the last step always updates `free` :: Both values are updated every day.

## write: Painting posts
A fence has `n` posts and you have `k` colours. No **three** neighbouring posts may share a colour. Return the number of ways to paint the whole fence.

- hint: To paint the next post, what must you know about the last two? Is their actual colour important?
- hint: Two modes: the last two posts have the same colour, or different colours.
- hint: From "different" you may repeat the last colour in 1 way. From either mode you may change colour in k − 1 ways. After the first post, count it as "different".

```python
def paint(n, k):
    pass
```

```tests
entry = "paint"
cases = [((1, 3), 3, "one post"), ((2, 2), 4), ((3, 2), 6), ((3, 1), 0, "one colour"), ((4, 3), 66), ((2, 1), 1)]
def big(rng, n): return (n, 3)
sizes = [16, 200, 2000]
```

```solution
def paint(n, k):
    same, different = 0, k
    for _ in range(n - 1):
        same, different = different, (same + different) * (k - 1)
    return same + different
```

## recall: What is the difference between "best ending at i" and "best within the first i"?
Ending at i forces element i into the solution, and the answer is the best over all cells. Within the first i allows it to be unused, and the answer is the last cell.

## recall: Why may the best-stretch scan throw away a negative total?
Any longer stretch that keeps the negative beginning gets a higher total by cutting it off, so it can never be part of the best answer.

## recall: How does the reach of the last decision determine the cost of a one-dimensional DP?
Fixed reach gives O(n) and a few variables. d possible distances give O(n · d). Any earlier cell gives O(n²).

## recall: When does a one-dimensional DP need a mode besides the position?
When two pasts at the same position allow different next actions, such as holding an item or not. The mode records exactly that difference.

## recall: How should a best-stretch scan be initialised if the stretch must not be empty?
With the first element, not with 0. Zero stands for an empty stretch and wins wrongly when all values are negative.
