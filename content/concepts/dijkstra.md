---
id: dijkstra
claim: The closest vertex you have not settled can never get closer, so settle it now.
minutes: 28
---
## say: Fires with different speeds
Roads have lengths now. From home it is 7 km to the lake directly, or 2 km to the mill and 3 km from there to the lake.

[[bfs]] would report the direct road, because it counts roads. The mill route is 5 km.

You could keep BFS by cutting every road into pieces of 1 km. Then all edges are equal again. That works, but a road of 1,000,000 metres becomes 1,000,000 vertices, most of them empty road where nothing is decided.

Something interesting only happens when a town is reached. So jump from one such event to the next.

## predict: Which town is certain?
From home you know: mill 2, lake 7, farm 4. All roads have positive length, and there may be roads you have not looked at yet. Which distances are certainly final?

```python
offers = {"mill": 2, "lake": 7, "farm": 4}
sure = min(offers, key=offers.get)
print(sure)
```

- (x) mill :: Any other way to the mill starts with one of the other roads, so it already costs at least 4 before it gets anywhere.
- ( ) lake :: The lake has the largest offer. Routes through the mill or the farm can still beat it, and one does.
- ( ) farm :: A road from the mill to the farm of length 1 would improve it to 3. You have not looked at the mill's roads yet.

## key: Why settling the closest is safe
Let v be the frontier vertex with the smallest offer d. Any other route to v must first leave the settled region, through some frontier vertex u. The offer of u is at least d, and the rest of the route is **not negative**. So that route costs at least d.

The offer of v is final.

## say: The method
Every vertex has an offer, the length of the best route found so far. The start has 0.

1. Take the frontier vertex with the smallest offer. Settle it.
2. For each edge from it, check whether going through it gives a better offer. This is called **relaxing** the edge.
3. Repeat until the frontier is empty.

"Take the smallest" again and again is what a heap from [[heaps]] is for. This is **Dijkstra's algorithm**. It is a [[greedy]] method: it commits to the best-looking choice, and the exchange argument above shows that this is safe.

## watch: Offers and the heap
Watch `heap` and `dist`. The entry `(7, "lake")` stays in the heap after a better offer arrives. Find the step where it is thrown away.

```python
from heapq import heappush, heappop

graph = {"home": [("lake", 7), ("mill", 2)],
         "mill": [("lake", 3), ("farm", 6)],
         "lake": [("farm", 1)], "farm": []}
dist = {"home": 0}
heap = [(0, "home")]
while heap:
    d, v = heappop(heap)
    if d > dist[v]:              # outdated offer
        continue
    for w, length in graph[v]:   # v is settled
        new = d + length
        if new < dist.get(w, float("inf")):
            dist[w] = new
            heappush(heap, (new, w))
print(dist)
```

## quiz: Old entries in the heap
Python's `heapq` cannot lower the value of an entry that is already inside. What does the code do instead?

- ( ) It searches for the old entry and removes it :: That would cost O(n) per improvement. Nothing in the code does this.
- (x) It pushes a second entry and skips the outdated one later :: The better entry comes out first. When the old one appears, `d > dist[v]` exposes it. This is lazy deletion.
- ( ) It keeps both and settles the vertex twice :: Without the check that would happen, and all neighbours would be scanned again for nothing.

## say: What it costs
Every successful relaxation pushes one entry, so the heap receives at most m entries. Each push and pop costs O(log m), which is O(log n) up to a constant factor. Total: **O((n + m) log n)**.

With 100,000 vertices and 200,000 edges this is a few million small steps, under a second in Python.

For a dense graph with almost n² edges, scanning an array for the smallest offer costs O(n²) and beats the heap.

You may stop early: when the goal is **popped**, its distance is final. Not when it is pushed.

## quiz: Stopping too early
You need only the distance to the lake and stop as soon as the lake is **pushed** into the heap. What happens in the example?

- ( ) You get 5, only faster :: 5 is the final value. The first push to the lake happens while home is being processed, with offer 7.
- (x) You get 7, which is wrong :: The first offer comes from the direct road. The better one arrives after the mill is settled.
- ( ) You get no answer :: The lake is pushed in the first round, so there is an answer.

## order: Network of pipes
Distances from 0 with a list of lists. Put the lines in order.

```python
from heapq import heappush, heappop
graph = [[(1, 4), (2, 1)], [(3, 1)], [(1, 2), (3, 5)], []]
dist = [0] + [float("inf")] * 3
heap = [(0, 0)]
while heap:
    d, v = heappop(heap)
    if d > dist[v]:
        continue
    for w, cost in graph[v]:
        if d + cost < dist[w]:
            dist[w] = d + cost
            heappush(heap, (dist[w], w))
print(dist)
```

```distract
    if d < dist[v]:
            heappush(heap, (w, dist[w]))
```

## predict: A discount breaks the promise
One road now gives money back: from B to A costs -4. This version settles each vertex once and never reopens it. The true cheapest way to A is 5 - 4 = 1. What does it print?

```python
from heapq import heappush, heappop

graph = {"S": [("A", 2), ("B", 5)], "A": [("T", 1)],
         "B": [("A", -4)], "T": []}
heap, settled = [(0, "S")], {}
while heap:
    d, v = heappop(heap)
    if v in settled:
        continue
    settled[v] = d
    for w, cost in graph[v]:
        heappush(heap, (d + cost, w))
print(settled["A"], settled["T"])
```

- ( ) 1 2 :: That is the truth. But A was settled with 2 before anyone looked at the edges of B.
- (x) 2 3 :: A had the smallest offer and was settled. The argument "the rest of the route is not negative" was false, and T inherits the error.
- ( ) 2 2 :: The two results belong together: T is always reached from A with cost 1 more.

## say: The edge of validity
One negative edge is enough to make the settled distances wrong. The version with `dist` that reopens improved vertices would find the right answer here, but it can take exponentially many steps on bad graphs, and it never ends if a cycle has a negative total.

Adding a constant to all edges until none is negative does **not** help. A route with 5 edges gets the constant five times, a route with 2 edges only twice, so the ranking changes.

For negative edges use Bellman-Ford, the next lesson. If all edges are equal, use BFS: it is faster and shorter.

## fix: The tuple that sorts wrongly
This returns the shortest distance from `start` to `goal`, or -1. It is right on some graphs and wrong on others. Find the mistake.

- hint: A heap of tuples compares the first item first.
- hint: What does this heap return first: the closest vertex, or the one with the smallest number?
- hint: Swap the parts of the tuple wherever something is pushed or popped.

```python
from heapq import heappush, heappop

def shortest(graph, start, goal):
    heap = [(start, 0)]
    settled = set()
    while heap:
        v, d = heappop(heap)
        if v == goal:
            return d
        if v in settled:
            continue
        settled.add(v)
        for w, cost in graph[v]:
            if w not in settled:
                heappush(heap, (w, d + cost))
    return -1
```

```tests
entry = "shortest"
cases = [(([[(1, 7), (2, 2)], [], [(1, 3)]], 0, 1), 5, "the detour is shorter"), (([[(1, 1)], [], []], 0, 2), -1, "unreachable"), (([[]], 0, 0), 0, "already there"), (([[(1, 1), (3, 1)], [(2, 9)], [], [(2, 1)]], 0, 2), 2)]
```

```solution
from heapq import heappush, heappop

def shortest(graph, start, goal):
    heap = [(0, start)]
    settled = set()
    while heap:
        d, v = heappop(heap)
        if v == goal:
            return d
        if v in settled:
            continue
        settled.add(v)
        for w, cost in graph[v]:
            if w not in settled:
                heappush(heap, (d + cost, w))
    return -1
```

## quiz: Which measure can be used?
The proof needs only one thing: extending a route never makes it better. For which measure does Dijkstra **fail**?

- ( ) The largest single climb on the route, to be minimised :: Extending a route can only raise its maximum. The closest-first argument holds.
- ( ) The probability of success, a product of factors up to 1, to be maximised :: Each factor can only lower the product. Take the largest offer first and the argument holds.
- (x) The average length of the edges, to be minimised :: Extending a route by a short edge lowers its average, so an early commitment can be undercut later.

## lab: graph
Choose Dijkstra. Before every step, name the vertex that gets settled and its final distance. Then turn on arrows, use the Weight tool to give one edge a negative weight, and find a vertex that is settled with a wrong distance.

## write: Cheapest delivery
Roads `(a, b, km)` go both ways between towns 0 to n − 1. A courier starts at town 0. Return the list of shortest distances to all towns, with -1 for towns that cannot be reached.

- hint: Store each road at both of its ends.
- hint: Use `float("inf")` for unknown distances and replace it by -1 at the end.
- hint: Skip a popped entry when its distance is larger than the recorded one.

```python
from heapq import heappush, heappop

def distances(n, roads):
    pass
```

```tests
entry = "distances"
cases = [((4, [(0, 1, 4), (0, 2, 1), (2, 1, 2), (1, 3, 5)]), [0, 3, 1, 8]), ((3, [(1, 2, 1)]), [0, -1, -1], "cut off"), ((1, []), [0], "one town"), ((2, [(0, 1, 9), (1, 0, 3)]), [0, 3], "two parallel roads"), ((3, [(0, 1, 0), (1, 2, 0)]), [0, 0, 0], "zero lengths")]
def big(rng, n): return (n, [(v, rng.randrange(max(0, v - 50), v), rng.randint(1, 99)) for v in range(1, n)] + [(rng.randrange(n), rng.randrange(n), rng.randint(500, 5000)) for _ in range(n)])
sizes = [1000, 3000, 9000]
```

```solution
from heapq import heappush, heappop

def distances(n, roads):
    graph = [[] for _ in range(n)]
    for a, b, km in roads:
        graph[a].append((b, km))
        graph[b].append((a, km))
    dist = [float("inf")] * n
    dist[0] = 0
    heap = [(0, 0)]
    while heap:
        d, v = heappop(heap)
        if d > dist[v]:
            continue
        for w, km in graph[v]:
            if d + km < dist[w]:
                dist[w] = d + km
                heappush(heap, (dist[w], w))
    return [d if d < float("inf") else -1 for d in dist]
```

## recall: Why is the smallest offer on the frontier final?
Any other route to that vertex leaves the settled region through a frontier vertex whose offer is at least as large, and the remaining edges are not negative. So it cannot be shorter.

## recall: Why does one negative edge break Dijkstra?
A route through a vertex that looks farther away can become cheaper later. The vertex was already settled, and its wrong distance has been passed on.

## recall: What does `if d > dist[v]: continue` do?
It skips outdated heap entries. `heapq` cannot lower an entry in place, so improvements are pushed as new entries and the old ones are ignored when they surface.

## recall: Why can negative edges not be repaired by adding a constant to every edge?
Routes with more edges receive the constant more often. The order of the routes changes, so the shortest route may be a different one.

## recall: When may you stop Dijkstra early for one goal?
When the goal is popped from the heap. At the moment it is pushed, its offer can still be improved.
