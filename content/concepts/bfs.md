---
id: bfs
claim: Explore in the order you discovered, and the first time you reach a vertex is the shortest way there.
minutes: 22
---
## say: How many handshakes away?
A message starts at Ana. Everyone who receives it passes it to all their friends one hour later. When does it reach Fay?

You could list every route from Ana to Fay and take the shortest. The number of routes can double with each step: a chain of 30 small diamonds has 2³⁰, over a billion.

But the message itself does not list routes. In hour 1 it reaches Ana's friends. In hour 2 it reaches *their* friends who have not heard it. Nobody needs to hear it twice.

## predict: Rings around the start
`near` holds the people reached in the latest hour. What does this print?

```python
graph = {"A": ["B", "C"], "B": ["A", "D"],
         "C": ["A", "D"], "D": ["B", "C", "E"],
         "E": ["D"]}
seen = {"A"}
near = ["A"]
while near:
    further = []
    for v in near:
        for w in graph[v]:
            if w not in seen:
                seen.add(w)
                further.append(w)
    print(len(further), end=" ")
    near = further
```

- ( ) 1 2 1 1 :: The loop prints `further`, not `near`, so the starting ring is never counted.
- (x) 2 1 1 0 :: B and C, then D, then E, then nothing. D has two friends in the ring before, but it is added once.
- ( ) 2 2 1 0 :: D would be counted twice if it were marked seen late. Here B marks it, so C skips it.

## say: One queue instead of two lists
The rings come out in order: everything at distance 1, then distance 2, and so on. A queue from [[queues]] produces the same order without separate lists.

- Take the vertex that has waited longest.
- Put its unseen neighbours at the back.

Vertices at distance 2 enter only after all vertices at distance 1 are already in line. So the queue is always sorted by distance.

This is **breadth-first search**, or BFS. A vertex in the queue is on the **frontier**. Once it is taken out, it is **settled**.

## watch: The queue at work
Step through and watch `queue` and `dist`. Notice that the distances inside the queue never differ by more than 1.

```python
from collections import deque

def distances(graph, start):
    dist = {start: 0}
    queue = deque([start])
    while queue:
        v = queue.popleft()          # settle the oldest
        for w in graph[v]:
            if w not in dist:        # unseen
                dist[w] = dist[v] + 1
                queue.append(w)      # now frontier
    return dist

graph = {0: [1, 2], 1: [0, 3], 2: [0, 3],
         3: [1, 2, 4], 4: [3]}
print(distances(graph, 0))
```

## key: First arrival is shortest
At every moment the queue holds vertices of distance d, followed by some of distance d + 1.

A vertex is first reached from the closest vertex that touches it, because closer vertices leave the queue earlier. So its first distance is final. This needs every edge to cost the **same**.

## quiz: When to mark a vertex
Some people add a vertex to `seen` when it leaves the queue instead of when it enters. What happens?

- ( ) Distances come out too small :: Nothing is reached earlier than before. Distances are still taken from the first arrival.
- ( ) Nothing changes, both are marked eventually :: Until it is marked, every neighbour that sees it adds another copy.
- (x) The same vertex can enter the queue many times :: In a dense graph each vertex is added once per neighbour. The queue grows to O(m) entries, and the rescans can cost far more time.

## order: Build it from memory
Distances from vertex 0 in a graph stored as a list of lists. -1 means unreachable.

```python
from collections import deque
graph = [[1, 2], [3], [3], [], [0]]
dist = [-1] * len(graph)
dist[0] = 0
queue = deque([0])
while queue:
    v = queue.popleft()
    for w in graph[v]:
        if dist[w] == -1:
            dist[w] = dist[v] + 1
            queue.append(w)
print(dist)
```

```distract
    v = queue.pop()
            dist[w] = dist[w] + 1
```

## quiz: popleft and pop
You use a plain list with `queue.pop(0)` instead of a deque with `popleft()`. The graph has 200,000 vertices. What do you get?

- ( ) Wrong distances, because the order changes :: `pop(0)` also removes the oldest item. The order is identical.
- (x) Correct distances, but very slowly :: Removing the first item of a list shifts every other item. That is O(n) per removal.
- ( ) An error when the list becomes empty :: `while queue` stops the loop first, with a list as with a deque.

## fix: The way back
To recover the route, remember for each vertex who discovered it, then walk back from the goal. This version returns the wrong thing for `route(graph, 0, 4)`. Find the bug.

- hint: Print `parent` after the search. Is it right?
- hint: Look at the direction in which `path` is filled.
- hint: The walk starts at the goal, so the first vertex written is the last vertex of the route.

```python
from collections import deque

def route(graph, start, goal):
    parent = {start: None}
    queue = deque([start])
    while queue:
        v = queue.popleft()
        for w in graph[v]:
            if w not in parent:
                parent[w] = v
                queue.append(w)
    if goal not in parent:
        return []
    path = []
    v = goal
    while v is not None:
        path.append(v)
        v = parent[v]
    return path
```

```tests
entry = "route"
cases = [(([[1], [0, 2], [1, 3], [2, 4], [3]], 0, 4), [0, 1, 2, 3, 4]), (([[1], [0], []], 0, 2), [], "unreachable"), (([[1], [0]], 1, 1), [1], "already there"), (([[1, 2], [0, 3], [0], [1]], 2, 3), [2, 0, 1, 3])]
```

```solution
from collections import deque

def route(graph, start, goal):
    parent = {start: None}
    queue = deque([start])
    while queue:
        v = queue.popleft()
        for w in graph[v]:
            if w not in parent:
                parent[w] = v
                queue.append(w)
    if goal not in parent:
        return []
    path = []
    v = goal
    while v is not None:
        path.append(v)
        v = parent[v]
    return path[::-1]
```

## predict: Where it stops being true
Going 0 → 2 costs 10. Going 0 → 1 → 2 costs 1 + 1. BFS counts edges and ignores the costs. What total cost does the route BFS prefers have?

```python
cost = {(0, 1): 1, (1, 2): 1, (0, 2): 10}
by_edges = {1: [(0, 2)], 2: [(0, 1), (1, 2)]}
fewest = min(by_edges)
print(sum(cost[e] for e in by_edges[fewest]))
```

- (x) 10 :: One edge beats two edges for BFS, although the two are five times cheaper together.
- ( ) 2 :: That is the cheapest route. BFS does not find it, because it never looks at the costs.
- ( ) 1 :: That is the number of edges on the chosen route, not its cost.

## say: The edge of validity
BFS answers "fewest edges". It is the wrong tool as soon as edges have different costs. For that, the frontier must be ordered by distance instead of by age, which needs a heap. That is a later lesson.

For "is it reachable at all?", BFS works, and so does the depth-first search you meet next.

Cost: every vertex enters the queue once, and every neighbour list is read once. O(n + m) time, O(n) memory.

## lab: graph
Choose BFS and step through it. Before each step, say which vertex will be settled next. Then change the starting vertex and see how the rings move.

## write: Fewest lift rides
A strange lift in a building with floors 1 to `top` has two buttons: up exactly `up` floors, or down exactly `down` floors. A press that would leave the building does nothing. Return the fewest presses to get from `start` to `goal`, or -1.

There is no list of neighbours here. Compute them.

- hint: Floors are vertices. Which floors can you reach from floor `v` in one press?
- hint: The neighbours are `v + up` and `v - down`, if they lie between 1 and `top`.
- hint: Store distances in a dictionary, starting with `{start: 0}`, and return `dist.get(goal, -1)`.

```python
from collections import deque

def presses(top, start, goal, up, down):
    pass
```

```tests
entry = "presses"
cases = [((10, 1, 10, 2, 1), 6), ((5, 3, 3, 1, 1), 0, "already there"), ((10, 1, 4, 2, 2), -1, "wrong parity"), ((100, 2, 1, 1, 0), -1, "no way down"), ((9, 1, 9, 8, 3), 1, "one press")]
def big(rng, n): return (n, 1, n, 3, 2)
sizes = [3000, 12000, 48000]
```

```solution
from collections import deque

def presses(top, start, goal, up, down):
    dist = {start: 0}
    queue = deque([start])
    while queue:
        v = queue.popleft()
        if v == goal:
            return dist[v]
        for w in (v + up, v - down):
            if 1 <= w <= top and w not in dist:
                dist[w] = dist[v] + 1
                queue.append(w)
    return -1
```

## recall: Why is the first time BFS reaches a vertex also the shortest way to it?
The queue is ordered by distance. All vertices at distance d are taken out before any at distance d + 1, so the first vertex that touches w is as close as any that does.

## recall: Why mark a vertex when it enters the queue rather than when it leaves?
Between entering and leaving, other neighbours could add it again. Marking on entry guarantees one entry per vertex and a total of O(n + m).

## recall: When does BFS give a wrong shortest path?
When edges have different costs. BFS minimises the number of edges, and a route with more edges can be cheaper.

## recall: How do you recover the actual route from a BFS?
Store for each vertex the one that discovered it. Walk back from the goal to the start through those parents and reverse the list.
