---
id: exact-runs
title: Exactly on budget
level: 3
concepts: [prefix-sums, frequency]
lookalikes: [sliding-window, two-pointers, dp-knapsack]
tier: interview
minutes: 25
signature: def count_runs(changes: list[int], k: int) -> int:
tell: Contiguous pieces with an exact sum, and the numbers may be negative.
transfer: false
related: [same-crowd, counterweights, both-ends]
---
# Statement
A shop writes down one number per day: how much its cash box changed. Income is positive, spending is negative, and some days are 0.

An auditor asks: in how many **periods of consecutive days** did the cash box change by exactly `k` in total? A period has at least one day. Periods that overlap count separately.

# Constraints
- 0 ≤ len(changes) ≤ 100,000
- −1,000 ≤ changes[i] ≤ 1,000
- −10,000,000 ≤ k ≤ 10,000,000

# Hints
1. Suppose you know the balance at the end of every day. How do you get the change over a period from two balances?
2. Can you use a sliding window? What does adding a day with a negative number do to the sum?
3. Fix the last day of the period. The balance then is B. Which balance must there have been before the first day?
4. For each day, you need the number of earlier balances equal to B − k. Keep a dictionary of counts.
5. The balance before the first day is 0. It must be in the dictionary from the start.

# Coach
## Why does a sliding window fail?
- ( ) The window could become too long :: The length is no problem. The rule for moving the left end is.
- (x) A longer period can have a smaller sum :: With negative days you cannot conclude from "too much" that the first day must go. In [5, −3, 1] with k = 3 the sum passes 3 at once, yet the whole period is a solution.
- ( ) There may be several answers :: Counting several answers is possible with a window when all numbers are positive.

## The balance is 12 today and k is 5. Which earlier balances matter?
- ( ) All balances below 12 :: A difference of 1 or 6 is not 5. Only an exact value helps.
- ( ) 17, which is 12 and 5 together :: That would be a change of −5. The later balance minus the earlier one must be 5.
- (x) 7, each time it occurred :: Each time the balance was 7, a period begins right after it and ends today with a change of 5.

## What is stored in the dictionary before the first day?
- (x) Balance 0, seen once :: It stands for "nothing has happened yet". Without it, periods that begin on the first day are missed.
- ( ) Nothing, because no day has passed :: For changes = [5] and k = 5 the answer would then be 0.
- ( ) Balance k, seen once :: That would count periods that do not exist.

# Brute
time: O(n²)
space: O(1)
Take every first day and add up day by day, counting whenever the total is k. It does not add each period from zero, but there are still about n²/2 periods.

```python
def count_runs(changes, k):
    count = 0
    for first in range(len(changes)):
        total = 0
        for last in range(first, len(changes)):
            total += changes[last]
            if total == k:
                count += 1
    return count
```

# Optimal
time: O(n) on average
space: O(n)
Keep the running balance and a counter of all earlier balances. On each day, the number of periods ending today is the number of earlier balances equal to `balance - k`. Look up first, then add today's balance.

```python
from collections import defaultdict

def count_runs(changes, k):
    seen = defaultdict(int)
    seen[0] = 1                    # before the first day
    balance = count = 0
    for x in changes:
        balance += x
        count += seen[balance - k]
        seen[balance] += 1
    return count
```

# Idiomatic
time: O(n) on average
space: O(n)
`accumulate` with `initial=0` produces every balance, the starting 0 included. The special first entry then disappears from the code.

```python
from collections import Counter
from itertools import accumulate

def count_runs(changes, k):
    seen, count = Counter(), 0
    for balance in accumulate(changes, initial=0):
        count += seen[balance - k]
        seen[balance] += 1
    return count
```

# Correctness
Let B(i) be the balance after i days, with B(0) = 0. The period from day i + 1 to day j changes the box by B(j) − B(i).

**Invariant.** Before day j is counted, `seen` holds how often each value occurs among B(0) to B(j − 1).

So `seen[B(j) - k]` is the number of i < j with B(j) − B(i) = k, which is the number of valid periods ending on day j. Each period has exactly one last day, so adding these numbers counts every period once.

# Wrong turns
- Adding today's balance before the lookup. With k = 0, each day then matches itself, an empty period.
- Storing balances in a set. In [0, 0, 5] with k = 5 the balance 0 occurs three times, and all three starts count.
- Looking up `k - balance`. The condition is balance − earlier = k, so earlier = balance − k.

# Interview
- What if all numbers are positive? => Then a sliding window works with O(1) memory. The balances only rise, so each occurs once.
- What if you want the longest such period? => Store the first day of each balance instead of a count.
- What if the change must be divisible by k instead of equal to it? => Count balances by their remainder modulo k. Two equal remainders enclose a valid period.

# Edge cases
- No days: 0.
- k = 0 with many zero days: every period counts, n(n + 1)/2 of them.
- A period that starts on the first day.
- The whole time span is the only answer.

# Bug
tag: wrong-init
The dictionary starts empty. The balance before the first day is missing, so every period that begins on the first day is lost.

```python
from collections import defaultdict

def count_runs(changes, k):
    seen = defaultdict(int)
    balance = count = 0
    for x in changes:
        balance += x
        count += seen[balance - k]
        seen[balance] += 1
    return count
```

# Tests
```tests
entry = "count_runs"
examples = [
    (([2, 3, -3, 3], 3), 3, "days 2, 4, and 2 to 4"),
    (([1, -1, 1], 0), 2, "days 1 to 2 and days 2 to 3"),
    (([5], 5), 1, "a period may start on the first day"),
]
edges = [(([], 0), "empty"), (([0, 0, 0], 0), "zeros"), (([-1, -2, -3], -3), "negatives"), (([4], 1), "single"), (([1, 2, 3], 6), "whole-array")]
def gen(rng):
    n = rng.randint(0, 9)
    return ([rng.randint(-3, 3) for _ in range(n)], rng.randint(-4, 4))
def big(rng, n):
    return ([rng.randint(-1000, 1000) for _ in range(n)], 17)
sizes = [2000, 6000, 18000]
```
