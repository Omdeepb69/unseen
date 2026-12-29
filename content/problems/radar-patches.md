---
id: radar-patches
title: The best covered spot
level: 4
concepts: [compression, difference-arrays, sweep-line]
lookalikes: [dp-grid, sliding-window, binary-search]
tier: contest
minutes: 40
signature: def best_cover(patches: list[tuple[int, int, int, int]]) -> int:
tell: Few rectangles with enormous coordinates. Only the positions of their edges matter.
transfer: false
related: [city-outline]
---
# Statement
Several radar stations watch the sea. Each one covers a rectangle `(x1, y1, x2, y2)` with `x1 < x2` and `y1 < y2`: all points with `x1 ≤ x < x2` and `y1 ≤ y < y2`, measured in metres.

A spot is well watched if many stations cover it. Return the largest number of stations that cover one and the same spot.

# Constraints
- 0 ≤ len(patches) ≤ 400
- 0 ≤ x1 < x2 ≤ 1,000,000,000
- 0 ≤ y1 < y2 ≤ 1,000,000,000

# Hints
1. There are 10¹⁸ spots of one square metre. In how many of them can something new begin?
2. Move a spot to the left until it would leave one of its rectangles. Then move it down in the same way. Where does it end?
3. So only the x and y values that occur in the input matter. How large is a grid made of these values?
4. Give each x and y its rank. In a grid over the ranks, add 1 to every rectangle with a two-dimensional difference array, then take running sums in both directions.

# Coach
## There are 400 rectangles. How many different x values can occur as edges?
- ( ) 400 :: Every rectangle has two of them, x1 and x2.
- (x) At most 800 :: So the compressed grid has at most 800 × 800 = 640,000 cells instead of 10¹⁸.
- ( ) 1,000,000,000 :: That many are possible, but only those in the input occur.

## What does one cell of the compressed grid stand for?
- ( ) One square metre :: Only if two neighbouring edges happen to be 1 metre apart.
- (x) A block between two neighbouring x values and two neighbouring y values :: No edge runs through the block, so all its spots are covered by the same stations.
- ( ) One rectangle of the input :: A rectangle may consist of many blocks.

## Adding 1 to every cell of every rectangle may take 400 × 640,000 steps. How do you avoid that?
- (x) Mark only four corners per rectangle, and take running sums at the end :: Four additions per rectangle, then two passes over the grid.
- ( ) Skip rectangles that lie inside others :: They still count as stations.
- ( ) Use a set of cells per rectangle :: The sets would be as large as the rectangles.

# Brute
time: O(n³)
space: O(n)
A best spot can be moved left and down until it touches a left and a lower edge without losing a station. So it is enough to try each pair of a left edge x1 and a lower edge y1, and count the stations that cover this point.

```python
def best_cover(patches):
    best = 0
    for x in {p[0] for p in patches}:
        for y in {p[1] for p in patches}:
            count = 0
            for x1, y1, x2, y2 in patches:
                if x1 <= x < x2 and y1 <= y < y2:
                    count += 1
            best = max(best, count)
    return best
```

# Optimal
time: O(n²)
space: O(n²)
Compress both axes. In a grid over the ranks, each rectangle changes four corners of a difference array. Running sums along the rows and then from row to row restore the number of stations per block, and the largest one is the answer.

```python
from itertools import accumulate

def best_cover(patches):
    if not patches:
        return 0
    xs = sorted({x for p in patches for x in (p[0], p[2])})
    ys = sorted({y for p in patches for y in (p[1], p[3])})
    px = {x: i for i, x in enumerate(xs)}
    py = {y: i for i, y in enumerate(ys)}
    change = [[0] * len(ys) for _ in xs]
    for x1, y1, x2, y2 in patches:
        begin, end = change[px[x1]], change[px[x2]]
        begin[py[y1]] += 1
        begin[py[y2]] -= 1
        end[py[y1]] -= 1
        end[py[y2]] += 1
    best = 0
    cover = [0] * len(ys)
    for row in change:
        cover = [a + b for a, b in zip(cover, accumulate(row))]
        best = max(best, max(cover))
    return best
```

# Idiomatic
time: O(n²)
space: O(n)
Fix one left edge x at a time. Among the rectangles that cover this x, only the y ranges matter, and their largest overlap is a one-dimensional sweep. Less memory and no difference array.

```python
def best_cover(patches):
    by_y = [(y1, 1, x1, x2) for x1, y1, x2, y2 in patches]
    by_y += [(y2, -1, x1, x2) for x1, y1, x2, y2 in patches]
    by_y.sort()                    # ends before starts at ties
    best = 0
    for x in {p[0] for p in patches}:
        active = 0
        for _, change, x1, x2 in by_y:
            if x1 <= x < x2:
                active += change
                if active > best:
                    best = active
    return best
```

# Correctness
**Blocks are uniform.** No edge lies strictly between two neighbouring values of `xs` or `ys`. So all spots in a block are covered by the same stations, and one number per block is enough.

**The counts are right.** A rectangle puts +1 at (x1, y1), −1 at (x1, y2), −1 at (x2, y1) and +1 at (x2, y2). The sum of these marks over all cells up to (x, y) is 1 if x1 ≤ x < x2 and y1 ≤ y < y2, and otherwise the marks cancel to 0. Running sums in both directions compute this for all rectangles at once.

The largest block count is reached at a real spot, because each block with a positive count has positive width and height.

# Wrong turns
- A grid over metres. 10¹⁸ cells fit nowhere.
- Counting for each rectangle how many others overlap it. In a row of three where the middle one overlaps both neighbours, that gives 3 at the middle one, but no spot is covered three times.
- Testing the corners of the rectangles only. In a cross of two rectangles no corner of one lies inside the other, but they share a spot.

# Interview
- What if there are 100,000 rectangles? => The grid is too large. Sweep over x and keep the counts over y in a segment tree with range addition and a global maximum: O(n log n).
- What if the edges belong to the rectangles? => Use x2 + 1 and y2 + 1 as the ends for whole metres. Rectangles that only touch then share spots.
- Can you also return the spot? => Yes, the corner (xs[i], ys[j]) of the best block.

# Edge cases
- No stations: 0
- Rectangles that only touch along an edge: they share no spot
- Identical rectangles
- A cross, where no corner lies inside the other rectangle

# Bug
tag: overcounting
This counts, for each station, all stations that overlap it. Two stations may both overlap a third without overlapping each other. Being pairwise connected to one rectangle is not the same as sharing a spot.

```python
def best_cover(patches):
    best = 0
    for ax1, ay1, ax2, ay2 in patches:
        count = 0
        for x1, y1, x2, y2 in patches:
            if x1 < ax2 and ax1 < x2 and y1 < ay2 and ay1 < y2:
                count += 1
        best = max(best, count)
    return best
```

# Tests
```tests
entry = "best_cover"
examples = [
    (([(0, 0, 10, 10), (5, 5, 20, 20), (8, 0, 9, 7)],), 3, "All three cover the spot (8, 5)."),
    (([(0, 0, 4, 4), (4, 0, 8, 4)],), 1, "The two rectangles only touch."),
    (([(0, 4, 9, 5), (4, 0, 5, 9)],), 2, "A cross: they share the spot (4, 4)."),
]
edges = [(([],), "empty"), (([(1, 1, 2, 2)],), "single"), (([(0, 0, 3, 3)] * 3,), "duplicates"), (([(0, 0, 4, 1), (3, 0, 9, 1), (8, 0, 12, 1)],), "chain"), (([(0, 0, 1000000000, 1000000000), (999999999, 999999999, 1000000000, 1000000000)],), "boundary")]
def gen(rng):
    out = []
    for _ in range(rng.randint(0, 6)):
        x, y = rng.randint(0, 6), rng.randint(0, 6)
        out.append((x, y, x + rng.randint(1, 4), y + rng.randint(1, 4)))
    return (out,)
def big(rng, n):
    out = []
    for _ in range(n):
        x, y = rng.randint(0, 5 * 10**8), rng.randint(0, 5 * 10**8)
        out.append((x, y, x + rng.randint(1, 5 * 10**8), y + rng.randint(1, 5 * 10**8)))
    return (out,)
sizes = [40, 120, 360]
```
