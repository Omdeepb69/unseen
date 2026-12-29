---
id: rain-terraces
title: Water between the columns
level: 4
concepts: [two-pointers, monotonic-stack]
lookalikes: [sliding-window, prefix-sums, greedy]
tier: interview
minutes: 30
signature: def standing_water(columns: list[int]) -> int:
tell: What happens at one position depends on the highest thing to its left and the highest thing to its right.
transfer: false
related: [fence-poster]
---
# Statement
Stone columns of different heights stand in a row without gaps. Seen from the side, column `i` is 1 unit wide and `columns[i]` units high.

It rains until no more water can stay. Water runs off both ends of the row. Return how many square units of water remain standing on top of the columns.

# Constraints
- 0 ≤ len(columns) ≤ 100,000
- 0 ≤ columns[i] ≤ 100,000

# Hints
1. Forget the pools. Stand on one single column. What decides how high the water above it is?
2. Water above column i rises to the lower of two heights: the highest column to its left and the highest to its right.
3. Two passes give you both heights for every column. Now ask whether you need both of them exactly, or only the smaller one.
4. Put a pointer at each end and remember the highest column seen from each side. The side with the lower record is already decided, so settle that column and move inwards.

# Coach
## How high does the water stand above column i?
- ( ) To the height of its taller neighbour :: Neighbours alone are not enough. In 5, 1, 2, 1, 5 the water stands at 5 everywhere.
- (x) To the lower of the highest column on each side :: Water escapes over the lower side. If column i itself is higher, no water stands on it.
- ( ) To the highest column in the whole row :: Water would run off the lower side long before that.

## What does the direct method compute again and again?
- (x) The highest column to the left and right of every position :: Moving one step changes each of these by at most one comparison, yet the direct method rescans the row.
- ( ) The sum of the water :: That is one addition per column.
- ( ) The height of column i :: Reading one element is O(1).

## From the left the highest so far is 3, from the right it is 7. What do you know?
- ( ) The water above the right pointer stands at 7 :: Its left side may contain only lower columns. The left record of 3 so far does not settle it.
- ( ) Nothing until both pointers meet :: You know one side completely.
- (x) The water above the left pointer stands at 3 :: Its true right maximum is at least 7, so the smaller value is 3, whatever lies in the middle.

# Brute
time: O(n²)
space: O(1)
For each column, scan everything to its left and everything to its right. The definition turned into code, with the same maxima computed over and over.

```python
def standing_water(columns):
    total = 0
    for i, height in enumerate(columns):
        left = right = height
        for j in range(i):
            left = max(left, columns[j])
        for j in range(i + 1, len(columns)):
            right = max(right, columns[j])
        total += min(left, right) - height
    return total
```

# Optimal
time: O(n)
space: O(1)
Walk inwards from both ends and keep the highest column met on each side. The smaller record decides the water level on its own side, because the other side is known to be at least as high. Settle that column and move on.

```python
def standing_water(columns):
    left, right = 0, len(columns) - 1
    left_max = right_max = total = 0
    while left <= right:
        if left_max <= right_max:          # left side is decided
            left_max = max(left_max, columns[left])
            total += left_max - columns[left]
            left += 1
        else:
            right_max = max(right_max, columns[right])
            total += right_max - columns[right]
            right -= 1
    return total
```

# Idiomatic
time: O(n)
space: O(n)
`itertools.accumulate` with `max` gives the running maximum in one call. Three short lines that say exactly what the definition says. The price is two extra lists.

```python
from itertools import accumulate

def standing_water(columns):
    from_left = accumulate(columns, max)
    from_right = [*accumulate(reversed(columns), max)][::-1]
    return sum(min(a, b) - h
               for a, b, h in zip(from_left, from_right, columns))
```

# Correctness
Let L(i) and R(i) be the highest columns in `0..i` and `i..n-1`. The water above column i is min(L(i), R(i)) minus its height.

**Invariant.** `left_max` is the highest column before `left`, and `right_max` is the highest after `right`.

Suppose `left_max` ≤ `right_max`. After including `columns[left]`, `left_max` equals L(left). If column `left` did not raise it, then R(left) ≥ `right_max` ≥ L(left), so the level is L(left). If it did raise it, the column is its own maximum, the level is its own height, and the formula adds 0. Both cases are correct. The other branch is the mirror image, and each step settles one column.

# Wrong turns
- Comparing only with direct neighbours. For `[5, 1, 2, 1, 5]` that gives 1 + 0 + 1 instead of 4 + 3 + 4.
- Measuring between pairs of equal heights. In `[2, 0, 5]` the pool has walls of different heights.
- Letting columns contribute negative water. A column higher than one of its sides holds 0, never less.

# Interview
- Can you solve it with a stack? => Yes. Keep falling heights. When a higher column arrives, pop the floor and add a horizontal layer between the new top and the newcomer. O(n) time and O(n) space, and it works when columns arrive one at a time.
- The columns are now a grid seen from above. => Start from the border with a min-heap and always expand the lowest wall inwards. That gives O(cells × log cells).
- Two extra lists are cheap. Is O(1) space worth the extra thought? => For 100,000 columns, hardly. It matters when the data is too large to copy. Say so, and offer the two-list version first if you are short of time.

# Edge cases
- Fewer than three columns: nothing can hold water
- Rising or falling rows: 0
- Zeros at the ends: they hold nothing
- A flat row

# Bug
tag: missing-clamp
The maxima exclude the column itself, so a column that rises above one of its sides adds a negative amount. Either include the column in both maxima, or clamp the difference at 0.

```python
def standing_water(columns):
    n = len(columns)
    left, right = [0] * n, [0] * n
    for i in range(1, n):
        left[i] = max(left[i - 1], columns[i - 1])
    for i in range(n - 2, -1, -1):
        right[i] = max(right[i + 1], columns[i + 1])
    return sum(min(left[i], right[i]) - columns[i]
               for i in range(1, n - 1))
```

# Tests
```tests
entry = "standing_water"
examples = [
    (([3, 0, 2, 0, 4],), 7, "Level 3 everywhere: 3 + 1 + 3."),
    (([1, 0, 2, 1, 0, 1, 3],), 5, "1 in the first gap, then 1 + 2 + 1 at level 2."),
    (([2, 5, 1],), 0, "The high column has nothing above it, and both ends drain."),
]
edges = [(([],), "empty"), (([4],), "single"), (([4, 4],), "two"), (([1, 2, 3, 4],), "rising"), (([5, 5, 5],), "all-equal"), (([5, 1, 2, 1, 5],), "island"), (([0, 3, 0, 3, 0],), "zero-ends")]
def gen(rng):
    return ([rng.randint(0, 6) for _ in range(rng.randint(0, 9))],)
def big(rng, n):
    return ([rng.randint(0, 100000) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```
