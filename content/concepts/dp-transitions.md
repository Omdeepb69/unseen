---
id: dp-transitions
claim: Ask what the last decision was. Every possible answer leaves one smaller question of the same kind.
minutes: 24
---
## say: Where recurrences come from
Many people can check a recurrence and still cannot invent one. There is a method, and it starts with a finished solution, not with an empty page.

You cross a hall 5 tiles long, taking 1 or 2 tiles per step. How many ways are there?

Imagine someone has written **all** the ways on cards. You do not know how many cards there are. Sort them into piles by one feature: the size of the **last** step.

## run: Two piles
Run it. Then look at each pile with the last step covered. What do the remaining cards describe?

```python
def ways(n):
    if n == 0:
        return [[]]
    cards = []
    for step in (1, 2):
        if step <= n:
            cards += [w + [step] for w in ways(n - step)]
    return cards

for last in (1, 2):
    pile = [w for w in ways(5) if w[-1] == last]
    print("last step", last, "->", len(pile), "cards")
    for w in pile:
        print("   ", w[:-1], "+", last)
```

## quiz: Why may the piles be added?
The pile ending in 1 holds every way to cross 4 tiles. The pile ending in 2 holds every way to cross 3. Why is ways(5) = ways(4) + ways(3) exactly right?

- ( ) Because 5 = 4 + 1 and 5 = 3 + 2 :: That says how the lengths fit. It does not say that no card is missing or counted twice.
- ( ) Because each step is independent of the others :: The steps are not independent, they must sum to 5. The argument is about how the cards are sorted.
- (x) Because every way has exactly one last step :: Nothing is missing and nothing is counted twice. That is the property a counting recurrence needs.

## key: Cover everything
The possible last decisions must **cover** every solution.

For a **count**, each solution must also fall into **exactly one** case.

For a **best** value, overlapping cases are harmless: looking at the same solution twice does not change a maximum.

## say: The method in four lines
1. **Sentence.** Say what `f(state)` means, in words.
2. **Last decision.** List every way the final step of a solution could look.
3. **What is left.** Remove that step. Which smaller state describes the rest?
4. **Combine.** Add for counts, `min` or `max` for best, `any` for possible.

Now use it on something less familiar. You travel by bus on certain days. A day ticket costs 2, a week ticket costs 7 and covers 7 days in a row. Pay as little as possible.

**Sentence:** `cost(d)` is the least money that covers all travel days from 1 to `d`.

**Last decision:** which ticket covers day `d`? None needed, a day ticket, or a week ticket that ends on `d`.

## watch: The ticket recurrence at work
Each call compares the possible last tickets. Travel days are 1, 4, 6 and 9.

```python
travel = {1, 4, 6, 9}
memo = {}

def cost(d):
    if d <= 0:
        return 0                       # nothing left to cover
    if d not in memo:
        if d not in travel:
            memo[d] = cost(d - 1)      # no ticket needed
        else:
            day = cost(d - 1) + 2
            week = cost(d - 7) + 7
            memo[d] = min(day, week)
    return memo[d]

print(cost(9))
```

## quiz: Below the first day
A week ticket ending on day 4 also covers days −2 to 0. The recurrence asks for `cost(-3)`. What should it return?

- (x) 0, because no travel days are left to cover :: A ticket may start before your trip. Covering nothing costs nothing.
- ( ) Infinity, because day −3 does not exist :: That would forbid week tickets early on, and a trip with travel days 1 to 6 would cost 12 instead of 7.
- ( ) 7, the price of the ticket that reached it :: The price is added by the caller. Adding it here would charge it twice.

## predict: The number of ways to do nothing
Someone sets the base case to 0 because "with 0 tiles there is nothing to count". What is printed for 5 tiles?

```python
def ways(n, base):
    if n < 0:
        return 0
    if n == 0:
        return base
    return ways(n - 1, base) + ways(n - 2, base)

print(ways(5, 0), ways(5, 1))
```

- ( ) 7 8 :: The base is not added once at the end. Every complete way ends in a base case, so it is multiplied through.
- (x) 0 8 :: Each finished path contributes the base value. With 0, no path ever counts. There is one way to do nothing: do nothing.
- ( ) 5 8 :: Zeros can only add up to zero. No other number enters the recursion.

## say: Base cases have a logic
A base case answers the same sentence for the smallest state. Do not guess it, read it off:

- **Count.** Finished: 1. Impossible: 0.
- **Smallest.** Finished: 0. Impossible: `float("inf")`.
- **Largest.** Finished: 0. Impossible: `float("-inf")`.
- **Possible.** Finished: `True`. Impossible: `False`.

The "impossible" value is the one that never influences the combination: adding 0 changes nothing, and infinity never wins a `min`.

## fix: Counting some tilings twice
A strip is 2 tiles high and `n` wide. Dominoes cover 2 tiles and may lie flat or stand up. Count the ways to fill the strip.

The code reasons: "the last column holds one standing domino, or the last two columns are filled, which can be done in 2 ways". For width 2 it returns 3, but there are 2 ways. Fix the recurrence.

- hint: Name the 2 ways to fill the last two columns. Does either of them already belong to the first case?
- hint: Two standing dominoes end in a standing domino, so they lie in both piles.

```python
def fill_strip(n):
    a, b = 1, 1          # widths 0 and 1
    for _ in range(n - 1):
        a, b = b, b + 2 * a
    return b
```

```tests
entry = "fill_strip"
cases = [((1,), 1, "one column"), ((2,), 2), ((3,), 3), ((5,), 8), ((10,), 89)]
```

```solution
def fill_strip(n):
    a, b = 1, 1          # widths 0 and 1
    for _ in range(n - 1):
        a, b = b, b + a
    return b
```

## order: The ticket function
Put the lines in order. `d` counts days from 1.

```python
from functools import cache
def cheapest(travel, last_day):
    @cache
    def cost(d):
        if d <= 0:
            return 0
        if d not in travel:
            return cost(d - 1)
        return min(cost(d - 1) + 2, cost(d - 7) + 7)
    return cost(last_day)
print(cheapest(frozenset({1, 2, 3, 4, 5, 6}), 6))
```

```distract
            return float("inf")
        return cost(d - 1) + 2 + cost(d - 7) + 7
```

## quiz: First decision or last?
Instead of "covers days 1 to d" you could define `cost(d)` as "covers all travel days from d onwards" and ask for the **first** ticket. What changes?

- ( ) The answer, because tickets run forwards in time :: Both definitions describe the same set of ticket plans, so the minimum is the same.
- ( ) Only one of them can be memoized :: Both have one state per day.
- (x) Only the direction in which states are read :: Suffix and prefix definitions mirror each other. Pick one and never mix them inside one recurrence.

## fill: Take a card, lose two
Cards lie in a row. If you take card `i`, the next two cards are removed. You may also skip a card. `best(i)` is the highest total from card `i` onwards. Fill in the two cases.

- hint: The first decision at card `i` is skip or take. Skipping leaves the row that starts at `i + 1`.
- hint: Taking earns `cards[i]`, and the next card you can touch is three further on.

```python
from functools import cache

def best_total(cards):
    @cache
    def best(i):
        if i >= len(cards):
            return ___
        skip = ___
        take = ___
        return max(skip, take)
    return best(0)
```

```tests
entry = "best_total"
cases = [(([4, 1, 1, 9],), 13), (([1, 9, 1, 1, 2],), 11), (([5, 6, 7],), 7), (([],), 0, "no cards"), (([3, 3, 3, 3, 3, 3, 3],), 9, "all equal")]
```

```solution
from functools import cache

def best_total(cards):
    @cache
    def best(i):
        if i >= len(cards):
            return 0
        skip = best(i + 1)
        take = cards[i] + best(i + 3)
        return max(skip, take)
    return best(0)
```

## write: Stones across a stream
Stones have heights. You start on the first and must reach the last. One jump goes 1 to `k` stones forward and costs the difference in height, as a positive number. Return the smallest total cost.

Write the sentence and the list of last decisions before the code.

- hint: `cost(i)` is the least cost to stand on stone `i`. From which stones could the last jump have come?
- hint: From stone `j` with i − k ≤ j < i, the last jump costs `abs(heights[i] - heights[j])`.
- hint: Standing on stone 0 costs 0.

```python
def cross(heights, k):
    pass
```

```tests
entry = "cross"
cases = [(([10, 30, 40, 20], 2), 30), (([10, 30, 40, 20], 1), 50, "no choice"), (([5], 3), 0, "one stone"), (([10, 50, 10, 50, 10], 2), 0), (([7, 1, 9, 2], 9), 5, "jump over everything")]
def big(rng, n): return ([rng.randint(1, 1000) for _ in range(n)], 5)
sizes = [25, 100, 400]
```

```solution
from functools import cache

def cross(heights, k):
    @cache
    def cost(i):
        if i == 0:
            return 0
        options = []
        for j in range(max(0, i - k), i):
            jump = abs(heights[i] - heights[j])
            options.append(cost(j) + jump)
        return min(options)
    return cost(len(heights) - 1)
```

## recall: How do you find the cases of a recurrence?
Imagine a finished solution and ask what its last decision was. List every possible answer, and for each one describe what remains as a smaller state.

## recall: Overlapping cases ruin one kind of DP and are harmless in another. Which is which?
They ruin counts, because a solution is counted twice. They are harmless for min and max, because looking at a solution twice changes nothing.

## recall: Why is the number of ways to reach 0 equal to 1?
There is exactly one way to do nothing. With 0 as the base, every complete path contributes 0 and all counts become 0.

## recall: Which value stands for "impossible" in a minimum, a maximum and a count?
Infinity, minus infinity and 0. Each one leaves the combination of the other options unchanged.

## recall: Prefix definition or suffix definition: what is the rule?
Either works. State it in one sentence and use it everywhere; mixing the two inside one recurrence is a common source of wrong answers.
