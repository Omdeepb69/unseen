---
id: max-flow
claim: Let every new path undo part of an old one; when no path is left, a cut proves you are done.
minutes: 28
---
## say: Water through a town
Water flows from a spring to a town through a network of pipes. Each pipe has a **capacity**, the litres per second it can carry. At each junction, what flows in must flow out. How much can arrive in the town?

Trying numbers for each pipe is hopeless. A natural start: find a path from the spring to the town with free capacity, send as much as fits, and repeat until no path is left.

That is nearly right. It fails in one place, and the repair is the entire idea of this lesson.

## predict: Greedy paths get stuck
All pipes have capacity 1. The first path found is s → a → b → t. After that, the greedy method looks for another path with free capacity. How much does it send in total?

```python
free = {("s", "a"): 1, ("s", "b"): 1, ("a", "b"): 1,
        ("a", "t"): 1, ("b", "t"): 1}

def send(path):
    pipes = list(zip(path, path[1:]))
    amount = min(free[p] for p in pipes)
    for p in pipes:
        free[p] -= amount
    return amount

total = send("sabt")
for path in ("sat", "sbt", "sabt"):
    total += send(path)
print(total)
```

- (x) 1 :: s-a and b-t are full, and every other path needs one of them. Yet 2 is possible: s-a-t and s-b-t.
- ( ) 2 :: That is the best possible total. The bad first path blocks it.
- ( ) 3 :: Only two pipes leave the spring, each with capacity 1, so 3 can never happen.

## say: Taking water back
Now stand at b, reached over the free pipe s → b. The pipe b → t is full, with water that came from a. Suppose you tell a: "Keep your litre, I supply b → t." Then a has a litre to spare, and a → t is free.

You went from b to a **against** the pipe a → b, by cancelling flow in it.

So for every unit sent through a pipe u → v, create one unit of capacity in the opposite direction v → u. It does not mean that water flows backwards. It means: this much can be **undone**.

The graph with the remaining capacities in both directions is the **residual graph**.

## key: Augment until stuck
Find a path from source to sink in the residual graph. Send its smallest remaining capacity: subtract it forwards, add it backwards. Repeat.

When no path is left, the flow is as large as possible. A dead end of the greedy method was only a choice that could not be undone.

## watch: The undo step
The same network, and the first path is again the bad one. Watch `cap[b, a]` appear and then be used by the second path.

```python
from collections import defaultdict

cap = defaultdict(int)
for u, v in ("sa", "sb", "ab", "at", "bt"):
    cap[u, v] = 1

def send(path):
    pipes = list(zip(path, path[1:]))
    amount = min(cap[u, v] for u, v in pipes)
    for u, v in pipes:
        cap[u, v] -= amount
        cap[v, u] += amount       # may be undone
    return amount

total = send("sabt")
total += send("sbat")             # b -> a undoes
print(total)
```

## quiz: After both paths
How much really flows through the pipe a → b at the end?

- ( ) 1, the first path uses it :: The second path cancelled exactly that unit when it went from b to a.
- (x) 0, the two units cancelled :: The result is s-a-t and s-b-t. The undo step rearranged the first path without anybody planning it.
- ( ) 2, both paths pass between a and b :: They pass in opposite directions, and the capacity is 1.

## say: How do you know it is the maximum?
Divide the junctions into two groups, with the spring in one and the town in the other. All water must cross from the first group to the second. So the flow can never exceed the capacity of the pipes that cross. Such a division is a **cut**.

When no path is left, take as the first group everything still reachable from the source in the residual graph. Every pipe leaving this group is full, or its end would be reachable. Every pipe coming in is empty, or it could be undone.

So the flow **equals** the capacity of this cut. No flow can be larger than any cut, so this flow is a maximum, and the cut is a minimum.

## key: Max flow = min cut
The largest flow equals the smallest total capacity whose removal separates source from sink.

The flow proves that no smaller cut exists. The cut proves that no larger flow exists. To find the cut, search from the source in the final residual graph: the pipes from reachable to unreachable vertices.

## quiz: Which path to choose?
Two capacities of 1,000,000 lead in, two lead out, and a pipe of capacity 1 joins the middle. Badly chosen paths always use the middle and send 1 unit each. How do you avoid 2,000,000 rounds?

- ( ) Use DFS, since it finds a path faster :: DFS is what may pick the long path through the middle again and again.
- (x) Use BFS and take a path with the fewest pipes :: Then the number of rounds is at most about n × m, whatever the capacities are. This is the Edmonds-Karp algorithm.
- ( ) Sort the pipes by capacity :: Sorting alone does not limit the number of rounds.

## say: The search in code
The residual graph is a dictionary per vertex: `cap[u][v]` is what is still free from u to v. One round of [[bfs]] finds the path, and the parents lead back along it:

```python
def find_path(cap, s, t):
    parent = {s: None}
    queue = deque([s])
    while queue and t not in parent:
        u = queue.popleft()
        for v, c in cap[u].items():
            if c > 0 and v not in parent:
                parent[v] = u
                queue.append(v)
    return parent
```

A round costs O(m). Edmonds-Karp needs at most O(n × m) rounds, so O(n × m²) in total, usually far less in practice. If the total flow F is small, F rounds are enough: O(F × m).

For large inputs, **Dinic's algorithm** sends flow along many shortest paths per round and needs O(n² × m).

## fill: The complete algorithm
Pipes are `(u, v, capacity)`. Fill in the undo part.

- hint: The backward pipe must exist with capacity 0, so that the search can find it later.
- hint: After sending `amount` over u → v, how much more can be undone from v to u?

```python
from collections import deque

def max_flow(n, pipes, s, t):
    cap = [{} for _ in range(n)]
    for u, v, c in pipes:
        cap[u][v] = cap[u].get(v, 0) + c
        cap[v].setdefault(u, ___)
    total = 0
    while True:
        parent = {s: None}
        queue = deque([s])
        while queue and t not in parent:
            u = queue.popleft()
            for v, c in cap[u].items():
                if c > 0 and v not in parent:
                    parent[v] = u
                    queue.append(v)
        if t not in parent:
            return total
        path, v = [], t
        while parent[v] is not None:
            path.append((parent[v], v))
            v = parent[v]
        amount = min(cap[u][v] for u, v in path)
        for u, v in path:
            cap[u][v] -= amount
            cap[v][u] ___
        total += amount
```

```tests
entry = "max_flow"
cases = [((4, [(0, 1, 1), (0, 2, 1), (1, 2, 1), (1, 3, 1), (2, 3, 1)], 0, 3), 2), ((4, [(0, 1, 3), (0, 2, 2), (1, 2, 5), (1, 3, 2), (2, 3, 3)], 0, 3), 5), ((3, [(0, 1, 4)], 0, 2), 0, "no connection"), ((2, [(0, 1, 2), (0, 1, 3)], 0, 1), 5, "parallel pipes"), ((6, [(0, 1, 1), (0, 2, 1), (1, 3, 1), (1, 4, 1), (2, 3, 1), (3, 5, 1), (4, 5, 1)], 0, 5), 2, "an undo may be needed")]
```

```solution
from collections import deque

def max_flow(n, pipes, s, t):
    cap = [{} for _ in range(n)]
    for u, v, c in pipes:
        cap[u][v] = cap[u].get(v, 0) + c
        cap[v].setdefault(u, 0)
    total = 0
    while True:
        parent = {s: None}
        queue = deque([s])
        while queue and t not in parent:
            u = queue.popleft()
            for v, c in cap[u].items():
                if c > 0 and v not in parent:
                    parent[v] = u
                    queue.append(v)
        if t not in parent:
            return total
        path, v = [], t
        while parent[v] is not None:
            path.append((parent[v], v))
            v = parent[v]
        amount = min(cap[u][v] for u, v in path)
        for u, v in path:
            cap[u][v] -= amount
            cap[v][u] += amount
        total += amount
```

## say: Making a problem fit
Flow is a modelling tool, in the spirit of [[graph-modelling]]:

- **Several sources**: add a super source with pipes of unlimited capacity to each of them.
- **A junction with a limit**: split it into an entrance and an exit, joined by a pipe with that limit.
- **Routes that share no road**: give each road capacity 1. The maximum flow is the number of such routes.
- **Cheapest way to separate two places**: that is the minimum cut.

With whole-number capacities, some maximum flow uses only whole numbers, since every augmentation is one. That is why flow can count routes and assignments.

## quiz: The edge of validity
Which question is **not** a maximum flow?

- ( ) How many roads must be blocked at least to separate two towns? :: A minimum cut with capacity 1 per road, and equal to the maximum flow.
- (x) How long is the shortest route between two towns? :: Capacities limit an amount, they do not add up along a route. That is a shortest path.
- ( ) How many couriers can travel from A to B without sharing a road? :: Capacity 1 per road. The flow splits into that many routes.

## order: Reading off the cut
`cap` holds what is left after the last round. Find the full pipes that separate the source from the sink.

```python
pipes = [(0, 1), (0, 2), (1, 3), (2, 3)]
cap = {(0, 1): 2, (0, 2): 0, (1, 3): 0, (2, 3): 1,
       (1, 0): 1, (2, 0): 1, (3, 1): 1, (3, 2): 1}
side = {0}
stack = [0]
while stack:
    u = stack.pop()
    for (a, b), free in cap.items():
        if a == u and free > 0 and b not in side:
            side.add(b)
            stack.append(b)
print([(a, b) for a, b in pipes if a in side and b not in side])
```

```distract
        if a == u and free == 0 and b not in side:
```

## lab: graph
Draw the network from the first prediction and look for the paths by hand, including the backward step. Then mark the set of vertices that the source can still reach.

## write: Safe couriers
Streets `(a, b)` are one-way. Return the largest number of couriers that can travel from `s` to `t` at the same time without two of them using the same street.

- hint: Each street has capacity 1. Two entries for the same pair are two streets.
- hint: Each augmentation adds exactly 1, so you can flip the whole path by 1 without computing a minimum.
- hint: `cap[u][v] -= 1` and `cap[v][u] += 1` along the path. Count the rounds until no path is left.

```python
from collections import deque

def couriers(n, streets, s, t):
    pass
```

```tests
entry = "couriers"
cases = [((4, [(0, 1), (0, 2), (1, 2), (1, 3), (2, 3)], 0, 3), 2), ((3, [(0, 1), (0, 1), (1, 2)], 0, 2), 1, "one street at the end"), ((3, [(1, 0), (2, 1)], 0, 2), 0, "wrong direction"), ((2, [(0, 1), (0, 1), (0, 1)], 0, 1), 3, "three parallel streets")]
def big(rng, n): return (n, [(rng.randrange(n), rng.randrange(n)) for _ in range(4 * n)], 0, n - 1)
sizes = [500, 1500, 4000]
```

```solution
from collections import deque

def couriers(n, streets, s, t):
    cap = [{} for _ in range(n)]
    for a, b in streets:
        cap[a][b] = cap[a].get(b, 0) + 1
        cap[b].setdefault(a, 0)
    count = 0
    while True:
        parent = {s: s}
        queue = deque([s])
        while queue and t not in parent:
            u = queue.popleft()
            for v, c in cap[u].items():
                if c > 0 and v not in parent:
                    parent[v] = u
                    queue.append(v)
        if t not in parent:
            return count
        v = t
        while v != s:
            u = parent[v]
            cap[u][v] -= 1
            cap[v][u] += 1
            v = u
        count += 1
```

## recall: What does a backward edge in the residual graph mean?
Flow that was sent can be undone by that amount. A new path that uses it redirects an earlier path, so bad early choices are repaired.

## recall: Why is the flow maximal when no augmenting path is left?
The vertices still reachable from the source form a cut whose outgoing pipes are all full and whose incoming pipes are empty. The flow equals that cut, and no flow can exceed any cut.

## recall: Why does Edmonds-Karp use BFS and not an arbitrary path?
With badly chosen paths the number of rounds can depend on the capacities. With shortest paths it is at most O(n × m).

## recall: How do you handle a vertex that lets only c units through?
Split it into an entrance and an exit joined by a pipe of capacity c. Incoming pipes go to the entrance, outgoing ones leave from the exit.
