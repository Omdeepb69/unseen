---
id: rope-fence
title: A rope around the trees
level: 4
concepts: [geometry, sort-patterns, stacks]
lookalikes: [monotonic-stack, intervals, greedy]
tier: contest
minutes: 40
signature: def rope_corners(trees: list[tuple[int, int]]) -> list[tuple[int, int]]:
tell: The tightest outline around a set of points.
transfer: false
related: [sliding-tokens]
---
# Statement
A gardener wants to enclose all trees in a park with one rope, pulled tight. Tree `i` stands at the point `trees[i] = (x, y)`. The rope touches some trees and runs straight between them.

Return the trees at which the rope **changes direction**, as a list of points:

- counterclockwise,
- beginning with the tree with the smallest x, and among those the smallest y.

Trees that the rope only passes on a straight stretch do not belong to the list. If all trees stand on one line, return its two ends. For a single point, return this point.

# Constraints
- 1 ≤ len(trees) ≤ 50,000
- −1,000,000,000 ≤ x, y ≤ 1,000,000,000
- The same point may appear more than once.

# Hints
1. Which trees certainly touch the rope? Think of the ones furthest to the left and to the right.
2. These two split the rope into a lower and an upper part. Walk along the lower part from left to right. In which direction do you turn at each tree?
3. Add the trees in the order of x. If the last three make a right turn or no turn, what do you know about the middle one?
4. Remove it, and check again with the one before. The sign of a cross product tells you the direction of the turn, with whole numbers only.

# Coach
## You walk along the finished rope counterclockwise. What can happen at a corner?
- ( ) Left and right turns alternate :: A right turn would be a dent. A tight rope has none.
- (x) Only left turns :: This is the property that defines the outline, and that the algorithm maintains.
- ( ) Right turns only on the upper part :: Counterclockwise you walk the upper part from right to left. There you turn left as well.

## Three trees a, b, c with rising x, on the lower part. The turn at b is to the right. What about b?
- (x) It can be removed for good :: b lies above the straight line from a to c. The rope passes below it, whatever comes later.
- ( ) It must be kept in case c is removed later :: If c is removed, that is because of an even lower tree. The rope only moves further away from b.
- ( ) a must be removed :: a can be the leftmost tree, which certainly touches the rope.

## Coordinates go up to 1,000,000,000. How should you calculate the direction?
- ( ) By comparing slopes with division :: Vertical lines divide by zero, and nearly equal slopes become equal after rounding.
- ( ) By angles from atan2 :: Rounding again: three trees on a line can appear as a tiny turn.
- (x) By a cross product of whole numbers :: Subtraction and multiplication only. Python's integers do not overflow, so the sign is exact.

# Brute
time: O(n · corners), up to O(n²)
space: O(n)
Gift wrapping: start at the leftmost tree. Look for the next corner by going through all trees and keeping the one that has no other tree to its right. If several are on one line, take the farthest. Stop when you are back at the start.

```python
def rope_corners(trees):
    points = sorted(set(trees))
    if len(points) == 1:
        return points
    corners, here = [], points[0]
    while True:
        corners.append(here)
        best = None
        for p in points:
            if p == here:
                continue
            if best is None:
                best = p
                continue
            turn = ((best[0] - here[0]) * (p[1] - here[1])
                    - (best[1] - here[1]) * (p[0] - here[0]))
            far = (abs(p[0] - here[0]) + abs(p[1] - here[1])
                   > abs(best[0] - here[0]) + abs(best[1] - here[1]))
            if turn < 0 or turn == 0 and far:
                best = p
        here = best
        if here == points[0]:
            return corners
```

# Optimal
time: O(n log n)
space: O(n)
Andrew's method: sort the points, then build the lower part from left to right with a stack. While the last two points and the new one do not make a left turn, remove the last one. The upper part is built the same way from right to left. The two ends appear in both parts, so drop one copy of each.

```python
def rope_corners(trees):
    points = sorted(set(trees))
    if len(points) <= 2:
        return points

    def half(sequence):
        out = []
        for x, y in sequence:
            while len(out) >= 2:
                (ax, ay), (bx, by) = out[-2], out[-1]
                turn = (bx - ax) * (y - ay) - (by - ay) * (x - ax)
                if turn > 0:
                    break
                out.pop()                # not a left turn
            out.append((x, y))
        return out

    lower = half(points)
    upper = half(reversed(points))
    return lower[:-1] + upper[:-1]
```

# Idiomatic
time: O(n log n)
space: O(n)
Points as complex numbers make the cross product short: for u = p + qi and v = r + si, the imaginary part of conj(u) · v is ps − qr. Mind the limit: complex numbers are floats, exact only while the products stay below 2⁵³. So use this for coordinates up to a few ten million, as in contests with small numbers.

```python
def rope_corners(trees):
    points = [complex(*p) for p in sorted(set(trees))]
    if len(points) <= 2:
        return sorted(set(trees))

    def half(sequence):
        out = []
        for p in sequence:
            while len(out) > 1 and (
                (out[-1] - out[-2]).conjugate() * (p - out[-2])
            ).imag <= 0:
                out.pop()
            out.append(p)
        return out[:-1]

    ring = half(points) + half(points[::-1])
    return [(int(p.real), int(p.imag)) for p in ring]
```

# Correctness
**Invariant.** After each point, the stack holds the corners of the lower outline of all points read so far, from the leftmost to the newest.

The newest point has the greatest x (or the same x and a greater y), so it lies on the outline. Let a, b be the last two on the stack and p the new point, without a left turn at b. Then b lies on or above the segment from a to p, so it is no corner of the lower outline, neither now nor after further points. It is removed, and the same test applies to the next one. When a left turn remains, all turns on the stack are left turns, so there is no dent, and all removed points lie on or above it.

By symmetry, the second walk gives the upper outline. Both share exactly the two ends.

**Cost.** Each point is added once and removed at most once per walk. So the walks are O(n), and sorting dominates.

# Wrong turns
- Removing only when the turn is to the right. On a straight side, trees in the middle then stay in the list.
- Using `if` instead of `while`. One new tree can make several earlier ones superfluous.
- Forgetting identical points. A cross product with two equal points is 0 and tells nothing.
- Taking the trees with extreme x and y only. That finds at most four corners.

# Interview
- How do you get the length of the rope? => Add the distances between neighbouring corners, with `math.dist`, including the one from the last to the first.
- What if trees on the straight sides should be listed as well? => Remove only for real right turns (turn < 0). When all trees are on one line, take care not to list them twice.
- When is gift wrapping better? => If the outline has very few corners, say 5 for a million trees: 5 passes without sorting.

# Edge cases
- One tree, or several at the same point.
- Two trees.
- All trees on one line, also a vertical one.
- Trees in the middle of a side.

# Bug
tag: off-by-one
The comparison is `< 0` instead of `<= 0`, so only real right turns lead to a removal. Trees in the middle of a straight side stay in the result, although the rope does not change direction there.

```python
def rope_corners(trees):
    points = sorted(set(trees))
    if len(points) <= 2:
        return points
    def half(sequence):
        out = []
        for x, y in sequence:
            while len(out) >= 2:
                (ax, ay), (bx, by) = out[-2], out[-1]
                turn = (bx - ax) * (y - ay) - (by - ay) * (x - ax)
                if turn >= 0:
                    break
                out.pop()
            out.append((x, y))
        return out
    return half(points)[:-1] + half(reversed(points))[:-1]
```

# Tests
```tests
entry = "rope_corners"
examples = [
    (([(0, 0), (4, 0), (4, 3), (0, 3), (2, 1)],), [(0, 0), (4, 0), (4, 3), (0, 3)], "the tree at (2, 1) stands inside"),
    (([(0, 0), (2, 0), (4, 0), (2, 5)],), [(0, 0), (4, 0), (2, 5)], "the rope passes (2, 0) without a change of direction"),
    (([(3, 3), (1, 1), (2, 2)],), [(1, 1), (3, 3)], "all on one line, so only its ends"),
]
edges = [(([(5, 5)],), "single"), (([(1, 2), (1, 2)],), "duplicates"), (([(0, 5), (0, 1), (0, 3)],), "vertical line"), (([(-1, 0), (0, -1), (1, 0), (0, 1), (0, 0)],), "negatives")]
def gen(rng):
    return ([(rng.randint(-3, 3), rng.randint(-3, 3)) for _ in range(rng.randint(1, 10))],)
def big(rng, n):
    points = [(x, x * x) for x in range(-(n // 2), n // 2)]
    rng.shuffle(points)
    return (points,)
sizes = [500, 1500, 5000]
```
