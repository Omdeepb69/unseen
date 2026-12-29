---
id: conveyor-merge
title: Merging sand piles
level: 4
concepts: [dp-interval, prefix-sums]
lookalikes: [heap-patterns, greedy, dp-partition]
tier: interview
minutes: 40
signature: def conveyor_merge(piles: list[int]) -> int:
tell: Only neighbours may be merged, and each merge costs its total. The order of merging is the whole question.
transfer: false
related: [magnet-row]
---
# Statement
Piles of sand lie in a row along a conveyor belt. A machine can push two **neighbouring** piles together into one. That costs as much energy as the new pile weighs. The new pile stays in the same place in the row.

This is repeated until a single pile remains. Return the least total energy.

# Constraints
- 1 ≤ len(piles) ≤ 100
- 1 ≤ piles[i] ≤ 10,000

# Hints
1. Look at the very last merge. Two piles are left. What do they consist of?
2. Each of the two is a contiguous piece of the original row. The cut between them could be anywhere.
3. `best(i, j)` is the least energy for merging the piles i to j into one. How much does the last merge of this range cost?
4. The last merge always costs the total of the range, whatever the cut is. Add the best of both parts. Get totals from prefix sums.

# Coach
## If *any* two piles could be merged, you would always take the two lightest. Why does that not work here?
- ( ) Because equal weights can occur :: Ties do not matter in that method.
- (x) Because the two lightest piles need not be neighbours :: And if you take the lightest pair of neighbours, you may block a better grouping. For that rule there is a counterexample.
- ( ) Because the cost is the sum and not the product :: The method with the two lightest is made for sums.

## What describes a subproblem completely?
- (x) The first and the last pile of a range :: Only neighbours are merged, so every pile that ever exists covers a contiguous range.
- ( ) The set of piles that were already merged :: Correct but far too large. The neighbour rule leaves only n²/2 ranges.
- ( ) The number of piles left :: It does not tell you their weights.

## The last merge of the range i to j: what does it cost?
- ( ) It depends on where the range was divided :: The division affects the earlier costs. The last merge moves everything.
- ( ) The weight of the heavier part :: The cost is the weight of the new pile, so of both parts together.
- (x) The total weight of all piles from i to j :: The new pile contains the whole range.

# Brute
time: O(n!)
space: O(n)
Try every pair of neighbours as the next merge and continue with the shorter row. Different orders often lead to the same rows, and the number of orders is the factorial of n − 1.

```python
def conveyor_merge(piles):
    if len(piles) == 1:
        return 0
    best = float("inf")
    for i in range(len(piles) - 1):
        both = piles[i] + piles[i + 1]
        rest = piles[:i] + [both] + piles[i + 2:]
        best = min(best, both + conveyor_merge(rest))
    return best
```

# Optimal
time: O(n³)
space: O(n²)
For each range, test every place where the last merge could have joined two parts. Both parts are shorter ranges and independent of each other. The weight of the whole range is added once.

```python
from itertools import accumulate

def conveyor_merge(piles):
    n = len(piles)
    total = list(accumulate(piles, initial=0))
    best = [[0] * n for _ in range(n)]
    for i in reversed(range(n)):
        for j in range(i + 1, n):
            cheapest = min(best[i][cut] + best[cut + 1][j]
                           for cut in range(i, j))
            best[i][j] = cheapest + total[j + 1] - total[i]
    return best[0][n - 1]
```

# Idiomatic
time: O(n³)
space: O(n²)
The memo version with half-open ranges, as in Python slices: the range from i up to but not including j. Both parts then share the same number as border, and no + 1 is needed.

```python
from functools import cache
from itertools import accumulate

def conveyor_merge(piles):
    total = list(accumulate(piles, initial=0))

    @cache
    def best(i, j):
        if j - i == 1:
            return 0
        parts = min(best(i, cut) + best(cut, j)
                    for cut in range(i + 1, j))
        return parts + total[j] - total[i]

    return best(0, len(piles))
```

# Correctness
Every pile that appears covers a contiguous range of the original row, because only neighbours are merged. Consider the last merge that produces the range i to j. It joins a range i to c with a range c + 1 to j. The merges inside both parts do not influence each other, neither in cost nor in what is possible. So both parts must be merged as cheaply as possible, and the last merge adds the total weight of the range. The recurrence takes the best cut c. Ranges with one pile cost nothing. By induction over the length, all cells are right.

# Wrong turns
- Merging the two lightest piles without checking that they are neighbours.
- Always merging the lightest pair of neighbours. [2, 2, 2, 2, 2] is harmless, but [6, 4, 4, 6] costs 42 that way instead of 40.
- Merging from left to right. The first pile is then moved in every merge.

# Interview
- Is there anything faster than O(n³)? => Yes. The best cut for a range lies between the best cuts of the two ranges that are shorter by one. Testing only those cuts gives O(n²) in total.
- What if any two piles may be merged? => Then a heap solves it: always join the two lightest.
- What if exactly k neighbouring piles are merged at a time? => The number of piles falls by k − 1 with each merge, so (n − 1) must be divisible by k − 1. The cuts then move in steps of k − 1.

# Edge cases
- One pile: nothing to do, 0.
- Two piles: their total.
- All piles equal: merge as evenly as possible.
- One very heavy pile at the end: merge it last.

# Bug
tag: greedy
The lightest pair of neighbours is merged each time. This is locally cheap, but it can leave a heavy middle pile that then takes part in every later merge.

```python
def conveyor_merge(piles):
    row, cost = piles[:], 0
    while len(row) > 1:
        i = min(range(len(row) - 1), key=lambda i: row[i] + row[i + 1])
        row[i:i + 2] = [row[i] + row[i + 1]]
        cost += row[i]
    return cost
```

# Tests
```tests
entry = "conveyor_merge"
examples = [
    (([6, 4, 4, 6],), 40, "10 + 10 + 20. Merging the two 4s first costs 8 + 14 + 20 = 42."),
    (([1, 2, 3],), 9, "1 + 2 = 3, then 3 + 3 = 6"),
    (([5],), 0, "Already a single pile"),
]
edges = [(([3, 4],), "two"), (([2, 2, 2, 2],), "all-equal"), (([1, 1, 1, 50],), "heavy-end"), (([50, 1, 1, 1],), "heavy-start"), (([9, 1, 9, 1, 9],), "alternating")]
def gen(rng):
    return ([rng.randint(1, 9) for _ in range(rng.randint(1, 6))],)
def big(rng, n):
    return ([rng.randint(1, 10000) for _ in range(n)],)
sizes = [10, 40, 100]
```
