---
id: fragile-cables
title: Cables without a backup
level: 4
concepts: [bridges, dfs]
lookalikes: [mst, components, max-flow]
tier: cs
minutes: 40
signature: def fragile(n: int, cables: list[list[int]]) -> list[list[int]]:
tell: "Whose failure splits the network": an edge that lies on no cycle.
transfer: false
related: [cable-the-cabins, no-shared-village]
---
# Statement
A data centre has n servers, numbered 0 to n − 1, and cables `[a, b]` that work in both directions. All servers can reach each other. A cable is **fragile** if its failure would separate some servers from others.

Return all fragile cables as pairs `[a, b]` with a < b, sorted in increasing order.

# Constraints
- 1 ≤ n ≤ 20,000
- n − 1 ≤ len(cables) ≤ 40,000
- No pair is joined twice, and no cable leads from a server to itself

# Hints
1. When is the failure of a cable harmless? What must exist between its two ends?
2. So a cable is fragile exactly when it lies on no circle. How could one walk through the network notice circles?
3. In a depth-first walk, every cable you do not walk along leads back to an ancestor. Which walked cables does it protect?
4. Number the servers in the order of entry. For each one, compute the smallest number that its subtree reaches with one cable leading back. Compare that with the number of the server above.

# Coach
## Testing each cable by removing it costs m walks. What is that for the largest input?
- ( ) 40,000 steps :: That would be one step per cable. A test needs a complete walk.
- (x) About 2 billion steps :: 40,000 walks over 20,000 servers and 40,000 cables. Python needs many minutes for that.
- ( ) About 2 million steps :: One walk alone is about 100,000 steps, since each cable is seen from both ends.

## DFS walks from a down to b. What proves that the cable a-b is not fragile?
- (x) A cable from below leads to a or above :: Together with the walked cables it forms a circle through a-b.
- ( ) b has other neighbours :: These may all lie below b and have no connection to the rest.
- ( ) a has other neighbours :: That says nothing about b, which could still depend on this one cable.

## Why does the iterative version compute the low values in reverse entry order?
- ( ) To return the cables sorted :: The result is sorted separately at the end.
- (x) Each server's children come later in the entry order :: Going backwards, the values of all children are final when their parent needs them.
- ( ) Because low values can only shrink :: That is true in any order, but it does not make them complete in time.

# Brute
time: O(m × (n + m))
space: O(n + m)
Remove each cable in turn, and walk through the network from server 0. If not all servers are reached, the cable is fragile.

```python
def fragile(n, cables):
    graph = [[] for _ in range(n)]
    for a, b in cables:
        graph[a].append(b)
        graph[b].append(a)

    def splits(a, b):
        seen = {a}
        stack = [a]
        while stack:
            v = stack.pop()
            for w in graph[v]:
                if w not in seen and (v, w) != (a, b):
                    if w == b:
                        return False      # reached by a detour
                    seen.add(w)
                    stack.append(w)
        return True

    return sorted(sorted(c) for c in cables if splits(*c))
```

# Optimal
time: O(n + m), plus sorting the result
space: O(n + m)
One depth-first walk gives entry numbers and parents. Then, in reverse entry order, `low[v]` collects the smallest number that the subtree of v reaches: over children from their low value, over other cables directly. The cable from the parent p to v is fragile if `low[v] > time[p]`.

```python
def fragile(n, cables):
    graph = [[] for _ in range(n)]
    for a, b in cables:
        graph[a].append(b)
        graph[b].append(a)
    time, parent = [-1] * n, [-1] * n
    time[0], entered = 0, [0]
    stack = [(0, iter(graph[0]))]
    while stack:                          # 1. walk
        v, rest = stack[-1]
        for w in rest:
            if time[w] == -1:
                time[w], parent[w] = len(entered), v
                entered.append(w)
                stack.append((w, iter(graph[w])))
                break
        else:
            stack.pop()
    low = time[:]
    result = []
    for v in reversed(entered):           # 2. children first
        p = parent[v]
        for w in graph[v]:
            if parent[w] == v:
                low[v] = min(low[v], low[w])
            elif w != p:
                low[v] = min(low[v], time[w])
        if p != -1 and low[v] > time[p]:  # 3. no way around
            result.append([min(v, p), max(v, p)])
    return sorted(result)
```

# Idiomatic
time: O(n + m), plus sorting the result
space: O(n + m)
Count how many circles protect each walked cable, with a difference array on the tree. A cable from v back to an ancestor w protects all walked cables between them: add 1 at v and subtract 1 at w. Summing from the bottom up gives the count for the cable above each server. A count of 0 means fragile.

```python
def fragile(n, cables):
    graph = [[] for _ in range(n)]
    for a, b in cables:
        graph[a].append(b)
        graph[b].append(a)
    time, parent = {0: 0}, {0: None}
    stack = [(0, iter(graph[0]))]
    while stack:
        v, rest = stack[-1]
        w = next((w for w in rest if w not in time), None)
        if w is None:
            stack.pop()
        else:
            time[w], parent[w] = len(time), v
            stack.append((w, iter(graph[w])))
    cover = [0] * n
    for v in time:
        for w in graph[v]:
            if time[w] < time[v] and parent[v] != w:
                cover[v] += 1            # v leads back to w
                cover[w] -= 1
    result = []
    for v in reversed(time):             # dicts keep the order
        p = parent[v]
        if p is not None:
            if cover[v] == 0:
                result.append([min(v, p), max(v, p)])
            cover[p] += cover[v]
    return sorted(result)
```

# Correctness
In a depth-first walk of an undirected graph, every cable that is not walked joins a server with one of its ancestors. If it joined two separate branches, the branch entered first would have walked along it before being left.

**A cable that is not walked is never fragile**: the walked cables between its ends are a detour.

**A walked cable from p to v** separates the subtree of v from the rest if no other cable leaves this subtree. Any such cable leads to an ancestor of its lower end that lies outside the subtree, so to p or above, with a number of at most `time[p]`. `low[v]` is the smallest number that can be reached this way. So the cable is fragile exactly when `low[v] > time[p]`.

# Wrong turns
- Calling a cable fragile if one end has no other cable. A bridge can also join two large circles.
- Using a stack that marks servers when they are added. The result is not a depth-first tree, and cables between branches appear.
- Treating the cable to the parent as one that leads back. Then nothing is ever fragile.

# Interview
- What if two cables may join the same pair? => Give each cable a number and skip the one you came along, not the parent server. A doubled cable is never fragile.
- Which servers are fragile in the same sense? => A server v with a child w and `low[w] >= time[v]`. The starting server is a special case: it needs at least two children.
- How many cables must be added so that none is fragile? => Shrink the parts without fragile cables. A tree remains. If it has k leaves, ⌈k / 2⌉ cables are enough, for k ≥ 2.

# Edge cases
- One server and no cables: empty.
- A tree: every cable is fragile.
- A single circle: none is.
- Two circles joined by one cable.

# Bug
tag: off-by-one
The comparison uses `>=`. If the subtree of v leads back exactly to p, there is a circle through p, and the cable is protected. Equality counts for critical **servers**, not for cables.

```python
def fragile(n, cables):
    graph = [[] for _ in range(n)]
    for a, b in cables:
        graph[a].append(b)
        graph[b].append(a)
    time, low, result = {}, {}, []

    def visit(v, p):
        time[v] = low[v] = len(time)
        for w in graph[v]:
            if w == p:
                continue
            if w in time:
                low[v] = min(low[v], time[w])
            else:
                visit(w, v)
                low[v] = min(low[v], low[w])
                if low[w] >= time[v]:
                    result.append([min(v, w), max(v, w)])

    visit(0, None)
    return sorted(result)
```

# Tests
```tests
entry = "fragile"
examples = [
    ((4, [[0, 1], [1, 2], [2, 0], [2, 3]]), [[2, 3]], "0, 1 and 2 form a circle, 3 hangs on one cable"),
    ((4, [[0, 1], [1, 2], [2, 3], [3, 0]]), [], "one circle protects everything"),
    ((4, [[2, 1], [1, 0], [3, 1]]), [[0, 1], [1, 2], [1, 3]], "a star has no detours"),
]
edges = [((1, []), "single"), ((2, [[1, 0]]), "one-cable"), ((6, [[0, 1], [1, 2], [2, 0], [2, 3], [3, 4], [4, 5], [5, 3]]), "two-circles-joined"), ((5, [[0, 1], [1, 2], [2, 0], [2, 3], [3, 4], [4, 2]]), "circles-share-a-server"), ((5, [[0, 1], [1, 2], [2, 3], [3, 4]]), "chain")]
def gen(rng):
    n = rng.randint(1, 8)
    seen = {(rng.randrange(v), v) for v in range(1, n)}
    for _ in range(rng.randint(0, 4)):
        if n > 1:
            seen.add(tuple(sorted(rng.sample(range(n), 2))))
    pairs = [list(p) if rng.random() < 0.5 else [p[1], p[0]] for p in sorted(seen)]
    rng.shuffle(pairs)
    return (n, pairs)
def big(rng, n):
    seen = {(rng.randrange(max(0, v - 5), v), v) for v in range(1, n)}
    for _ in range(n // 6):
        a = rng.randrange(n - 20)
        seen.add((a, a + rng.randint(6, 19)))
    return (n, [list(p) for p in sorted(seen)])
sizes = [500, 1500, 4500]
```
