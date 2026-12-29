---
id: no-shared-village
title: Couriers who never meet
level: 5
concepts: [max-flow, graph-modelling]
lookalikes: [bfs, bridges, backtracking]
tier: cs
minutes: 50
signature: def separate_routes(n: int, roads: list[list[int]], start: int, goal: int) -> int:
tell: "As many routes as possible that share nothing" is a flow with capacity 1, and a limit on vertices means splitting them.
transfer: false
related: [volunteer-shifts, fragile-cables]
---
# Statement
Several couriers carry copies of the same secret letter from village `start` to village `goal`. If two of them pass through the same village, one spy can intercept both. So no two routes may share a village, apart from `start` and `goal`. For the same reason, no two couriers may use the same road.

The villages are numbered 0 to n − 1, and roads `[a, b]` can be used in both directions. Return the largest possible number of couriers.

# Constraints
- 2 ≤ n ≤ 1,000
- 0 ≤ len(roads) ≤ 4,000
- `start` and `goal` are different
- No pair of villages is joined by two roads

# Hints
1. Suppose only roads had to be separate and villages could be shared. Which known quantity would that be?
2. You find one route and block its villages. Then you find no second one. Is 1 the answer for certain?
3. A maximum flow repairs unlucky first routes with backward edges. But capacities belong to edges, and here villages are limited.
4. Replace each village by an entrance and an exit, joined by an edge with capacity 1. Roads lead from exits to entrances. Then compute the maximum flow.

# Coach
## You block the villages of a shortest route and search again. Why can this give too few?
- (x) It may block two other routes at once :: Two longer routes could each use one part of it. Without undoing, the first choice blocks both.
- ( ) Shortest routes use the most villages :: They use the fewest. That still does not protect against an unlucky choice.
- ( ) Blocked villages can never be used :: That is true of this method, and it is the symptom. The question is why it does harm.

## How do you express "at most one courier per village" in a flow network?
- ( ) Capacity 1 on each road :: Two couriers may then come by different roads, meet in the village and leave by different roads.
- ( ) Remove a village after its first use :: That is the method without undoing, which can get stuck.
- (x) Split it, with an inner edge of capacity 1 :: Everything passing through the village must use the inner edge.

## How many searches are needed at most?
- ( ) One per village :: Each successful search adds one courier. Their number is limited more tightly.
- (x) One more than the number of couriers :: Each search adds one courier, and the last one fails. Couriers leave by different roads, so there are at most as many as roads at `start`.
- ( ) 2ⁿ, one per set of villages :: That is what trying all blockades would cost. The flow avoids it.

# Brute
time: O(2ⁿ × (n + m))
space: O(n + m)
Think from the spy's side. A direct road between start and goal can always be used by one courier, so count it and remove it. Then find the smallest set of villages whose guarding cuts all other routes. By Menger's theorem this is the largest number of separate routes. All sets are tried, small ones first.

```python
from itertools import combinations

def separate_routes(n, roads, start, goal):
    graph = [set() for _ in range(n)]
    for a, b in roads:
        graph[a].add(b)
        graph[b].add(a)
    direct = goal in graph[start]
    graph[start].discard(goal)
    graph[goal].discard(start)

    def cut(guarded):
        seen = {start} | set(guarded)
        stack = [start]
        while stack:
            for w in graph[stack.pop()]:
                if w == goal:
                    return False
                if w not in seen:
                    seen.add(w)
                    stack.append(w)
        return True

    others = [v for v in range(n) if v not in (start, goal)]
    for size in range(len(others) + 1):
        if any(cut(c) for c in combinations(others, size)):
            return size + direct
```

# Optimal
time: O(F × (n + m)) for F couriers
space: O(n + m)
Village v becomes the entrance 2v and the exit 2v + 1. The inner edge and all roads have capacity 1. The flow runs from the exit of `start` to the entrance of `goal`. Each BFS finds one more courier, possibly redirecting earlier ones over backward edges.

```python
from collections import deque

def separate_routes(n, roads, start, goal):
    cap = [{} for _ in range(2 * n)]

    def edge(u, v):
        cap[u][v] = 1
        cap[v].setdefault(u, 0)

    for v in range(n):
        edge(2 * v, 2 * v + 1)           # through the village
    for a, b in roads:
        edge(2 * a + 1, 2 * b)
        edge(2 * b + 1, 2 * a)
    source, sink = 2 * start + 1, 2 * goal
    couriers = 0
    while True:
        parent = {source: None}
        queue = deque([source])
        while queue and sink not in parent:
            u = queue.popleft()
            for v, free in cap[u].items():
                if free and v not in parent:
                    parent[v] = u
                    queue.append(v)
        if sink not in parent:
            return couriers
        v = sink
        while v != source:               # send one, allow undo
            u = parent[v]
            cap[u][v] -= 1
            cap[v][u] += 1
            v = u
        couriers += 1
```

# Idiomatic
time: O(F × (n + m))
space: O(n + m)
With capacity 1 everywhere, the residual graph is only a graph whose edges change direction. Store the successors as sets. Sending a courier along a path means turning every edge of the path around.

```python
def separate_routes(n, roads, start, goal):
    to = {(v, side): set() for v in range(n) for side in "io"}
    for v in range(n):
        to[v, "i"].add((v, "o"))
    for a, b in roads:
        to[a, "o"].add((b, "i"))
        to[b, "o"].add((a, "i"))
    source, sink = (start, "o"), (goal, "i")
    couriers = 0
    while True:
        parent, stack = {source: None}, [source]
        while stack and sink not in parent:
            u = stack.pop()
            for v in to[u] - parent.keys():
                parent[v] = u
                stack.append(v)
        if sink not in parent:
            return couriers
        v = sink
        while (u := parent[v]) is not None:
            to[u].remove(v)              # turn the edge around
            to[v].add(u)
            v = u
        couriers += 1
```

# Correctness
**Routes and flows correspond.** A set of separate routes gives a flow: one unit along each route. Each inner edge and each road carries at most one unit. Conversely, a whole-number flow of value F splits into F paths from the source to the sink, and since every inner edge has capacity 1, no two of them share a village.

If a road is used in both directions by two couriers, both would have to pass both of its villages, which the inner edges forbid.

**The flow is maximal.** When the search fails, the vertices it reached form one side of a cut. Every edge leaving this side is full and every edge entering it is empty, so the flow equals the capacity of the cut. No flow can be larger than any cut.

# Wrong turns
- Finding a route, blocking its villages and repeating. The test case "undo" has two separate routes, but the shortest route blocks both.
- Capacity 1 on the roads only. In a cross-shaped network all routes would then be allowed to pass the centre.
- Splitting `start` and `goal` as well and beginning at the entrance of `start`. The inner edge would limit the result to 1.

# Interview
- Which villages should the spies guard to intercept every letter? => Give the roads unlimited capacity, so that only the inner edges limit the flow. After the last search, take all villages whose entrance was reached but whose exit was not. If there is no direct road, these are a smallest set.
- What if a village may be used by up to 3 couriers? => Give its inner edge capacity 3.
- How do you return the routes? => From `start`, follow the edges with flow. Each inner edge is used at most once, so the routes are unambiguous.

# Edge cases
- No connection: 0.
- Only a direct road: 1.
- A direct road and further routes: it counts as one route.
- A village that all routes have to pass.

# Bug
tag: missing-undo
Each route found blocks its villages for good. There is no way to take back a choice. If the shortest route runs through the middle of two others, the result is 1 instead of 2.

```python
from collections import deque

def separate_routes(n, roads, start, goal):
    graph = [set() for _ in range(n)]
    for a, b in roads:
        graph[a].add(b)
        graph[b].add(a)
    blocked = set()
    couriers = 0
    while True:
        parent = {start: None}
        queue = deque([start])
        while queue and goal not in parent:
            u = queue.popleft()
            for v in graph[u]:
                if v not in parent and v not in blocked:
                    parent[v] = u
                    queue.append(v)
        if goal not in parent:
            return couriers
        couriers += 1
        v = parent[goal]
        if v == start:
            graph[start].discard(goal)
        while v != start:
            blocked.add(v)
            v = parent[v]
```

# Tests
```tests
entry = "separate_routes"
examples = [
    ((5, [[0, 1], [0, 2], [1, 3], [2, 3], [3, 4]], 0, 4), 1, "both ways meet in village 3"),
    ((4, [[0, 1], [0, 2], [1, 3], [2, 3], [1, 2]], 0, 3), 2, "0, 1, 3 and 0, 2, 3"),
    ((4, [[0, 3], [0, 1], [1, 2], [2, 3]], 0, 3), 2, "the direct road and the way over 1 and 2"),
]
edges = [((2, [], 0, 1), "no-roads"), ((2, [[1, 0]], 0, 1), "direct"), ((8, [[0, 1], [1, 2], [2, 7], [1, 3], [3, 4], [4, 7], [0, 5], [5, 6], [6, 2]], 0, 7), "undo"), ((5, [[0, 1], [1, 2], [2, 0], [3, 4]], 0, 4), "cut-off"), ((6, [[0, 1], [0, 2], [0, 3], [1, 4], [2, 4], [3, 4], [4, 5]], 0, 5), "one-village-for-all"), ((5, [[3, 0], [3, 1], [3, 2], [0, 4], [1, 4], [2, 4]], 3, 4), "three")]
def gen(rng):
    n = rng.randint(2, 7)
    pairs = [[a, b] for a in range(n) for b in range(n) if a < b]
    rng.shuffle(pairs)
    s, t = rng.sample(range(n), 2)
    return (n, pairs[:rng.randint(0, 11)], s, t)
def big(rng, n):
    seen = {tuple(sorted(rng.sample(range(n), 2))) for _ in range(4 * n)}
    seen |= {(0, v) for v in range(1, 13)} | {(v, n - 1) for v in range(n - 13, n - 1)}
    return (n, [list(p) for p in sorted(seen)], 0, n - 1)
sizes = [40, 200, 800]
```
