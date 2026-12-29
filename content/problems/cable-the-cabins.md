---
id: cable-the-cabins
title: Cabling the cabins
level: 3
concepts: [mst, greedy]
lookalikes: [dijkstra, dp-bitmask, components]
tier: interview
minutes: 25
signature: def cable_length(cabins: list[list[int]]) -> int:
tell: "Connect everything at the lowest total cost", with a price for every pair.
transfer: false
related: [gentlest-climb, quiet-depot]
---
# Statement
Cabins stand on a holiday estate at the positions `[x, y]`. All of them shall be part of one power grid. A cable between two cabins runs along the paths of the estate, which are parallel to the axes, so it has the length |x₁ − x₂| + |y₁ − y₂|. Cables start and end at cabins only, but any number may meet at a cabin.

Return the smallest total length of cable that connects all cabins, directly or through others.

# Constraints
- 1 ≤ len(cabins) ≤ 1,000
- −1,000,000 ≤ x, y ≤ 1,000,000
- No two cabins stand at the same position

# Hints
1. How many cables do you need at least for n cabins? Can a circle of cables be part of the best solution?
2. Look at a single cabin. Which of its possible cables is certainly not a mistake?
3. Suppose some cabins are already connected. Which cable would you lay next, and why can you not regret it?
4. For each unconnected cabin, remember the shortest cable to the grid so far. Connect the closest one, then compare the others with this new cabin only.

# Coach
## What shape does the cheapest grid have?
- ( ) A line that visits all cabins :: A line is allowed, but a cabin in the centre may serve many others with short cables.
- ( ) A star around the most central cabin :: Then distant neighbours would each need a long cable to the centre.
- (x) A tree with n − 1 cables :: In a circle, any cable could be removed. And with fewer than n − 1 cables, not everything is connected.

## The grid connects some cabins. Which cable is safe as the next one?
- (x) The shortest between a connected and an unconnected cabin :: Any solution must cross this border somewhere. Exchanging its crossing for the shortest one never costs more.
- ( ) The shortest from the cabin that was added last :: This builds a line. The shortest way out of the grid may start at an older cabin.
- ( ) The shortest between any two cabins :: It could join two connected cabins and close a circle.

## There are 1,000 cabins and so 499,500 possible cables. What is the best use of that?
- ( ) Sorting is impossible with so many :: It is possible, and Kruskal does it: about a second in Python. It is not the fastest way, though.
- (x) Compute distances when needed, store none :: With one best distance per cabin, n rounds of n comparisons are enough: 1,000,000 steps and O(n) memory.
- ( ) Only the 10 shortest per cabin matter :: This can fail: two distant villages may be joined by a cable that is short for nobody.

# Brute
time: O(n³)
space: O(n)
Grow the grid from cabin 0. For each new cable, compare every connected cabin with every unconnected one. The choice is right, but nearly all pairs are compared again in every round.

```python
def cable_length(cabins):
    inside = [cabins[0]]
    outside = cabins[1:]
    total = 0
    while outside:
        best, pick = min(
            (abs(a[0] - b[0]) + abs(a[1] - b[1]), i)
            for i, a in enumerate(outside) for b in inside)
        total += best
        inside.append(outside.pop(pick))
    return total
```

# Optimal
time: O(n²)
space: O(n)
Prim with an array. `way[i]` is the shortest cable from cabin i to the grid. After a cabin joins the grid, only the distance to **this** cabin is new, so each outside cabin needs one comparison.

```python
def cable_length(cabins):
    way = [float("inf")] * len(cabins)
    outside = set(range(1, len(cabins)))
    newest = total = 0
    while outside:
        x, y = cabins[newest]
        nearest = None
        for i in outside:
            a, b = cabins[i]
            d = abs(a - x) + abs(b - y)
            if d < way[i]:
                way[i] = d
            if nearest is None or way[i] < way[nearest]:
                nearest = i
        outside.remove(nearest)
        total += way[nearest]
        newest = nearest
    return total
```

# Idiomatic
time: O(n² log n)
space: O(n²)
Kruskal: all pairs, sorted by length, and union find. Shorter to explain, but it stores every pair. For 1,000 cabins that is half a million tuples, noticeably slower and larger than Prim.

```python
from itertools import combinations

def cable_length(cabins):
    parent = list(range(len(cabins)))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    cables = sorted(
        (abs(a[0] - b[0]) + abs(a[1] - b[1]), i, j)
        for (i, a), (j, b) in combinations(enumerate(cabins), 2))
    total = 0
    for length, i, j in cables:
        ri, rj = find(i), find(j)
        if ri != rj:
            parent[ri] = rj
            total += length
    return total
```

# Correctness
**Invariant.** The cables chosen so far are part of some cheapest grid T.

At the beginning no cable is chosen, so it holds. Let e be the shortest cable between the connected and the unconnected cabins. If T contains e, nothing is left to show. Otherwise T connects the ends of e by another way, which must cross from the connected to the unconnected cabins over some cable f. Remove f from T and add e. All cabins remain connected, and since e is not longer than f, the new grid is not more expensive. So it is a cheapest grid that contains all chosen cables and e.

After n − 1 steps the chosen cables connect everything, so they are a cheapest grid themselves.

# Wrong turns
- Always going from the last cabin to the nearest one. For cabins at 0, 1, −2 and 4 on a line, starting at 0, this gives 1 + 3 + 6 = 10 instead of 6.
- Connecting each cabin with its nearest neighbour. Two pairs of close cabins then remain separate.
- Pushing the distance from the start into the heap. That computes shortest routes, not the cheapest grid.

# Interview
- What if some cables already exist? => Merge their cabins first at price 0, then continue with Kruskal, or start Prim with `way` set to 0 for these pairs.
- What if there are 100,000 cabins? => O(n²) is too much. For this distance, each cabin needs only its nearest neighbour in each of 8 directions as a candidate, found with a sweep in O(n log n), followed by Kruskal.
- What if new junctions may be built anywhere? => Then it is the Steiner tree problem, for which no fast general method is known.

# Edge cases
- One cabin: 0.
- Two cabins: their distance.
- All cabins on one line: the distance between the two ends.
- Negative coordinates.

# Bug
tag: stale-state
`way` is overwritten with the distance to the newest cabin, instead of keeping the smaller value. The cables to all older cabins are forgotten, and the grid turns into a line.

```python
def cable_length(cabins):
    outside = set(range(1, len(cabins)))
    newest = total = 0
    way = {}
    while outside:
        x, y = cabins[newest]
        for i in outside:
            a, b = cabins[i]
            way[i] = abs(a - x) + abs(b - y)
        newest = min(outside, key=way.get)
        outside.remove(newest)
        total += way[newest]
    return total
```

# Tests
```tests
entry = "cable_length"
examples = [
    (([[0, 0], [2, 0], [0, 3], [2, 4]],), 8, "2 and 3 from the first cabin, then 3 from (0, 3) to (2, 4)"),
    (([[0, 0], [1, 0], [-2, 0], [4, 0]],), 6, "1 + 2 + 3 along the line"),
    (([[5, 5]],), 0, "nothing to connect"),
]
edges = [(([[1, 1], [-1, -1]],), "two"), (([[0, 0], [1, 1], [100, 100], [101, 101]],), "two-villages"), (([[0, 0], [5, 0], [-5, 0], [0, 5], [0, -5]],), "star"), (([[-1000000, -1000000], [1000000, 1000000]],), "boundary"), (([[3, 0], [1, 0], [2, 0], [0, 0]],), "line")]
def gen(rng):
    n = rng.randint(1, 7)
    spots = [[x, y] for x in range(-4, 5) for y in range(-4, 5)]
    return (rng.sample(spots, n),)
def big(rng, n):
    return ([[rng.randint(-10**6, 10**6), rng.randint(-10**6, 10**6)] for _ in range(n)],)
sizes = [80, 200, 500]
```
