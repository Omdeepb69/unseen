---
id: dag-paths
claim: Without cycles, each vertex can be answered once, after everything that leads into it.
minutes: 20
---
## say: When is the house finished?
Digging takes 3 days. The foundation takes 5 and needs digging. Pipes take 2 and also need digging. Walls take 4 and need both foundation and pipes. Any number of teams can work at once. How soon can the walls be done?

The walls start when the **last** of their needs is done. Adding all durations gives 14, which ignores that teams work side by side. You need the longest chain of tasks that wait for each other.

## predict: By hand first
Digging ends on day 3. What does this print for the end of the walls?

```python
dig = 3
foundation = dig + 5
pipes = dig + 2
walls = max(foundation, pipes) + 4
print(walls)
```

- ( ) 14 :: That is everything in sequence. Pipes run at the same time as the foundation.
- (x) 12 :: Digging 3, foundation 5, walls 4. The pipes are ready early and do not matter.
- ( ) 9 :: That goes through the pipes: 3 + 2 + 4. The walls cannot start while the foundation is unfinished.

## say: Who must be answered first
`walls` could be computed because `foundation` and `pipes` were already known. In general:

end(v) = duration(v) + the largest end(u) over all u with an edge u → v

This is a recurrence, like the ones in [[dp-recognise]]. The order in which to fill it in is the order in which every u comes before v. That is a topological order from [[topological]].

So: sort the graph topologically, then go through it once.

## key: Every edge once, at the right moment
In topological order, all edges **into** v come from vertices that are already final. So when v is processed its value is final too, and each edge is used exactly once.

That gives O(n + m). It works for shortest and for longest paths, and for negative weights, because the order depends on the arrows and not on the numbers.

## watch: Push the value forward
Instead of asking backwards for the predecessors, each settled vertex offers its value to its successors. Watch `best`.

```python
graph = {"dig": ["found", "pipes"], "found": ["walls"],
         "pipes": ["walls"], "walls": []}
days = {"dig": 3, "found": 5, "pipes": 2, "walls": 4}
order = ["dig", "pipes", "found", "walls"]

start = {v: 0 for v in graph}
for v in order:
    end = start[v] + days[v]
    for w in graph[v]:
        start[w] = max(start[w], end)   # wait for the last
print(start["walls"] + days["walls"])
```

## quiz: Another valid order
`order` could also be dig, found, pipes, walls. Does the result change?

- ( ) Yes, the last offer to walls would come from pipes :: The last offer does not win. `max` keeps the largest, whatever the order.
- (x) No, any topological order gives the same values :: What matters is that every offer to a vertex arrives before the vertex is processed.
- ( ) No, because all orders of the tasks give the same values :: Try walls first: it would be read before anybody made an offer. Only topological orders are safe.

## order: Shortest route in a DAG
The vertices are numbered so that 0, 1, 2, 3 is already a topological order. Compute the distances from 0.

```python
graph = [[(1, 5), (2, 2)], [(3, 1)], [(1, -1), (3, 9)], []]
order = [0, 2, 1, 3]
dist = [float("inf")] * 4
dist[0] = 0
for v in order:
    for w, cost in graph[v]:
        dist[w] = min(dist[w], dist[v] + cost)
print(dist)
```

```distract
order = [0, 1, 2, 3]
        dist[w] = dist[v] + cost
```

## quiz: Why one pass is enough
The graph above has a cost of -1. For general graphs, negative costs cause a lot of trouble. Why not here?

- ( ) Because the negative edge is small :: Its size does not matter. An edge of -1,000 would be handled the same way.
- ( ) Because `inf` absorbs negative numbers :: `inf` only marks vertices that have not been reached yet.
- (x) Because no edge can lead back to a processed vertex :: In a topological order, a cheaper offer can never arrive late. The danger with negative costs is exactly a late improvement.

## say: Longest paths and the edge of validity
Finding the longest path was a matter of writing `max` instead of `min`. Do not take this for granted.

In a graph **with** cycles, "longest" is troublesome. Walking round a cycle of positive length for ever makes the length unlimited. If you forbid repeated vertices, no fast method is known: the best value at v depends on which vertices were used on the way.

In a DAG no path can repeat a vertex anyway. That is why the simple recurrence is enough. Always check for cycles before using it.

## fix: Counting routes
Return the number of different routes from vertex 0 to vertex n − 1 in a DAG. `order` is a topological order. The result is too small as soon as two routes meet.

- hint: If 3 routes lead to u and 2 to w, and both point to v, how many lead to v?
- hint: Each offer is an additional set of routes, not a replacement.

```python
def routes(graph, order):
    ways = [0] * len(graph)
    ways[0] = 1
    for v in order:
        for w in graph[v]:
            ways[w] = max(ways[w], ways[v])
    return ways[-1]
```

```tests
entry = "routes"
cases = [(([[1, 2], [3], [3], []], [0, 1, 2, 3]), 2), (([[1], [2], []], [0, 1, 2]), 1, "a chain"), (([[], [2], []], [0, 1, 2]), 0, "not reachable"), (([[1, 2, 3], [3], [1, 3], []], [0, 2, 1, 3]), 4)]
```

```solution
def routes(graph, order):
    ways = [0] * len(graph)
    ways[0] = 1
    for v in order:
        for w in graph[v]:
            ways[w] += ways[v]
    return ways[-1]
```

## say: The same thing without sorting
You can also write the backward question as a function and cache it:

```python
@cache
def finish(v):
    waits = (finish(u) for u in needs[v])
    return days[v] + max(waits, default=0)
```

This is DFS in disguise: `finish(u)` completes before `finish(v)`, so the topological order appears by itself. It is short, and fine for a few hundred vertices. A chain of several thousand tasks exceeds the recursion limit, and a cycle ends in a `RecursionError` instead of a clear message.

Every table in dynamic programming has this shape: states are vertices, dependencies are edges, and a fill order is a topological order.

## lab: graph
Build the house example and choose Topological. Before each vertex is placed, say its end time out loud. Which task could take 3 days longer without delaying the walls?

## write: Earliest finish
`days[v]` is the duration of task v. A pair `(a, b)` means a must be finished before b starts. There is no cycle. Return the earliest day on which all tasks are done.

- hint: Merge the two steps: when a vertex is settled in Kahn's algorithm, all offers to it have arrived.
- hint: Keep `start[v]`, the latest end among its needs. When you settle v, its end is `start[v] + days[v]`.
- hint: The answer is the largest end over all tasks, not the end of the last one settled.

```python
from collections import deque

def earliest_finish(days, pairs):
    pass
```

```tests
entry = "earliest_finish"
cases = [(([3, 5, 2, 4], [(0, 1), (0, 2), (1, 3), (2, 3)]), 12), (([4, 9, 1], []), 9, "all independent"), (([], []), 0, "no tasks"), (([5, 1, 1], [(1, 2)]), 5, "the longest task stands alone"), (([1, 2, 3], [(2, 1), (1, 0)]), 6, "numbered backwards")]
def big(rng, n): return ([rng.randint(1, 9) for _ in range(n)], [(v - 1, v) for v in range(1, n)] + [(rng.randrange(v), v) for v in range(1, n)])
sizes = [3000, 10000, 30000]
```

```solution
from collections import deque

def earliest_finish(days, pairs):
    n = len(days)
    graph = [[] for _ in range(n)]
    waiting = [0] * n
    for a, b in pairs:
        graph[a].append(b)
        waiting[b] += 1
    start = [0] * n
    ready = deque(v for v in range(n) if waiting[v] == 0)
    finish = 0
    while ready:
        v = ready.popleft()
        end = start[v] + days[v]
        finish = max(finish, end)
        for w in graph[v]:
            start[w] = max(start[w], end)
            waiting[w] -= 1
            if waiting[w] == 0:
                ready.append(w)
    return finish
```

## recall: Why is one pass in topological order enough for shortest paths in a DAG?
Every edge into v comes from an earlier vertex. When v is processed, all offers have arrived, so its distance is final.

## recall: Why are negative weights harmless in a DAG?
The processing order comes from the arrows, not from the costs. No edge leads back to a processed vertex, so no late improvement can happen.

## recall: Why does the longest-path recurrence fail in a graph with cycles?
A vertex's value could depend on itself. With repetition the length is unlimited, and without repetition the best value depends on which vertices were already used.

## recall: How are DP tables and DAGs related?
States are vertices and "needs the value of" is an edge. A valid fill order is a topological order of that graph.
