---
id: shallow-water
title: Shallow water ahead
level: 4
concepts: [sparse-tables, segment-trees]
lookalikes: [prefix-sums, monotonic-queue, binary-search]
tier: contest
minutes: 35
signature: def shallowest(depths: list[int], trips: list[tuple[int, int]]) -> list[int]:
tell: Very many minimum questions about arbitrary ranges of a list that never changes.
transfer: false
related: [water-ledger]
---
# Statement
The depth of a river has been measured at every kilometre. `depths[i]` is the depth at kilometre `i` in centimetres.

A harbour office plans trips. A trip `(a, b)` leads from kilometre `a` to kilometre `b`, both included. Ships travel in both directions, so `a` may be larger than `b`.

For each trip, return the smallest depth along the way. The river bed does not change during planning.

# Constraints
- 1 ≤ len(depths) ≤ 100,000
- 0 ≤ len(trips) ≤ 100,000
- 0 ≤ depth ≤ 100,000
- 0 ≤ a, b < len(depths)

# Hints
1. How often is the same stretch of the river scanned if many trips pass through it?
2. For sums, prefix sums would solve this. Can you compute the minimum of a stretch from two prefix minimums?
3. For a minimum it does no harm to look at a place twice. So you may cover a stretch with two blocks that overlap.
4. Prepare the minimum of every block whose length is a power of two. For a trip, take the longest such length that fits, once from the left end and once up to the right end.

# Coach
## 100,000 trips with an average length of 30,000 kilometres are planned. What does scanning cost?
- ( ) 130,000 steps :: That adds the two numbers. Every trip has its own scan, so they multiply.
- (x) 3,000,000,000 steps :: Even at a few nanoseconds per step in C this takes many seconds.
- ( ) 1,700,000 steps :: That is n log n, about the cost of preparing the table.

## Two prepared blocks overlap in the middle of a trip. Why is that allowed here?
- (x) Because min(x, x) = x :: Places in the overlap are seen twice, and that does not change a minimum. For a sum they would be added twice.
- ( ) Because the overlap is always only one place :: It can be nearly the whole block. For a trip of 5 places, two blocks of length 4 share 3.
- ( ) Because the depths are not negative :: The sign plays no role for a minimum.

## Why not prepare the answer for every possible trip?
- ( ) The answers would be out of date soon :: The river bed does not change, so they would stay valid.
- ( ) It would make each trip slower :: Each trip would take one lookup. The price is paid elsewhere.
- (x) There are 5,000,000,000 of them :: Neither time nor memory suffice. The table with powers of two has about 1,700,000 entries.

# Brute
time: O(n) per trip
space: O(n)
Cut the stretch out of the list and take its minimum. The slice copies up to 100,000 references, and `min` reads them all, for every trip again.

```python
def shallowest(depths, trips):
    out = []
    for a, b in trips:
        if a > b:
            a, b = b, a
        out.append(min(depths[a:b + 1]))
    return out
```

# Optimal
time: O(n log n) to prepare, O(1) per trip
space: O(n log n)
Row `k` of the table holds the minimum of 2ᵏ places from each start. It is built from the row before: two blocks of half the length, side by side. For a trip of length `L`, take the largest power of two that fits. One block starts at the left end, the other stops at the right end. Together they cover everything.

```python
def shallowest(depths, trips):
    table, half = [depths], 1
    while 2 * half <= len(depths):
        prev = table[-1]
        table.append([x if x < y else y
                      for x, y in zip(prev, prev[half:])])
        half *= 2
    out = []
    for a, b in trips:
        if a > b:
            a, b = b, a
        k = (b - a + 1).bit_length() - 1
        row = table[k]
        out.append(min(row[a], row[b - (1 << k) + 1]))
    return out
```

# Idiomatic
time: O(n) to prepare, O(log n) per trip
space: O(n)
A segment tree needs only 2n entries and allows changes to the river bed. In return, each trip visits about 2 log n blocks. This form works for any length, not only for powers of two, because the order in which blocks are combined does not matter for a minimum.

```python
def shallowest(depths, trips):
    n = len(depths)
    tree = [0] * n + depths
    for i in range(n - 1, 0, -1):
        tree[i] = min(tree[2 * i], tree[2 * i + 1])
    out = []
    for a, b in trips:
        lo, hi = min(a, b) + n, max(a, b) + n + 1
        best = tree[lo]
        while lo < hi:
            if lo & 1:
                best = min(best, tree[lo])
                lo += 1
            if hi & 1:
                hi -= 1
                best = min(best, tree[hi])
            lo >>= 1
            hi >>= 1
        out.append(best)
    return out
```

# Correctness
**The table.** Row 0 holds single places. If row k − 1 is right, a block of length 2ᵏ consists of two neighbouring blocks of half the length, and its minimum is the smaller of both. So every row is right.

**The trip.** Let L be its length and 2ᵏ the largest power of two with 2ᵏ ≤ L. The left block starts at `a`, the right one ends at `b`, and both lie inside the stretch because 2ᵏ ≤ L. Since 2 × 2ᵏ > L, no place remains between them.

So every place of the stretch is in at least one block, and no place outside is. The smaller of the two block minimums is the minimum of the stretch.

# Wrong turns
- Computing with prefix minimums. If the shallowest place lies before `a`, the prefix up to `b` shows only that place, and the stretch itself remains unknown.
- Choosing `k` with `int(log2(L))`. For large numbers, floating point can round to the wrong side. `bit_length` is exact.
- Overlooking trips that run downwards in number. `(5, 2)` gives an empty slice.

# Interview
- What if you also need the place of the smallest depth? => Store positions instead of depths in the table and compare `depths[i]` when combining.
- The river bed changes from time to time. What now? => One change affects up to about n entries of the table. Switch to a segment tree with O(log n) for both.
- The table needs too much memory. What can you do? => Build it over blocks of about 16 places and scan the edges. Memory falls by a factor of 16, and each trip reads at most about 30 further places.

# Edge cases
- `a == b`: a single place.
- `a > b`.
- The trip covers the whole river.
- One place only, and no trips at all.

# Bug
tag: off-by-one
The right block starts one place too early, so it ends at `b - 1`. The last kilometre of a trip is overlooked, unless the length is a power of two and the left block covers everything.

```python
def shallowest(depths, trips):
    table, half = [depths], 1
    while 2 * half <= len(depths):
        prev = table[-1]
        table.append([min(x, y) for x, y in zip(prev, prev[half:])])
        half *= 2
    out = []
    for a, b in trips:
        if a > b:
            a, b = b, a
        k = (b - a + 1).bit_length() - 1
        row = table[k]
        out.append(min(row[a], row[max(a, b - (1 << k))]))
    return out
```

# Tests
```tests
entry = "shallowest"
examples = [
    (([40, 25, 60, 30, 55], [(0, 2), (2, 4), (4, 3)]), [25, 30, 30], "the last trip runs from kilometre 4 back to 3"),
    (([80, 70, 10], [(0, 2), (1, 1)]), [10, 70], "10 lies at the very end of the first trip"),
]
edges = [(([5], [(0, 0)]), "single"), (([5, 3], []), "no-trips"), (([7, 7, 7, 7], [(0, 3), (3, 1)]), "all-equal"), (([9, 8, 7, 6, 5], [(0, 4), (4, 0), (1, 3)]), "falling"), (([0, 100000], [(0, 1), (1, 1)]), "boundary")]
def gen(rng):
    n = rng.randint(1, 10)
    return ([rng.randint(0, 9) for _ in range(n)], [(rng.randrange(n), rng.randrange(n)) for _ in range(rng.randint(0, 5))])
def big(rng, n):
    trips = [(rng.randrange(n // 4), rng.randrange(n - n // 4, n)) for _ in range(n)]
    return ([rng.randint(0, 100000) for _ in range(n)], trips)
sizes = [2000, 7000, 24000]
```
