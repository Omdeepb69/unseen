---
id: trail-steps
title: Steps along the trail
level: 5
concepts: [lca, euler-tour]
lookalikes: [bfs, dijkstra, union-find]
tier: contest
minutes: 45
signature: def positions(parent: list[int], walks: list[tuple[int, int, int]]) -> list[int]:
tell: Many questions about routes between two nodes of one fixed, possibly very deep, tree.
transfer: true
related: [branch-budgets]
---
# Statement
A network of mountain trails connects huts without any loops. Hut 0 is in the valley, and `parent[v]` is the next hut from `v` on the way down to the valley. The valley itself has `parent[0] = -1`.

A hiker walks from hut `a` to hut `b` by the direct route and never turns back. Each walk is a triple `(a, b, k)`. Return, for each walk, the hut the hiker reaches after exactly `k` sections. If the route has fewer than `k` sections, return −1 for this walk.

# Constraints
- 1 ≤ len(parent) ≤ 100,000
- 0 ≤ parent[v] < len(parent) for v > 0. Parents may have a larger number than their children.
- 0 ≤ len(walks) ≤ 100,000
- 0 ≤ k ≤ 200,000
- The tree can be a single long chain.

# Hints
1. Draw a route from a to b. It first goes down towards the valley and then up again. Where does it turn?
2. Call the turning point t. With the depths of a, b and t you know the length of the route. On which side is the hiker after k sections?
3. In both cases the answer is some ancestor: "k steps from a towards the valley", or "so many steps from b towards the valley".
4. Store the ancestors 1, 2, 4, 8, ... steps away for each hut. Any number of steps is then a few jumps, and the turning point can be found with jumps too.

# Coach
## Where does the route from a to b turn?
- ( ) Always in the valley :: Only if a and b are on different branches starting at the valley.
- (x) At the lowest hut that lies below both on the way to the valley :: This is the lowest common ancestor, seen upside down here since the valley is the root.
- ( ) At whichever of a and b is closer to the valley :: Only if that hut lies on the other's way down.

## The turn t is at depth 3, a at depth 8, b at depth 10. How long is the route?
- (x) 12 sections :: 8 − 3 = 5 from a to t, and 10 − 3 = 7 from t to b.
- ( ) 18 sections :: That is the route through the valley: 8 + 10. The part from t to the valley is not walked.
- ( ) 2 sections :: That is the difference in depth, right only when a lies on b's way.

## The same route, k = 9. How do you find the hut?
- ( ) 9 steps from a towards the valley :: After 5 steps the route turns.
- ( ) 4 steps from t towards b, choosing a branch at each fork :: You do not know which branch leads to b without looking from b.
- (x) 12 − 9 = 3 steps from b towards the valley :: Coming from b there is only one way. Each hut has one parent.

# Brute
time: O(n) per walk
space: O(n)
Write down the way from a to the valley and the way from b. Remove the common end, and join both parts to the full route.

```python
def positions(parent, walks):
    out = []
    for a, b, k in walks:
        down = [a]
        while parent[down[-1]] != -1:
            down.append(parent[down[-1]])
        up = [b]
        while parent[up[-1]] != -1:
            up.append(parent[up[-1]])
        turn = None
        while down and up and down[-1] == up[-1]:
            turn = down.pop()
            up.pop()
        route = down + [turn] + up[::-1]
        out.append(route[k] if k < len(route) else -1)
    return out
```

# Optimal
time: O((n + q) log n)
space: O(n log n)
Compute the depths with a walk from the valley, without recursion. Build the jump table by doubling. For each walk find the turning point, then answer with a k-th ancestor from a or from b.

```python
def positions(parent, walks):
    n = len(parent)
    kids = [[] for _ in range(n)]
    for v in range(1, n):
        kids[parent[v]].append(v)
    depth, stack = [0] * n, [0]
    while stack:
        u = stack.pop()
        for v in kids[u]:
            depth[v] = depth[u] + 1
            stack.append(v)

    up = [[0] + parent[1:]]              # the valley leads to itself
    while 2 ** len(up) <= max(depth):
        prev = up[-1]
        up.append([prev[p] for p in prev])

    def ancestor(v, steps):
        for row in up:
            if not steps:
                break
            if steps & 1:
                v = row[v]
            steps >>= 1
        return v

    def turning_point(a, b):
        if depth[a] < depth[b]:
            a, b = b, a
        a = ancestor(a, depth[a] - depth[b])
        if a == b:
            return a
        for row in reversed(up):
            if row[a] != row[b]:         # still too deep
                a, b = row[a], row[b]
        return up[0][a]

    out = []
    for a, b, k in walks:
        t = turning_point(a, b)
        first = depth[a] - depth[t]
        length = first + depth[b] - depth[t]
        if k > length:
            out.append(-1)
        elif k <= first:
            out.append(ancestor(a, k))
        else:
            out.append(ancestor(b, length - k))
    return out
```

# Correctness
**Route.** Between two nodes of a tree there is exactly one route without repetition. Both ways to the valley meet for the first time in t, so the route is a → t → b with depth[a] − depth[t] and depth[b] − depth[t] sections.

**Position.** For k up to the length of the first part, the hiker is on the way from a to the valley, so at the k-th ancestor of a. Otherwise length − k sections are missing to b, and the hut is that ancestor of b.

**Turning point.** After levelling, a jump is taken only if the two nodes stay different, so they never reach or pass t. If they started d levels above t's depth, the jumps in falling powers of two add up to exactly d − 1. So both end right above t, and their parent is t.

# Wrong turns
- Running a breadth-first search per walk. That is O(n) each: 10,000,000,000 steps for the largest input.
- Assuming that parents have smaller numbers. Then depths computed in the order of the numbers are wrong.
- Computing depths recursively. A chain of 100,000 huts exceeds Python's recursion limit.
- Jumping when both land on the same node. That node may lie beyond the turning point.

# Interview
- What if only the distance is asked? => depth[a] + depth[b] − 2 · depth[t]. No k-th ancestor is needed.
- What if sections have lengths and the hiker has walked x kilometres? => Store the distance to the valley per hut. Then use the jump table to climb as long as the walked distance stays below x.
- What if there is only one walk? => Climb hut by hut: O(n) without a table.

# Edge cases
- k = 0: the answer is a.
- a = b: the route has no sections.
- a lies on b's way down, or the other way round.
- The tree is a chain, and the walk covers all of it.

# Bug
tag: wrong-order
On the way up from the turning point, the remaining steps are taken from b as k − first instead of length − k. This is right only when the hiker is exactly in the middle of the second part.

```python
def positions(parent, walks):
    n = len(parent)
    def way(v):
        w = [v]
        while parent[w[-1]] != -1:
            w.append(parent[w[-1]])
        return w
    out = []
    for a, b, k in walks:
        down, up = way(a), way(b)
        below = set(up)
        first = next(i for i, v in enumerate(down) if v in below)
        length = first + up.index(down[first])
        if k > length:
            out.append(-1)
        elif k <= first:
            out.append(down[k])
        else:
            out.append(up[k - first])
    return out
```

# Tests
```tests
entry = "positions"
examples = [
    (([-1, 0, 0, 1, 1, 3], [(5, 4, 2), (5, 4, 3), (5, 2, 9)]), [1, 4, -1], "5, 3, 1, 4 is the first route. The last route has only 4 sections."),
    (([-1, 0, 1, 2], [(0, 3, 1), (3, 0, 1), (2, 2, 0)]), [1, 2, 2], "one chain, walked in both directions"),
]
edges = [(([-1], [(0, 0, 0), (0, 0, 1)]), "single"), (([-1, 0], []), "empty"), (([-1, 2, 0], [(1, 0, 2), (0, 1, 1)]), "parent has a larger number"), (([-1, 0, 0, 0], [(1, 2, 1), (1, 2, 2), (3, 1, 3)]), "star")]
def gen(rng):
    n = rng.randint(1, 9)
    names = [0] + rng.sample(range(1, n), n - 1)
    parent = [-1] * n
    for i in range(1, n):
        parent[names[i]] = names[rng.randrange(i)]
    return (parent, [(rng.randrange(n), rng.randrange(n), rng.randint(0, n)) for _ in range(rng.randint(0, 5))])
def big(rng, n):
    parent = [-1] + [max(0, i - rng.randint(1, 3)) for i in range(1, n)]
    return (parent, [(rng.randrange(n // 2, n), rng.randrange(n // 2, n), rng.randint(0, n // 4)) for _ in range(n // 2)])
sizes = [1000, 4000, 12000]
```
