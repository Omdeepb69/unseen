---
id: cheaper-later
title: Cheaper if you wait
level: 4
concepts: [fenwick, compression]
lookalikes: [monotonic-stack, sliding-window, two-pointers]
tier: contest
minutes: 40
signature: def cheaper_later(prices: list[int]) -> list[int]:
tell: For every position, count the smaller values on one side. The next smaller one is not enough, all of them count.
transfer: true
related: [water-ledger]
---
# Statement
A shop publishes the price of a ticket for each of the coming days. A credit note can push a price below zero.

For every day you want to know: on how many **later** days is the ticket strictly cheaper than on this day?

Return a list with one number per day.

# Constraints
- 0 ≤ len(prices) ≤ 50,000
- −1,000,000,000 ≤ price ≤ 1,000,000,000

# Hints
1. If you go through the days from the first to the last, you do not know the later prices yet. In which direction would they already be known?
2. Going from right to left, you keep a collection of prices. Which question do you ask it, and what do you add to it?
3. "How many collected prices are below x?" is a prefix sum over a table that counts how often each price has occurred. The table changes after every day.
4. Prices up to a billion do not fit as positions in a table. Only their order matters: replace each price by its rank among the distinct prices.
5. A Fenwick tree over the ranks answers with `prefix(rank − 1)` and records with `add(rank, 1)`.

# Coach
## A monotonic stack finds the next cheaper day in O(n). Why does it not solve this task?
- ( ) It cannot deal with negative prices :: It only compares, so the sign is irrelevant.
- (x) It discards days that still count :: For 5, 1, 3 both later days are cheaper than the first. The stack drops the 3 as soon as the 1 covers it, but the count needs both.
- ( ) It has to be run from right to left :: It can run in either direction. The information it has thrown away is missing in both.

## While you go from right to left, which two operations must the collection support?
- ( ) Give the minimum, and remove the oldest price :: The minimum tells you whether a cheaper day exists. It does not tell you how many there are.
- ( ) Tell whether x is present, and add x :: A set does this, but membership says nothing about smaller values.
- (x) Count values below x, and add x :: Both must be fast, because they alternate. That is where a Fenwick tree fits.

## The prices are 900000000, −5 and 40. Which positions do they get in the table?
- (x) 3, 1 and 2 :: The rank among the sorted distinct prices. The order is kept, and the table has only three places.
- ( ) Their own values, plus an offset of 5 :: The table would need 900,000,005 places.
- ( ) 1, 2 and 3, in order of appearance :: Then position no longer reflects the order of the prices, and prefixes mean nothing.

# Brute
time: O(n²)
space: O(1)
For each day, look at all later days and count the cheaper ones. For 50,000 days that is 1,250,000,000 comparisons.

```python
def cheaper_later(prices):
    out = []
    for i, today in enumerate(prices):
        count = 0
        for j in range(i + 1, len(prices)):
            if prices[j] < today:
                count += 1
        out.append(count)
    return out
```

# Optimal
time: O(n log n)
space: O(n)
Go from the last day to the first. A Fenwick tree counts how often each rank has occurred so far. For the current day, the prefix up to `rank - 1` counts all later, cheaper days. Then add the day itself.

```python
def cheaper_later(prices):
    rank = {p: r for r, p in enumerate(sorted(set(prices)), 1)}
    tree = [0] * (len(rank) + 1)
    out = []
    for p in reversed(prices):
        i, count = rank[p] - 1, 0
        while i > 0:                  # ranks 1 .. rank - 1
            count += tree[i]
            i -= i & -i
        out.append(count)
        i = rank[p]
        while i < len(tree):          # record this day
            tree[i] += 1
            i += i & -i
    out.reverse()
    return out
```

# Idiomatic
time: O(n²) moves in the worst case, O(n log n) comparisons
space: O(n)
Keep the later prices in a sorted list. `bisect_left` returns the number of smaller values directly, and `insort` adds a price. The insertion shifts elements, but a shift of 50,000 references is one fast block move of 400 KB. In Python, this version is often as fast as the Fenwick tree at these sizes. Say this trade-off aloud: above a few hundred thousand values it loses.

```python
from bisect import bisect_left, insort

def cheaper_later(prices):
    later, out = [], []
    for p in reversed(prices):
        out.append(bisect_left(later, p))
        insort(later, p)
    return out[::-1]
```

# Correctness
**Invariant.** Before day `i` is handled, the tree contains exactly the ranks of the prices on days i + 1 to n − 1.

It is empty at the last day, which has no later days. After day `i` has been counted, its rank is added, so the invariant holds for day i − 1.

A price is lower than another exactly when its rank is lower. So the prefix up to `rank − 1` counts exactly the later days with a strictly lower price. Equal prices have the same rank and are left out.

# Wrong turns
- Using `prefix(rank)` instead of `prefix(rank − 1)`. Equal later prices are then counted as cheaper.
- Adding the day before asking. With `rank − 1` this does no harm, but if you also want days that are "at most as expensive", every day counts itself.
- Giving equal prices different ranks by sorting positions instead of distinct values.

# Interview
- Can you do it without a tree? => With merge sort. While merging two sorted halves, each element of the left half learns how many elements of the right half have been placed before it. The sum over all levels is the answer. See [[divide-conquer]].
- What if only days in the next week count? => Remove each price from the tree when it is more than seven days ahead: add −1 at its rank.
- What if prices arrive live, and you are asked about the *earlier* cheaper days? => Then you can go from left to right. Without knowing the prices in advance, the ranks are missing. Use a sorted list or a balanced tree.

# Edge cases
- An empty list.
- All prices equal: only zeros.
- Falling prices: n − 1, n − 2, ..., 0.
- Negative prices and very large gaps.

# Bug
tag: off-by-one
The prefix includes the price's own rank. Later days with the *same* price are counted, although they are not cheaper.

```python
def cheaper_later(prices):
    rank = {p: r for r, p in enumerate(sorted(set(prices)), 1)}
    tree = [0] * (len(rank) + 1)
    out = []
    for p in reversed(prices):
        i, count = rank[p], 0
        while i > 0:
            count += tree[i]
            i -= i & -i
        out.append(count)
        i = rank[p]
        while i < len(tree):
            tree[i] += 1
            i += i & -i
    out.reverse()
    return out
```

# Tests
```tests
entry = "cheaper_later"
examples = [
    (([50, 20, 60, 10],), [2, 1, 1, 0], "after 50 come 20 and 10"),
    (([5, 5, 3],), [1, 1, 0], "an equal price is not cheaper"),
    (([4, 1, 3, 2],), [3, 0, 1, 0], "after 3 only the 2 is cheaper"),
]
edges = [(([],), "empty"), (([8],), "single"), (([2, 2, 2, 2],), "all-equal"), (([9, 7, 5, 3],), "falling"), (([1, 2, 3],), "rising"), (([-1, -1000000000, 1000000000, -5],), "negatives")]
def gen(rng):
    return ([rng.randint(-4, 5) for _ in range(rng.randint(0, 9))],)
def big(rng, n):
    return ([rng.randint(-10**9, 10**9) for _ in range(n)],)
sizes = [1500, 4500, 13500]
```
