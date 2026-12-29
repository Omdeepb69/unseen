---
id: tolerant-audit
title: The tolerant audit
level: 5
concepts: [divide-conquer, prefix-sums]
lookalikes: [sliding-window, two-pointers, monotonic-queue]
tier: interview
minutes: 50
signature: def count_periods(changes: list[int], low: int, high: int) -> int:
tell: Contiguous sums in a range with negative numbers: a question about pairs of running totals that needs order, not equality.
transfer: false
related: [exact-runs]
---
# Statement
A company records by how much its account changes each day. Values may be negative.

An audit tolerates some fluctuation. It asks: in how many **periods of consecutive days** does the total change lie between `low` and `high`, both included? A period has at least one day, and overlapping periods count separately.

# Constraints
- 0 ≤ len(changes) ≤ 100,000
- −1,000,000,000 ≤ changes[i] ≤ 1,000,000,000
- −10¹⁴ ≤ low ≤ high ≤ 10¹⁴

# Hints
1. Rewrite the change over a period as the difference of two balances. What does the question then say about pairs of balances?
2. For an exact total, a dictionary of earlier balances was enough. Why does it not help when a whole range of totals is allowed?
3. For a balance B you need the number of **earlier** balances between B − high and B − low. If the earlier ones were sorted, how fast could you count them?
4. Split the list of balances into two halves. Every balance in the left half is earlier than every one in the right half, however you rearrange each half.
5. Count pairs across the middle with both halves sorted. When B grows, both limits only move to the right.

# Coach
## Why is the dictionary from the exact version no longer enough?
- (x) You count a whole range of keys :: The range can span more values than there are days. A dictionary keeps no order between keys.
- ( ) Balances can be negative :: Negative numbers are ordinary keys.
- ( ) Balances can occur several times :: The counts in the dictionary take care of that.

## You sort the balances of the left half and of the right half. Which information gets lost?
- ( ) None at all :: The order inside each half is lost. It matters for pairs inside that half.
- (x) Only the order inside each half :: Pairs inside a half were counted by the recursion before. For pairs across the middle, all that matters is the half.
- ( ) Which balance is earlier, for all pairs :: For a pair across the middle, the left one is still the earlier one.

## Both halves are sorted. The right balance B increases from step to step. What do the limits B − high and B − low do?
- ( ) They move back and forth :: They would if the right half were not sorted.
- ( ) They have to be searched from the start each time :: That gives n²/4 steps across the middle, and splitting would gain nothing.
- (x) Both only move to the right :: So two pointers pass through the left half once. The join costs O(n).

# Brute
time: O(n²)
space: O(1)
Try every first day and add up day by day. Each total is available at once, but there are about n²/2 periods.

```python
def count_periods(changes, low, high):
    count = 0
    for first in range(len(changes)):
        total = 0
        for last in range(first, len(changes)):
            total += changes[last]
            if low <= total <= high:
                count += 1
    return count
```

# Optimal
time: O(n log n)
space: O(n)
Form all balances, with 0 at the front. Count the pairs (earlier, later) with a difference in the range, by divide and conquer. Each call counts inside its halves, returns them sorted, and counts across the middle with two pointers that only move forward. Merging two sorted halves is left to `sorted`, which recognises them and joins them in linear time.

```python
from itertools import accumulate

def count_periods(changes, low, high):
    def solve(part):
        """Returns (part sorted, number of valid pairs)."""
        if len(part) == 1:
            return part, 0
        mid = len(part) // 2
        left, a = solve(part[:mid])
        right, b = solve(part[mid:])
        count = a + b
        i = j = 0
        n = len(left)
        for later in right:
            while i < n and left[i] < later - high:
                i += 1                  # too small
            while j < n and left[j] <= later - low:
                j += 1                  # still allowed
            count += j - i
        return sorted(left + right), count

    return solve(list(accumulate(changes, initial=0)))[1]
```

# Idiomatic
time: O(n log n) comparisons, O(n²) moves in fast C code
space: O(n)
Keep all earlier balances in a sorted list. `bisect` counts how many lie in the range, `insort` adds the new one. Inserting shifts up to n entries, but as one block in memory, so this is fast up to around 100,000 days. In an interview, name the cost of the insertions.

```python
from bisect import bisect_left, bisect_right, insort

def count_periods(changes, low, high):
    earlier, balance, count = [0], 0, 0
    for x in changes:
        balance += x
        count += (bisect_right(earlier, balance - low)
                  - bisect_left(earlier, balance - high))
        insort(earlier, balance)
    return count
```

# Correctness
Let B(0) = 0 and B(i) be the balance after i days. Periods correspond exactly to pairs i < j, and the total of a period is B(j) − B(i).

**Induction on the length of the part.** `solve` returns the number of pairs (earlier, later) in its part whose difference lies in the range. A part of length 1 has none. Otherwise each pair lies on the left, on the right, or across the middle. The first two are counted by the recursive calls.

Across the middle, every left entry is earlier than every right one, whatever the order inside the halves. For a fixed `later`, a left entry e is valid exactly when `later - high <= e <= later - low`. In the sorted left half these are the entries from i to j − 1. Since `later` grows, i and j never move back.

Nothing is counted twice, since each pair lies across the middle in exactly one call.

# Wrong turns
- Using a sliding window. With negative numbers the total does not grow with the period, so no left end can be given up.
- Sorting all balances at once and counting pairs. That also counts pairs in which the "earlier" one is really later.
- Counting after merging the halves. Then nobody knows any more which entry came from the left.

# Interview
- What does this have in common with counting inversions? => Both count pairs across the middle while the halves are sorted. Inversions ask for left > right, here the difference has to lie in a range.
- Is there a solution without recursion? => Yes. Number the balances and their limits by rank, and count with a Fenwick tree while you go through the days. Also O(n log n).
- What if low equals high? => Then it is the exact version, and a dictionary answers it in O(n).

# Edge cases
- No days: 0.
- The range includes 0 and the days are all 0: every period counts.
- A single day, inside and outside the range.
- Only negative changes.

# Bug
tag: overcounting
All balances are sorted at once, then pairs with a suitable difference are counted. The order in time is lost, so pairs also count in which the larger balance came first.

```python
from bisect import bisect_left, bisect_right
from itertools import accumulate

def count_periods(changes, low, high):
    balances = sorted(accumulate(changes, initial=0))
    count = 0
    for j, b in enumerate(balances):
        count += (bisect_right(balances, b - low, 0, j)
                  - bisect_left(balances, b - high, 0, j))
    return count
```

# Tests
```tests
entry = "count_periods"
examples = [
    (([3, -5, 4], 1, 4), 3, "day 1 (3), day 3 (4), and all three days (2)"),
    (([2, 2, 2], 4, 5), 2, "days 1 to 2 and days 2 to 3"),
    (([7], 0, 6), 0, "7 is outside the range"),
]
edges = [(([], 0, 5), "empty"), (([5], 5, 5), "single"), (([0, 0, 0], 0, 0), "zeros"), (([-1, -2, -3], -3, -1), "negatives"), (([1, -1, 1, -1], -1, 1), "alternating")]
def gen(rng):
    n = rng.randint(0, 9)
    low = rng.randint(-6, 4)
    return ([rng.randint(-5, 5) for _ in range(n)], low, low + rng.randint(0, 5))
def big(rng, n):
    return ([rng.randint(-10**9, 10**9) for _ in range(n)], -10**10, 10**10)
sizes = [2000, 6000, 18000]
```
