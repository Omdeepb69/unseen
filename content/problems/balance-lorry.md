---
id: balance-lorry
title: Loading to the kilogram
level: 5
concepts: [bitmasks, binary-search, subsets-permutations]
lookalikes: [dp-knapsack, greedy, two-pointers]
tier: contest
minutes: 45
signature: def best_load(crates: list[int], goal: int) -> int:
tell: About 30 items with huge values. Too many subsets for a full search, values too large for a table, but half the items are easy.
transfer: false
related: [bouquets, impossible-payment]
---
# Statement
A lorry drives most steadily when its load weighs as close to `goal` kilograms as possible. It may be a little lighter or a little heavier.

`crates[i]` is the weight of crate `i`. Choose any of the crates, possibly none, so that the difference between their total weight and `goal` is as small as possible. Return that total weight. If a lighter and a heavier load are equally close, return the lighter one.

# Constraints
- 0 ≤ len(crates) ≤ 32
- 1 ≤ crates[i] ≤ 1,000,000,000
- 0 ≤ goal ≤ 32,000,000,000

# Hints
1. How many selections are there for 32 crates? And for 16?
2. A table over all weights needs as many cells as the goal is large. Is that possible here?
3. Split the crates into two halves. Every load is one selection from the left half plus one from the right half.
4. List all sums of each half and sort the right list. For a sum a from the left, which sum from the right do you want?
5. You want the one closest to goal − a. Binary search gives the two neighbours of that value. Compare both.

# Coach
## Which plan fits 32 crates and weights up to 1,000,000,000?
- ( ) Try all selections :: 2³² is over 4,000,000,000. Python would be busy for a quarter of an hour or longer.
- ( ) A knapsack table indexed by weight :: It would need up to 32,000,000,000 entries.
- (x) All sums of two halves, combined with a search :: 2 × 65,536 sums and 65,536 searches of about 17 steps each.

## The left half contributes a. What do you look for in the right half?
- ( ) The largest sum :: It may overshoot the goal by far.
- (x) The sum closest to goal - a :: Then the total is as close to the goal as possible for this a.
- ( ) Any sum equal to goal - a :: There may be none. The task accepts near misses on both sides.

## bisect_left gives position p for goal - a in the sorted right list. Which entries must be compared?
- ( ) Only the one at p :: It is the first one that is at least as large. The one before it may be closer from below.
- ( ) All entries up to p :: Entries before p - 1 are farther away.
- (x) Those at p - 1 and p, if they exist :: They are the closest from below and from above.

# Brute
time: O(2ⁿ)
space: O(n)
Decide for each crate whether it goes in, and compare every total with the goal. Each further crate doubles the work.

```python
def best_load(crates, goal):
    def go(i, total):
        if i == len(crates):
            return total
        a = go(i + 1, total)
        b = go(i + 1, total + crates[i])
        da, db = abs(a - goal), abs(b - goal)
        if da != db:
            return a if da < db else b
        return min(a, b)

    return go(0, 0)
```

# Optimal
time: O(2^(n/2) · n)
space: O(2^(n/2))
Split the crates into halves and list all sums of each. Sort the right list. For each left sum, binary search finds the right sums closest to what is missing, one from below and one from above. The better of all these totals is the answer. The pair (distance, total) makes ties go to the lighter load.

```python
from bisect import bisect_left

def best_load(crates, goal):
    def sums(items):
        result = [0]
        for w in items:
            result += [s + w for s in result]
        return result

    half = len(crates) // 2
    left = sums(crates[:half])
    right = sorted(sums(crates[half:]))
    best = (goal, 0)                  # empty lorry
    for a in left:
        p = bisect_left(right, goal - a)
        for b in right[max(p - 1, 0):p + 1]:
            best = min(best, (abs(a + b - goal), a + b))
    return best[1]
```

# Idiomatic
time: O(2^(n/2))
space: O(2^(n/2))
Two ideas remove the logarithm. The sums can be built in sorted order by merging the old list with its shifted copy. Then one pointer runs up the left list and another one down the right list.

```python
from heapq import merge

def best_load(crates, goal):
    def sums(items):
        result = [0]
        for w in items:
            result = [*merge(result, [s + w for s in result])]
        return result

    half = len(crates) // 2
    left, right = sums(crates[:half]), sums(crates[half:])
    best = (goal, 0)
    j = len(right) - 1
    for a in left:
        while True:
            total = a + right[j]
            best = min(best, (abs(total - goal), total))
            if total <= goal or j == 0:
                break
            j -= 1
    return best[1]
```

# Correctness
Every selection splits in exactly one way into a part from the left half and a part from the right half. So every possible total is a + b with a from `left` and b from `right`.

Fix a. The distance is |b − (goal − a)|. In the sorted right list, all entries before position p are below goal − a, and the largest of them, at p − 1, is the closest from below. All entries from p on are at least goal − a, and the first one is the closest. So comparing two entries gives the best b for this a, and the minimum over all a is the overall best.

Comparing pairs of (distance, total) prefers the smaller total on ties. The two entries checked cover both sides, so no tie is missed.

# Wrong turns
- Taking crates from heavy to light while they fit. For crates 6, 5, 5 and goal 10 that gives 6 instead of 10.
- Looking only at loads up to the goal. For crates 3, 11 and goal 10 the best load is 11.
- Splitting into halves but combining every left sum with every right sum. That is 2³² pairs again.

# Interview
- Why not split into three or four parts? => With three lists the combination costs more than it saves. Four lists with heaps keep the time at 2^(n/2) but lower the memory to 2^(n/4).
- What if the weights are small, say up to 100? => Then all totals are at most 3,200, and a set or a bit pattern of reachable totals is far better: `bits |= bits << w`.
- What if exactly k crates must be loaded? => Group the sums of each half by the number of crates, and combine group i with group k − i.

# Edge cases
- No crates: the load is 0
- goal is 0: load nothing
- The goal is larger than the total weight: load everything
- Two loads equally close on both sides

# Bug
tag: one-sided-search
Only the first right sum that reaches the missing weight is checked. A slightly lighter load is never considered, and if every right sum is too small, nothing is checked for this a at all.

```python
from bisect import bisect_left

def best_load(crates, goal):
    def sums(items):
        result = [0]
        for w in items:
            result += [s + w for s in result]
        return result

    half = len(crates) // 2
    left = sums(crates[:half])
    right = sorted(sums(crates[half:]))
    best = (goal, 0)
    for a in left:
        p = bisect_left(right, goal - a)
        if p < len(right):
            b = right[p]
            best = min(best, (abs(a + b - goal), a + b))
    return best[1]
```

# Tests
```tests
entry = "best_load"
examples = [
    (([6, 5, 5], 10), 10, "Both crates of 5 hit the goal exactly."),
    (([3, 11], 10), 11, "1 too heavy is better than 7 too light."),
    (([8, 12], 10), 8, "8 and 12 are equally close, so the lighter one."),
]
edges = [(([], 5), "empty"), (([7], 3), "single"), (([4, 9], 0), "goal-zero"), (([2, 3], 100), "all-crates"), (([5, 5, 5, 5], 12), "all-equal"), (([1000000000, 999999999], 1999999999), "boundary")]
def gen(rng):
    return ([rng.randint(1, 20) for _ in range(rng.randint(0, 8))], rng.randint(0, 60))
def big(rng, n):
    crates = [rng.randint(10**8, 10**9) for _ in range(n)]
    return (crates, sum(crates) // 2)
sizes = [12, 18, 24]
```
