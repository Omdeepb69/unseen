---
id: quiet-depot
title: The quietest depot
level: 3
concepts: [floyd-warshall, dijkstra]
lookalikes: [bfs, mst, components]
tier: interview
minutes: 25
signature: def quietest_depot(n: int, roads: list[list[int]], limit: int) -> int:
tell: Distances between all pairs are needed, and n is at most 100.
transfer: false
related: [siren-relay, cable-the-cabins]
---
# Statement
A company has n depots, numbered 0 to n − 1. Roads `[a, b, km]` can be used in both directions. Two depots disturb each other if the shortest way between them is at most `limit` kilometres long.

Return the depot that has the fewest others within `limit`. If several share the lowest number, return the one with the smallest number.

# Constraints
- 1 ≤ n ≤ 100
- 0 ≤ len(roads) ≤ n × (n − 1) / 2
- 1 ≤ km ≤ 10,000
- 0 ≤ limit ≤ 1,000,000
- No pair of depots is listed twice

# Hints
1. Which distances do you need to know for one depot? And for the comparison of all depots?
2. A direct road of 9 km may be longer than a detour of 2 + 3 km. So the list of roads is not yet the table of distances.
3. n is at most 100. How many steps are n³? What does that suggest?
4. Open the depots one by one as stopovers. For each pair, check whether the way over the new stopover is shorter. Then count per row.

# Coach
## What does n ≤ 100 suggest?
- ( ) O(2ⁿ) is intended :: 2¹⁰⁰ has 31 digits. That fits n up to about 20.
- (x) O(n³) is affordable :: 1,000,000 simple steps, under a second in Python. That fits a table of all pairs.
- ( ) The answer must be found in O(n) :: Small limits allow more work per element, not less.

## Is it enough to count the roads of at most `limit` km at each depot?
- ( ) Yes, longer roads cannot help :: Several short roads in a row may stay within the limit and lead further than one road.
- (x) No, routes over several roads count too :: Two roads of 2 km reach a depot 4 km away, which counts when the limit is 4.
- ( ) Yes, if the roads are sorted first :: Sorting changes nothing about which depots can be reached.

## Depots 2 and 5 both have 3 neighbours within the limit, the lowest number. What is returned?
- (x) 2 :: The rule for ties asks for the smallest number. Going from 0 upwards with a strict `<` keeps the first one.
- ( ) 5 :: That is what `<=` in the comparison would give: the last one wins.
- ( ) Either one :: The statement fixes the tie. Reading this rule carefully is part of the task.

# Brute
time: O(n² × m) for m roads
space: O(n)
For every depot, go through all roads again and again until no distance improves. Then count.

```python
def quietest_depot(n, roads, limit):
    best = None
    for start in range(n):
        dist = [float("inf")] * n
        dist[start] = 0
        changed = True
        while changed:
            changed = False
            for a, b, km in roads:
                if dist[a] + km < dist[b]:
                    dist[b] = dist[a] + km
                    changed = True
                if dist[b] + km < dist[a]:
                    dist[a] = dist[b] + km
                    changed = True
        near = sum(d <= limit for d in dist)
        if best is None or near < best[0]:
            best = (near, start)
    return best[1]
```

# Optimal
time: O(n³)
space: O(n²)
Floyd-Warshall. `d[i][j]` starts with the direct road and is improved by one stopover after another. Each row is updated as a whole. Counting includes the depot itself, but this adds the same 1 to every depot.

```python
def quietest_depot(n, roads, limit):
    inf = float("inf")
    d = [[inf] * n for _ in range(n)]
    for v in range(n):
        d[v][v] = 0
    for a, b, km in roads:
        d[a][b] = d[b][a] = km
    for k in range(n):                   # a new stopover
        through = d[k]
        for i in range(n):
            x = d[i][k]
            if x < inf:
                d[i] = [min(old, x + y)
                        for old, y in zip(d[i], through)]
    near = [sum(x <= limit for x in row) for row in d]
    return near.index(min(near))
```

# Idiomatic
time: O(n × m log n)
space: O(n + m)
Dijkstra from every depot. The search ends as soon as the smallest distance exceeds the limit, so with a small limit it looks at only a few depots. On a sparse network this is faster than n³. `min` with a key returns the first of equal candidates.

```python
from heapq import heappush, heappop

def quietest_depot(n, roads, limit):
    graph = [[] for _ in range(n)]
    for a, b, km in roads:
        graph[a].append((b, km))
        graph[b].append((a, km))

    def near(start):
        settled = set()
        heap = [(0, start)]
        while heap:
            d, v = heappop(heap)
            if v in settled:
                continue
            settled.add(v)
            for w, km in graph[v]:
                if w not in settled and d + km <= limit:
                    heappush(heap, (d + km, w))
        return len(settled)

    return min(range(n), key=near)
```

# Correctness
**Invariant.** After round k, `d[i][j]` is the length of the shortest way from i to j whose stopovers all lie among 0 to k.

Before the first round, only direct roads are allowed, and these are in the table. When k is opened, a best way either avoids k and is already known, or it passes k once. Then it consists of a way from i to k and one from k to j, both with stopovers below k, and both are in the table. The new value is the smaller of the two possibilities.

After the last round all stopovers are allowed, so the table contains the true distances. Counting and the comparison follow the statement directly.

# Wrong turns
- Counting direct roads only.
- Resolving ties the wrong way round, with `<=` instead of `<`.
- Entering each road in one direction only. The table then describes one-way streets.

# Interview
- Why must the stopover be the outermost loop? => Round k needs `d[i][k]` and `d[k][j]` with all smaller stopovers. Inside, each pair would be decided too early.
- What if n is 10,000 and each depot has 3 roads? => n³ is impossible. Run Dijkstra from each depot with a stop at the limit.
- A new road is built. Must everything be recomputed? => No. For each pair, compare the old value with the way over the new road in both directions: O(n²).

# Edge cases
- One depot: 0.
- No roads: all are equally quiet, so 0.
- `limit` 0: nobody disturbs anybody, so 0.
- A detour that is shorter than the direct road.

# Bug
tag: wrong-order
The stopover loop is the innermost one. Each pair is finished once and for all before the distances it relies on are known. Ways with several stopovers are missed, and some depots appear too quiet.

```python
def quietest_depot(n, roads, limit):
    inf = float("inf")
    d = [[inf] * n for _ in range(n)]
    for v in range(n):
        d[v][v] = 0
    for a, b, km in roads:
        d[a][b] = d[b][a] = km
    for i in range(n):
        for j in range(n):
            for k in range(n):
                d[i][j] = min(d[i][j], d[i][k] + d[k][j])
    near = [sum(x <= limit for x in row) for row in d]
    return near.index(min(near))
```

# Tests
```tests
entry = "quietest_depot"
examples = [
    ((4, [[0, 1, 3], [1, 2, 1], [2, 3, 1], [1, 3, 4]], 4), 0, "0 reaches 1 and 2 (3 and 4 km), and 3 only in 5 km. The others reach at least as many."),
    ((3, [[0, 1, 2], [1, 2, 2], [0, 2, 9]], 4), 0, "0 and 2 are 4 km apart over 1, so all three have two others"),
    ((3, [[0, 1, 5]], 10), 2, "depot 2 has no road"),
]
edges = [((1, [], 0), "single"), ((3, [], 100), "no-roads"), ((3, [[0, 1, 1], [1, 2, 1]], 0), "zero-limit"), ((5, [[0, 4, 1], [4, 3, 1], [3, 2, 1], [2, 1, 1]], 4), "chain"), ((4, [[0, 1, 1], [0, 2, 1], [0, 3, 1]], 1), "star"), ((5, [[2, 1, 1], [4, 3, 3], [4, 2, 1], [4, 0, 1]], 8), "several-stopovers")]
def gen(rng):
    n = rng.randint(1, 7)
    pairs = [(a, b) for a in range(n) for b in range(a)]
    rng.shuffle(pairs)
    return (n, [[a, b, rng.randint(1, 6)] for a, b in pairs[:rng.randint(0, 9)]], rng.randint(0, 12))
def big(rng, n):
    rest = [[a, b, rng.randint(2000, 9000)] for a in range(n) for b in range(a - 1)]
    return (n, [[v, v + 1, 1] for v in range(n - 2, -1, -1)] + rest, n // 2)
sizes = [30, 60, 100]
```
