---
id: magnet-row
title: Pulling magnets
level: 4
concepts: [dp-interval, dp-transitions]
lookalikes: [greedy, monotonic-stack, linked-lists]
tier: interview
minutes: 45
signature: def magnet_row(force: list[int]) -> int:
tell: Removing an item earns something that depends on its current neighbours, and then the gap closes.
transfer: true
related: [conveyor-merge]
---
# Statement
Magnets stick together in a row. Magnet `i` has the strength `force[i]`. When you pull a magnet out, energy is released: the product of its own strength and the strengths of its **current** left and right neighbours. Then the row closes up, and the two neighbours touch.

A missing neighbour at the end of the row counts as strength 1.

You pull out all magnets, one after the other, in any order. Return the greatest total energy.

# Constraints
- 0 ≤ len(force) ≤ 110
- 0 ≤ force[i] ≤ 100

# Hints
1. Suppose you decide which magnet is pulled first. What happens to the parts to its left and right? Can you solve them separately?
2. Turn the question round. Which magnet is pulled **last**? What do you know about its neighbours at that moment?
3. Consider a range between two magnets that are still there. While you empty the range, those two borders do not change. The last magnet of the range is pulled between exactly these borders.
4. `best(l, r)`: most energy for emptying everything strictly between l and r. For each m in between as the last one: `best(l, m) + force[l] * force[m] * force[r] + best(m, r)`. Add a magnet of strength 1 at each end.

# Coach
## You fix which magnet is pulled *first*. Why is that not a good split?
- ( ) There are too many choices for the first one :: There are only n. The number of choices is not the obstacle.
- (x) Afterwards the left and the right part touch :: So they influence each other. The energy on the left then depends on what is still there on the right. The parts cannot be solved separately.
- ( ) The first magnet always releases the least energy :: That is not certain, and it would say nothing about independence.

## The magnet m is the last one in the range between l and r. Which energy does it release?
- (x) force[l] · force[m] · force[r] :: Everything else between l and r is gone, and the borders are still there. So its neighbours are known.
- ( ) force[m − 1] · force[m] · force[m + 1] :: These are its original neighbours. If m is the last one, they were pulled long ago.
- ( ) force[m] alone :: That would be right only if both neighbours had strength 1.

## With 110 magnets, how much work are all ranges with all last magnets?
- ( ) About 12,000 steps :: That is the number of ranges. For each one, all candidates for the last magnet are tested.
- ( ) About 2¹¹⁰ steps :: That would be all sets of magnets. Only contiguous ranges appear as states here.
- (x) About 220,000 steps :: Roughly n³/6 combinations of l < m < r. Easy for Python.

# Brute
time: O(n · 2ⁿ)
space: O(2ⁿ)
Try every magnet as the next one, with the current row as the state. Even with a memo there is one entry for each set of remaining magnets.

```python
from functools import cache

def magnet_row(force):
    @cache
    def most(row):
        best = 0
        for i, x in enumerate(row):
            left = row[i - 1] if i > 0 else 1
            right = row[i + 1] if i + 1 < len(row) else 1
            rest = most(row[:i] + row[i + 1:])
            best = max(best, left * x * right + rest)
        return best
    return most(tuple(force))
```

# Optimal
time: O(n³)
space: O(n²)
Add a magnet of strength 1 at each end. `best[l][r]` is the greatest energy for pulling everything strictly between l and r, while l and r themselves stay. Choose the last magnet m. Until then it separates both sides, so they are independent. Start with small ranges: l from right to left, r from left to right.

```python
def magnet_row(force):
    f = [1, *force, 1]
    n = len(f)
    best = [[0] * n for _ in range(n)]
    for l in reversed(range(n - 2)):
        for r in range(l + 2, n):
            edge = f[l] * f[r]
            most = 0
            for m in range(l + 1, r):
                total = best[l][m] + edge * f[m] + best[m][r]
                if total > most:
                    most = total
            best[l][r] = most
    return best[0][n - 1]
```

# Idiomatic
time: O(n³)
space: O(n²)
The recurrence as a memo function. You do not have to think about the order of the ranges, and the depth is at most the number of magnets.

```python
from functools import cache

def magnet_row(force):
    f = [1, *force, 1]

    @cache
    def best(l, r):
        return max((best(l, m) + f[l] * f[m] * f[r] + best(m, r)
                    for m in range(l + 1, r)), default=0)

    return best(0, len(f) - 1)
```

# Correctness
Consider any order in which the magnets between l and r are pulled while l and r stay. Exactly one magnet m is the last. Before that moment, m is still in its place. So a magnet between l and m never has a neighbour to the right of m, and the other way round. The energies on both sides therefore do not depend on each other, and each side is a task of the same kind with the borders (l, m) and (m, r).

When m is pulled, only l and r are next to it, which gives f[l] · f[m] · f[r]. The best total for this m is the sum of the three parts, and the best m gives the best total. By induction over the size of the range, all cells are right.

# Wrong turns
- Always pulling the magnet with the most energy at the moment. It can use up strong neighbours too early.
- Always pulling the weakest magnet first. For [2, 1, 2] this happens to be right, but for [1, 3, 4] it gives 3 + 12 + 4 = 19 instead of 20.
- Fixing the first magnet and solving both sides separately, although they touch afterwards.

# Interview
- How do you return the order? => Store the last magnet for every range. Then rebuild it recursively: first the order for the left range, then for the right one, then m.
- What if pulling costs energy and the total should be small? => Replace the maximum by a minimum. The split stays valid.
- What if the row is a circle? => Then the ends touch. Fix one magnet as the very last one overall. It is then both the left and the right border of all the others. Try each magnet in this role.

# Edge cases
- No magnets: 0.
- One magnet: its own strength.
- Strengths of 0: they release nothing, but they can serve as separators.
- All strengths equal.

# Bug
tag: greedy
At each step the magnet with the greatest energy at the moment is pulled. That often removes a strong neighbour which would have been needed for several later products.

```python
def magnet_row(force):
    row, total = [1, *force, 1], 0
    while len(row) > 2:
        gain, i = max((row[i - 1] * row[i] * row[i + 1], i)
                      for i in range(1, len(row) - 1))
        total += gain
        row.pop(i)
    return total
```

# Tests
```tests
entry = "magnet_row"
examples = [
    (([2, 1, 2],), 10, "Pull the 1 first (4), then a 2 (4), then the last 2 (2)"),
    (([1, 5],), 10, "1 · 1 · 5, then 5 alone"),
    (([3, 1, 5, 8],), 167, "15 + 120 + 24 + 8, pulling 1, 5, 3, 8"),
]
edges = [(([],), "empty"), (([7],), "single"), (([0, 0, 0],), "zeros"), (([3, 3, 3],), "all-equal"), (([9, 0, 9],), "zero-between"), (([1, 2, 3, 4, 5],), "rising")]
def gen(rng):
    return ([rng.randint(0, 6) for _ in range(rng.randint(0, 6))],)
def big(rng, n):
    return ([rng.randint(1, 100) for _ in range(n)],)
sizes = [10, 40, 100]
```
