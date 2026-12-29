---
id: growing-crowd
title: A growing crowd
level: 3
concepts: [dp-lis, binary-search]
lookalikes: [sliding-window, monotonic-stack, sort-patterns]
tier: interview
minutes: 30
signature: def growing_crowd(audience: list[int]) -> int:
tell: Keep the order, skip what you like, and every chosen value must be larger than the one before.
transfer: false
related: [better-at-both]
---
# Statement
A band has offers for a series of concerts, in a fixed order of dates. Concert `i` would have `audience[i]` visitors. The band accepts as many as it likes, but wants every concert it plays to have **strictly more** visitors than the one it played before.

Return the largest number of concerts it can play.

# Constraints
- 0 ≤ len(audience) ≤ 100,000
- 1 ≤ audience[i] ≤ 1,000,000,000

# Hints
1. The band has played some concerts. Which single fact limits what it can accept next?
2. For each concert, find the longest series that ends with it. That needs a look at all earlier concerts. What does it cost for 100,000?
3. Two series have the same length. One ends with 500 visitors, the other with 300. Which one is worth keeping?
4. For each length, keep the smallest last value. This list is sorted, so the place for a new concert can be found by binary search.

# Coach
## 100,000 concerts. Which approach is fast enough?
- ( ) For each concert, compare with all earlier ones :: About 5,000,000,000 comparisons.
- (x) For each concert, one binary search :: About 1,700,000 steps.
- ( ) Try every selection :: There are 2¹⁰⁰⁰⁰⁰ of them.

## Two series of the same length end with 300 and with 500. Which can be forgotten?
- (x) The one that ends with 500 :: Every concert that can follow 500 can follow 300 too. It can never do better.
- ( ) The one that ends with 300 :: A concert with 400 could follow it, but not the other.
- ( ) Neither, both might still be needed :: Compare what can follow each of them. One set contains the other.

## The list of smallest ends is [2, 5, 9] and a concert with 5 arrives. What happens?
- ( ) 5 is inserted, giving [2, 5, 5, 9] :: The second 5 would claim a series of three that ends with 5, but equal values are not allowed.
- ( ) 9 is replaced, giving [2, 5, 5] :: That needs a series of length 2 with an end **below** 5.
- (x) Nothing changes :: 5 can only follow 2, and a series of length 2 ending with 5 is already known.

# Brute
time: O(n²)
space: O(n)
`length[i]` is the longest series that ends with concert i. Look at all earlier concerts with fewer visitors and extend the best one.

```python
def growing_crowd(audience):
    length = []
    for i, x in enumerate(audience):
        best = 0
        for j in range(i):
            if audience[j] < x and length[j] > best:
                best = length[j]
        length.append(best + 1)
    return max(length, default=0)
```

# Optimal
time: O(n log n)
space: O(n)
`ends[k]` is the smallest last value of any series of length k + 1. A new concert x extends the longest series that ends below x. That is the position of the first entry that is not smaller than x. Overwrite that entry, or append if there is none.

```python
from bisect import bisect_left

def growing_crowd(audience):
    ends = []
    for x in audience:
        k = bisect_left(ends, x)
        if k == len(ends):
            ends.append(x)
        else:
            ends[k] = x
    return len(ends)
```

# Idiomatic
time: O(n log n)
space: O(n)
A slice assignment covers both cases: replacing an entry, or appending at the end when k is the length of the list.

```python
from bisect import bisect_left

def growing_crowd(audience):
    ends = []
    for x in audience:
        k = bisect_left(ends, x)
        ends[k:k + 1] = [x]
    return len(ends)
```

# Correctness
**Invariant.** After each concert, `ends[k]` is the smallest last value of a series of length k + 1 among the concerts so far, and the list is strictly increasing.

Let k be the first position with `ends[k] >= x`. Then `ends[k - 1] < x`, so a series of length k can be extended by x, giving length k + 1 with the end x. This is not worse than the old `ends[k]`. For longer series nothing improves: they would need a series of length k + 1 that ends below x, and there is none. Entries before k are smaller than x and stay the best. The order is preserved because x lies above `ends[k - 1]` and not above the old `ends[k]`.

The length of the list is therefore the length of the longest series.

# Wrong turns
- Accepting each concert that is larger than the last accepted one. [5, 1, 2, 3] gives 1 instead of 3.
- Reading `ends` as the solution itself. For [2, 5, 1] it is [1, 5], although 1 comes after 5.
- Sorting the concerts. The dates are fixed.

# Interview
- How do you return the concerts themselves? => Store for each concert the index of the one before it in its series, and the index behind each entry of `ends`. Walk back from the last entry.
- What if equal sizes are allowed? => Use `bisect_right`, so that an equal value extends the series.
- What if the total number of visitors should be as large as possible? => Then one best end per length is not enough. Use a structure over the sorted sizes that answers "largest total with an end below x", such as a Fenwick tree for maxima.

# Edge cases
- No offers: 0.
- Falling sizes: 1.
- All sizes equal: 1.
- Already rising: all of them.

# Bug
tag: off-by-one
`bisect_right` places an equal value behind the existing one. Two concerts of the same size then extend each other, although the crowd must grow strictly.

```python
from bisect import bisect_right

def growing_crowd(audience):
    ends = []
    for x in audience:
        k = bisect_right(ends, x)
        ends[k:k + 1] = [x]
    return len(ends)
```

# Tests
```tests
entry = "growing_crowd"
examples = [
    (([300, 100, 200, 500, 400],), 3, "100, 200, 500 or 100, 200, 400"),
    (([7, 7, 7],), 1, "Equal is not more"),
    (([5, 1, 2, 3],), 3, "Skip the first offer"),
]
edges = [(([],), "empty"), (([9],), "single"), (([5, 4, 3, 2],), "falling"), (([1, 2, 3, 4],), "rising"), (([2, 5, 9, 5, 6, 7],), "duplicates")]
def gen(rng):
    return ([rng.randint(1, 9) for _ in range(rng.randint(0, 10))],)
def big(rng, n):
    return ([i + rng.randint(1, 500) for i in range(n)],)
sizes = [500, 4000, 25000]
```
