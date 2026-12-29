---
id: bridges
claim: An edge is indispensable exactly when nothing below it can climb back above it.
minutes: 24
---
## say: The cable nobody may cut
A network of computers is joined by cables. Some cables matter more than others: cut one, and the network falls into two pieces. Which cables are these?

The direct method removes each cable, walks the network and checks whether it is still connected. That is m walks of O(n + m). With 10,000 computers and 20,000 cables, about 600,000,000 steps.

Each walk rediscovers nearly the same thing. Can a single walk judge every cable?

## predict: The brute force
What does this print?

```python
cables = [(0, 1), (1, 2), (2, 0), (2, 3)]

def pieces(edges):
    label = list(range(4))
    for _ in range(4):
        for a, b in edges:
            label[a] = label[b] = min(label[a], label[b])
    return len(set(label))

for c in cables:
    if pieces([e for e in cables if e != c]) > 1:
        print(c, end=" ")
```

- (x) (2, 3) :: Without it, 3 is alone. Every other cable lies on the circle 0, 1, 2, which offers a detour.
- ( ) (2, 0) (2, 3) :: Without (2, 0) the route 2, 1, 0 still exists.
- ( ) (0, 1) (1, 2) (2, 0) (2, 3) :: That would be right for a tree, where every edge is indispensable. Here a circle gives alternatives.

## say: A detour is a circle
A cable whose loss splits the network is a **bridge**. If a cable a-b is not a bridge, there is another way from a to b. That way together with the cable forms a circle.

So: **an edge is a bridge exactly when it lies on no cycle.**

Now walk with [[dfs]]. The edges you walk along form a tree. Every other edge of an undirected graph joins a vertex to one of its **ancestors** in this tree. It can never join two separate branches: the first branch would have walked along it.

## quiz: Which edges can be bridges?
DFS has divided the edges into walked ones (the tree) and the others (which lead back to an ancestor). Where can bridges be?

- ( ) Among the edges that lead back :: Such an edge closes a circle with the tree route between its ends. It can always be spared.
- (x) Only among the walked edges :: That limits the search to n − 1 candidates. The remaining question is whether an edge leading back spans over a candidate.
- ( ) In both kinds :: The edges leading back are all on a cycle, so none is a bridge.

## say: How high can you climb?
Give every vertex a number when it is entered: its **time**. Smaller numbers are higher up on the current path.

For each vertex v, compute `low[v]`: the smallest time that v's subtree can touch using at most one edge that leads back.

- Start with v's own time.
- An edge to a seen vertex w that is not the parent: `low[v] = min(low[v], time[w])`.
- After returning from a child w: `low[v] = min(low[v], low[w])`.

The last line is possible because at the moment of leaving w, everything below it is settled.

## key: The test
Let DFS walk from v down to w. That edge is a bridge exactly when

`low[w] > time[v]`

In words: nothing below the edge has a way to v or higher that avoids it. If `low[w] ≤ time[v]`, an edge leads back over it, and they lie on a common cycle.

## watch: Times and lows
Watch `low` shrink when the edge from 2 back to 0 is found, and how the value is handed up.

```python
graph = {0: [1, 2], 1: [0, 2], 2: [1, 0, 3], 3: [2]}
time, low, bridges = {}, {}, []

def visit(v, parent):
    time[v] = low[v] = len(time)
    for w in graph[v]:
        if w == parent:
            continue
        if w in time:
            low[v] = min(low[v], time[w])
        else:
            visit(w, v)
            low[v] = min(low[v], low[w])
            if low[w] > time[v]:
                bridges.append((v, w))

visit(0, None)
print(bridges, low)
```

## quiz: Why skip the parent?
You delete the check `if w == parent: continue`. What does the function report?

- ( ) Every edge as a bridge :: The opposite. More edges leading back means lower values, and so fewer bridges.
- (x) No bridge at all :: Every child sees its parent, takes its time, and `low[w] > time[v]` can never be true. The edge would count as its own detour.
- ( ) It recurses for ever :: The parent is already in `time`, so it is not visited again.

## say: Two cables side by side
If two cables join the same pair of computers, neither is a bridge. But "skip the parent" skips **both** of them and reports a bridge that does not exist.

The remedy is to skip the **edge** you came along, not the vertex. Give every edge a number, store `(neighbour, number)` in the lists, and compare numbers:

```python
for w, number in graph[v]:
    if number == came_by:
        continue
```

If the input promises that no pair occurs twice, skipping the parent is enough.

## order: The three rules
Assemble the visit function. The graph is a chain 0-1-2, where every edge is a bridge.

```python
graph = [[1], [0, 2], [1]]
time, low, found = {}, {}, []
def visit(v, parent):
    time[v] = low[v] = len(time)
    for w in graph[v]:
        if w in time and w != parent:
            low[v] = min(low[v], time[w])
        elif w not in time:
            visit(w, v)
            low[v] = min(low[v], low[w])
            if low[w] > time[v]:
                found.append((v, w))
visit(0, None)
print(found)
```

```distract
            if low[w] >= low[v]:
            low[v] = time[w]
```

## say: Critical computers
A vertex whose loss splits the network is an **articulation point**. The same numbers answer that, with two changes.

- v (not the starting vertex) is critical if some child w has `low[w] >= time[v]`. Equality counts now: a way back to v itself is useless when v is gone.
- The starting vertex has nothing above it, so the test always says yes. It is critical exactly when it has **two or more children** in the DFS tree.

The end of a bridge is an articulation point unless it is a leaf. But an articulation point need not touch a bridge: think of two circles that share one vertex.

## fix: Critical vertices
Return the sorted list of articulation points of a connected graph without repeated edges. It misses the centre of two circles that share a vertex. Repair it.

- hint: Two triangles share vertex 2. Which `low` do the children of 2 get?
- hint: If a child can climb to v but not higher, is it still connected when v is removed?
- hint: Compare with the test for bridges: one sign changes.

```python
def critical(graph):
    time, low, found = {}, {}, set()

    def visit(v, parent):
        time[v] = low[v] = len(time)
        children = 0
        for w in graph[v]:
            if w == parent:
                continue
            if w in time:
                low[v] = min(low[v], time[w])
            else:
                children += 1
                visit(w, v)
                low[v] = min(low[v], low[w])
                if parent is not None and low[w] > time[v]:
                    found.add(v)
        if parent is None and children > 1:
            found.add(v)

    visit(0, None)
    return sorted(found)
```

```tests
entry = "critical"
cases = [(([[1, 2], [0, 2], [0, 1, 3, 4], [2, 4], [2, 3]],), [2], "two triangles share a vertex"), (([[1], [0, 2], [1]],), [1], "a chain"), (([[1, 2], [0, 2], [0, 1]],), [], "a triangle"), (([[1, 2, 3], [0], [0], [0]],), [0], "the start is critical")]
```

```solution
def critical(graph):
    time, low, found = {}, {}, set()

    def visit(v, parent):
        time[v] = low[v] = len(time)
        children = 0
        for w in graph[v]:
            if w == parent:
                continue
            if w in time:
                low[v] = min(low[v], time[w])
            else:
                children += 1
                visit(w, v)
                low[v] = min(low[v], low[w])
                if parent is not None and low[w] >= time[v]:
                    found.add(v)
        if parent is None and children > 1:
            found.add(v)

    visit(0, None)
    return sorted(found)
```

## say: Without recursion
Long chains break the recursion limit. There is a neat way to separate the work into two loops.

First run an iterative DFS and note the **entry order** and each vertex's parent. Then go through the entry order **backwards**. Children come after their parents in that order, so backwards every child is finished before its parent needs it:

```python
for v in reversed(entered):
    for w in graph[v]:
        if parent[w] == v:
            low[v] = min(low[v], low[w])    # child
        elif w != parent[v]:
            low[v] = min(low[v], time[w])   # way back
```

The DFS must be a true one, with iterators on the stack. With a stack that marks vertices when pushing, edges between branches appear and the test is wrong.

## lab: graph
Draw two circles joined by one edge, and run DFS. For each walked edge, say whether something below it reaches higher. Then add a second connection between the circles.

## write: How many bridges?
Return the number of bridges. The graph may be in several pieces and may contain up to 30,000 vertices in one long chain, so avoid recursion. No pair of vertices is joined twice.

- hint: Run the iterator-stack DFS from every vertex that is still unseen, and record `parent`, `time` and the entry order.
- hint: Go backwards through the entry order to compute `low`.
- hint: A vertex v with a parent p ends a bridge when `low[v] > time[p]`.

```python
def count_bridges(n, edges):
    pass
```

```tests
entry = "count_bridges"
cases = [((4, [(0, 1), (1, 2), (2, 0), (2, 3)]), 1), ((4, [(0, 1), (2, 3)]), 2, "two pieces"), ((3, []), 0, "no edges"), ((4, [(0, 1), (1, 2), (2, 3), (3, 0)]), 0, "a circle"), ((6, [(0, 1), (1, 2), (2, 0), (2, 3), (3, 4), (4, 5), (5, 3)]), 1, "two circles joined")]
def big(rng, n): return (n, [(v, v + 1) for v in range(n - 1)] + [(v, v + 5) for v in range(0, n - 5, 11)])
sizes = [2000, 6000, 18000]
```

```solution
def count_bridges(n, edges):
    graph = [[] for _ in range(n)]
    for a, b in edges:
        graph[a].append(b)
        graph[b].append(a)
    time, parent, entered = [-1] * n, [-1] * n, []

    def enter(v, p):
        time[v], parent[v] = len(entered), p
        entered.append(v)

    for s in range(n):
        if time[s] != -1:
            continue
        enter(s, -1)
        stack = [(s, iter(graph[s]))]
        while stack:
            v, rest = stack[-1]
            for w in rest:
                if time[w] == -1:
                    enter(w, v)
                    stack.append((w, iter(graph[w])))
                    break
            else:
                stack.pop()

    low = time[:]
    for v in reversed(entered):
        for w in graph[v]:
            if parent[w] == v:
                low[v] = min(low[v], low[w])
            elif w != parent[v]:
                low[v] = min(low[v], time[w])
    return sum(parent[v] != -1 and low[v] > time[parent[v]]
               for v in range(n))
```

## recall: What does low[v] mean in the search for bridges?
The smallest entry time that v's subtree can touch using at most one edge that leads back. It says how high the subtree can climb without the edge above it.

## recall: Why can only edges walked by DFS be bridges?
Every other edge joins a vertex to one of its ancestors, so it closes a cycle with the tree route between them. An edge on a cycle can be spared.

## recall: Why is the test for bridges strict (>) and the one for articulation points not (>=)?
Without the edge, a way back to v itself still rescues the subtree. Without the vertex v, a way back to v is worthless, so equality already means separation.

## recall: What goes wrong with "skip the parent" when two edges join the same pair?
Both edges are skipped, and a bridge is reported although the second edge is a detour. Skip the edge number instead of the vertex.
