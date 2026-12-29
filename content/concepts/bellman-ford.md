---
id: bellman-ford
claim: Improve along every edge, n − 1 times; if a further round still improves something, a cycle pays you to walk it.
minutes: 22
---
## say: A road that pays you
Some edges have negative costs: a refund, energy gained on a descent, a favourable exchange. [[dijkstra]] settles the closest vertex for good, and a later refund can prove it wrong.

So give up settling. Keep an offer for every vertex, allow every offer to improve at any time, and ask a different question: **when can we be sure that no improvement is left?**

## predict: One round of improvements
All edges are tried once, in the listed order. What does this print?

```python
inf = float("inf")
edges = [(2, 3, 1), (1, 2, -4), (0, 1, 5)]
dist = [0, inf, inf, inf]
for a, b, cost in edges:
    if dist[a] + cost < dist[b]:
        dist[b] = dist[a] + cost
print(dist)
```

- (x) [0, 5, inf, inf] :: When the first two edges were tried, their starts were still unknown. Only the last one helped.
- ( ) [0, 5, 1, 2] :: That is the final answer. This edge order needs three rounds for it, one for each edge of the route.
- ( ) [0, inf, inf, inf] :: The edge from 0 to 1 is tried, and its start is known, so vertex 1 improves.

## say: Counting rounds
In the worst order, each round pushes the truth forward by one edge. After round 1, every shortest route with at most 1 edge is accounted for. After round 2, every one with at most 2 edges.

How many edges can a shortest route have? If it visited a vertex twice, it would contain a cycle. Cutting out a cycle whose cost is zero or more never makes it longer. So some shortest route visits every vertex at most once, and has at most **n − 1 edges**.

So n − 1 rounds are enough, whatever the edge order. This is the **Bellman-Ford** algorithm.

## key: The invariant
After round k, `dist[v]` is at most the cost of the cheapest route to v with **at most k edges**, and it is always the cost of some real route.

After n − 1 rounds nothing can improve any more, unless a cycle has a negative total.

## watch: Round by round
The same edges as before. Watch how the knowledge moves one vertex further per round.

```python
inf = float("inf")
edges = [(2, 3, 1), (1, 2, -4), (0, 1, 5)]
dist = [0, inf, inf, inf]
for round in range(1, 4):
    changed = False
    for a, b, cost in edges:
        if dist[a] + cost < dist[b]:
            dist[b] = dist[a] + cost
            changed = True
    print(round, dist)
    if not changed:
        break
```

## quiz: Stopping early
A round changes nothing. May you stop, even if fewer than n − 1 rounds are done?

- ( ) No, a later round could still find something :: Each round does the same comparisons on the same numbers. If nothing changed, the next one is identical.
- (x) Yes, the next round would compare the same numbers :: The result of a round depends only on `dist`. Unchanged input means unchanged output, for ever.
- ( ) Only if the graph has no negative edge :: The argument does not mention the sign of any cost.

## say: The cycle that pays
Suppose a cycle costs 3 − 5 + 1 = −1. Each lap makes you one richer, so there is no cheapest route: any route can be beaten by one more lap.

Bellman-Ford notices this. Run **one extra round**. Without a negative cycle, n − 1 rounds were enough and nothing changes. If something still improves, a negative cycle is reachable from the start.

Why must something improve? Add up "no edge of the cycle improves" around the cycle: each vertex's distance appears once on both sides and cancels. What remains is 0 ≤ total cost, which is false for a negative cycle.

## quiz: What an improvement in round n proves
There are n vertices, and in round n vertex 6 still improves. What do you know?

- ( ) Vertex 6 is on a negative cycle :: Perhaps, perhaps not. It can also be far behind the cycle and receive the improvement along a chain.
- ( ) One more round is needed for the correct answer :: With a reachable negative cycle there is no correct answer. The offers fall for ever.
- (x) A negative cycle is reachable, and 6 can be reached from it :: Its best offer uses at least n edges, so its route contains a repeated vertex, and the loop between must have a negative cost.

## order: Is there free money?
Print whether a negative cycle exists **anywhere**. Starting all offers at 0 acts like an extra start vertex with a free edge to every vertex.

```python
edges = [(0, 1, 3), (1, 2, -5), (2, 0, 1), (3, 0, 2)]
n = 4
dist = [0] * n
for _ in range(n):
    changed = False
    for a, b, cost in edges:
        if dist[a] + cost < dist[b]:
            dist[b] = dist[a] + cost
            changed = True
print(changed)
```

```distract
    changed = True
dist = [float("inf")] * n
```

## say: At most k edges, exactly
Sometimes the number of edges is limited: "at most 3 flights". The rounds seem made for this. But there is a trap: within one round, a fresh offer can be used by the next edge. With a lucky edge order, one round advances several edges.

The invariant says "**at most** the cost with k edges". It may already be better, with more edges than allowed.

The remedy: read from a copy of the previous round, and write to the new list.

```python
for _ in range(k):
    old = dist[:]
    for a, b, cost in edges:
        dist[b] = min(dist[b], old[a] + cost)
```

## fix: Too many flights
Return the cheapest cost from `start` to `goal` using at most `k` flights, or -1. The result is sometimes too low. Repair it.

- hint: Take flights `(0, 1, 1)` and `(1, 2, 1)` with k = 1. Is vertex 2 reachable?
- hint: An offer made in this round must not be used before the next one.
- hint: Copy `dist` at the start of the round and read from the copy.

```python
def cheapest(n, flights, start, goal, k):
    inf = float("inf")
    dist = [inf] * n
    dist[start] = 0
    for _ in range(k):
        for a, b, cost in flights:
            if dist[a] + cost < dist[b]:
                dist[b] = dist[a] + cost
    return dist[goal] if dist[goal] < inf else -1
```

```tests
entry = "cheapest"
cases = [((3, [(0, 1, 1), (1, 2, 1)], 0, 2, 1), -1, "one flight is not enough"), ((3, [(0, 1, 1), (1, 2, 1), (0, 2, 9)], 0, 2, 1), 9, "only the direct flight counts"), ((3, [(0, 1, 1), (1, 2, 1), (0, 2, 9)], 0, 2, 2), 2), ((2, [], 0, 0, 0), 0, "no flight needed")]
```

```solution
def cheapest(n, flights, start, goal, k):
    inf = float("inf")
    dist = [inf] * n
    dist[start] = 0
    for _ in range(k):
        old = dist[:]
        for a, b, cost in flights:
            if old[a] + cost < dist[b]:
                dist[b] = old[a] + cost
    return dist[goal] if dist[goal] < inf else -1
```

## quiz: What it costs
A graph has 5,000 vertices and 50,000 edges, all costs positive. Bellman-Ford or Dijkstra?

- (x) Dijkstra: about a million steps instead of up to 250,000,000 :: Bellman-Ford costs O(n × m) in the worst case. Dijkstra costs O(m log n) and is safe here.
- ( ) Bellman-Ford, because it has no heap and shorter code :: The code is shorter, but the worst case takes tens of seconds in Python.
- ( ) Both take the same time, because both look at every edge :: Dijkstra looks at each edge once. Bellman-Ford looks at each edge once per round.

## say: Multiplying is adding in disguise
Exchange rates multiply: 1 euro → 1.1 dollars → 0.95 euros. A round trip pays when the **product** of its rates is above 1.

A logarithm turns products into sums, and the minus sign turns "above 1" into "below 0". So give each exchange the cost `-log(rate)`. A profitable round trip becomes a negative cycle.

Rounding needs care: a product of exactly 1 can produce a sum such as -0.0000000000000001. Require an improvement of at least 1e-9 before you count it.

## write: Cheapest with refunds
Costs may be negative. Return the list of cheapest costs from vertex 0, with `None` for unreachable vertices. If a negative cycle is reachable from 0, return `[]`.

- hint: Start with 0 for vertex 0 and infinity elsewhere. Infinity plus a number stays infinity, so unreachable cycles cannot disturb you.
- hint: Run up to n rounds and stop when a round changes nothing.
- hint: If round n still changes something, return `[]`.

```python
def with_refunds(n, edges):
    pass
```

```tests
entry = "with_refunds"
cases = [((4, [(2, 3, 1), (1, 2, -4), (0, 1, 5)]), [0, 5, 1, 2]), ((3, [(0, 1, 1), (1, 2, -3), (2, 1, 2)]), [], "a paying cycle"), ((4, [(0, 1, 7), (2, 3, -5), (3, 2, 1)]), [0, 7, None, None], "the paying cycle is out of reach"), ((1, []), [0], "one vertex"), ((3, [(0, 1, 2), (1, 2, -2), (2, 0, 0)]), [0, 2, 0], "a cycle of cost zero")]
```

```solution
def with_refunds(n, edges):
    inf = float("inf")
    dist = [inf] * n
    dist[0] = 0
    for _ in range(n):
        changed = False
        for a, b, cost in edges:
            if dist[a] + cost < dist[b]:
                dist[b] = dist[a] + cost
                changed = True
        if not changed:
            return [None if d == inf else d for d in dist]
    return []
```

## recall: Why are n − 1 rounds enough when there is no negative cycle?
Some shortest route visits each vertex at most once, so it has at most n − 1 edges, and each round makes at least one more of its edges final.

## recall: How does Bellman-Ford detect a negative cycle?
Run one more round. If any offer still improves, its route has at least n edges, so it repeats a vertex, and the loop must cost less than zero.

## recall: With a limit of k edges, why must each round read from a copy?
Otherwise an offer made in this round can be extended in the same round, so routes with more than k edges slip in.

## recall: How do you turn "a round trip of exchange rates makes a profit" into a graph question?
Give each exchange the cost -log(rate). The product exceeds 1 exactly when the sum of the costs is negative, so search for a negative cycle.
