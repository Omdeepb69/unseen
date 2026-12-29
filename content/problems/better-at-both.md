---
id: better-at-both
title: Better at both
level: 4
concepts: [dp-lis, sort-patterns]
lookalikes: [greedy, intervals, two-pointers]
tier: interview
minutes: 35
signature: def better_at_both(climbers: list[list[int]]) -> int:
tell: A longest chain in which two numbers must grow at once. Sorting by one of them leaves a question about the other.
transfer: true
related: [growing-crowd]
---
# Statement
A climbing club puts together a show. Each member has two scores, `climbers[i] = [strength, balance]`. The members appear one after the other, and each one must be **strictly better** than the one before in strength **and** in balance.

The trainer may choose who appears and in which order. Return the largest number of members in the show.

# Constraints
- 0 ≤ len(climbers) ≤ 50,000
- 1 ≤ strength, balance ≤ 1,000,000,000

# Hints
1. The trainer chooses the order freely. Is there one order in which every valid show appears from left to right?
2. Sort by strength. What is still to be checked for the balance values of the chosen members?
3. That is a longest strictly increasing selection. One detail is left: two members with equal strength must not both appear.
4. Among equal strengths, sort the balance **downwards**. Then an increasing selection can never contain two of them.

# Coach
## After sorting by strength, which question remains?
- ( ) The longest block of neighbours with rising balance :: Members in between may be left out, so it need not be a block.
- (x) The longest rising selection of balance values :: The order takes care of the strength. Only the balance must still grow.
- ( ) The number of different balance values :: Different values can still be in the wrong order.

## Members [4, 1], [4, 2], [4, 3]: how long is the longest show, and what does a plain sort give?
- ( ) 3 and 3 :: All of them have the same strength. No one can follow another.
- ( ) 1 and 1 :: The plain sort leaves the balance rising: 1, 2, 3. The selection then has length 3.
- (x) 1 and 3 :: That is why equal strengths need the balance in falling order: 3, 2, 1 contains no rising pair.

## Is it safe to always pick the member with the smallest balance among the next ones?
- ( ) Yes, it leaves the most room above :: It leaves the most room for balance, but it may skip many strength values.
- (x) No, it can jump over a whole chain :: With [1, 5], [2, 6], [3, 7], [4, 1], starting with balance 1 leaves nobody who is stronger.
- ( ) Yes, if the list is sorted by strength :: The example is sorted by strength.

# Brute
time: O(n²)
space: O(n)
Sort the members. For each one, look at everyone before and extend the longest show that ends with someone weaker in both scores.

```python
def better_at_both(climbers):
    order = sorted(climbers)
    length = []
    for i, (s, b) in enumerate(order):
        best = 0
        for j in range(i):
            if order[j][0] < s and order[j][1] < b and length[j] > best:
                best = length[j]
        length.append(best + 1)
    return max(length, default=0)
```

# Optimal
time: O(n log n)
space: O(n)
Sort by strength upwards and, for equal strength, by balance downwards. Now a strictly rising selection of balance values is exactly a valid show. Find the longest one with the list of smallest ends and binary search.

```python
from bisect import bisect_left

def better_at_both(climbers):
    order = sorted(climbers, key=lambda c: (c[0], -c[1]))
    ends = []
    for _, balance in order:
        k = bisect_left(ends, balance)
        if k == len(ends):
            ends.append(balance)
        else:
            ends[k] = balance
    return len(ends)
```

# Idiomatic
time: O(n log n)
space: O(n)
Without the trick with the falling order: handle all members of the same strength together. First find all places, then write them. Members of equal strength do not see each other. This costs a few more lines and needs no explanation of the sort key.

```python
from bisect import bisect_left
from itertools import groupby

def better_at_both(climbers):
    ends = []
    for _, group in groupby(sorted(climbers), key=lambda c: c[0]):
        places = [(bisect_left(ends, b), b) for _, b in group]
        for k, b in places:
            if k == len(ends):
                ends.append(b)
            else:
                ends[k] = min(ends[k], b)
    return len(ends)
```

# Correctness
**Every valid show is a rising selection.** Its strengths grow strictly, so in the sorted order its members appear from left to right, and their balance values grow strictly.

**Every rising selection is a valid show.** Take two members of the selection, one after the other. The later one has at least the same strength. If the strengths were equal, the falling order would put the higher balance first, and the balance could not rise. So the strength is strictly larger, and the balance is larger by choice.

The two sets are therefore the same, and the longest increasing subsequence is the answer.

# Wrong turns
- Sorting plainly by both values. Members of equal strength then follow each other.
- Sorting by the sum of the scores. A higher sum does not mean better in both.
- Comparing only neighbours after sorting. A single member with an odd balance would break the chain, although he can be left out.

# Interview
- What if "at least as good" is enough in both? => Sort by both values upwards and use `bisect_right`.
- What about three scores? => Sorting removes one dimension only. Two remain, which needs a more powerful structure or an O(n²) table.
- How do you name the members of the show? => Store for each member who came before, as in the longest increasing subsequence, and walk back.

# Edge cases
- No members: 0.
- All have the same strength: 1.
- All have the same balance: 1.
- Two identical members.

# Bug
tag: wrong-order
The members are sorted by strength and, for ties, by balance upwards. Members of the same strength then form a rising run of balance values and are all accepted.

```python
from bisect import bisect_left

def better_at_both(climbers):
    ends = []
    for _, balance in sorted(climbers):
        k = bisect_left(ends, balance)
        if k == len(ends):
            ends.append(balance)
        else:
            ends[k] = balance
    return len(ends)
```

# Tests
```tests
entry = "better_at_both"
examples = [
    (([[5, 4], [6, 4], [6, 7], [2, 3]],), 3, "[2, 3], [5, 4], [6, 7]"),
    (([[4, 1], [4, 2], [4, 3]],), 1, "Nobody is stronger than another"),
    (([[1, 5], [2, 6], [3, 7], [4, 1]],), 3, "The last member is left out"),
]
edges = [(([],), "empty"), (([[3, 3]],), "single"), (([[2, 2], [2, 2]],), "duplicates"), (([[1, 9], [2, 9], [3, 9]],), "same-balance"), (([[1, 4], [2, 3], [3, 2], [4, 1]],), "falling")]
def gen(rng):
    return ([[rng.randint(1, 5), rng.randint(1, 5)] for _ in range(rng.randint(0, 8))],)
def big(rng, n):
    return ([[i // 2 + rng.randint(1, 300), i // 2 + rng.randint(1, 300)] for i in range(n)],)
sizes = [500, 4000, 20000]
```
