---
id: cheapest-with-few-changes
title: Cheapest journey with few changes
level: 4
concepts: [bellman-ford, dijkstra, dp-state]
lookalikes: [bfs, greedy, mst]
tier: interview
minutes: 35
signature: def cheapest_journey(n: int, trains: list[list[int]], start: int, goal: int, k: int) -> int:
tell: A cheapest route with a limit on the number of edges: the number of edges used belongs to the state.
transfer: false
related: [siren-relay, break-even-loop]
---
# Statement
A railway offers one-way connections `[a, b, price]` between n stations. You travel from `start` to `goal` and are willing to change trains at most `k` times. A journey with one train has no change, a journey with three trains has two.

Return the lowest total price, or `-1` if no such journey exists.

# Constraints
- 1 ≤ n ≤ 1,000
- 0 ≤ len(trains) ≤ 10,000
- 1 ≤ price ≤ 10,000
- 0 ≤ k ≤ 50

# Hints
1. How many trains may you use when k changes are allowed?
2. Without the limit, the cheapest route to a station would be all you need. Why is that no longer enough?
3. Reaching a station more cheaply may cost more trains. So the lowest price depends on two things: the station and the number of trains used.
4. Compute the lowest prices with at most 1 train, then at most 2, and so on. Each round looks at every connection once and reads only prices from the round before.

# Coach
## Plain Dijkstra settles station X with price 5 after 4 trains. A second route costs 7 with 1 train. Why does this matter?
- ( ) It does not, 5 is cheaper :: Cheaper so far. But 4 trains may already use up the limit, and then X is a dead end.
- (x) The route for 7 may still reach the goal in time :: Fewer trains leave more possibilities. Neither route is better in both respects, so both must be kept.
- ( ) Dijkstra should have settled the route with 1 train first :: It orders by price only, so 5 comes first. That is the reason for its failure.

## With at most k changes, how many rounds of improvement are needed?
- ( ) k :: That is one train too few. With k = 0 you could never leave.
- (x) k + 1 :: k changes connect k + 1 trains, and each round allows one more train.
- ( ) n − 1 :: That is the number for unlimited routes.

## Why must each round read from a copy of the prices?
- ( ) So that prices cannot rise :: `min` already takes care of that.
- ( ) Because lists cannot be changed during a loop :: Changing values is allowed. The problem is what the values mean.
- (x) So that one round adds at most one train :: Otherwise a price improved in this round is extended again in the same round, and journeys with too many trains slip in.

# Brute
time: O(bᵏ⁺¹) for b connections per station
space: O(k)
Try every sequence of at most k + 1 trains and keep the cheapest that ends at the goal. With 8 departures per station and 10 changes that is 8¹¹, over 8 billion.

```python
def cheapest_journey(n, trains, start, goal, k):
    graph = [[] for _ in range(n)]
    for a, b, price in trains:
        graph[a].append((b, price))
    best = float("inf")

    def travel(v, paid, left):
        nonlocal best
        if v == goal:
            best = min(best, paid)
        if left == 0:
            return
        for w, price in graph[v]:
            travel(w, paid + price, left - 1)

    travel(start, 0, k + 1)
    return best if best < float("inf") else -1
```

# Optimal
time: O(k × m) for m connections
space: O(n)
Bellman-Ford with a limited number of rounds. After round i, `paid[v]` is the lowest price for reaching v with at most i trains. Each round reads from the state before it.

```python
def cheapest_journey(n, trains, start, goal, k):
    inf = float("inf")
    paid = [inf] * n
    paid[start] = 0
    for _ in range(k + 1):
        before = paid[:]
        for a, b, price in trains:
            if before[a] + price < paid[b]:
                paid[b] = before[a] + price
        if paid == before:
            break                    # nothing left to improve
    return paid[goal] if paid[goal] < inf else -1
```

# Idiomatic
time: O(k × m × log(k × m))
space: O(k × m)
Dijkstra with a larger state. The heap delivers journeys in order of price. A station is worth visiting again only if fewer trains were used than on every earlier, cheaper visit. The first arrival at the goal is the answer.

```python
from heapq import heappush, heappop

def cheapest_journey(n, trains, start, goal, k):
    graph = [[] for _ in range(n)]
    for a, b, price in trains:
        graph[a].append((b, price))
    fewest = [k + 2] * n         # trains used on the best visits
    heap = [(0, 0, start)]
    while heap:
        paid, used, v = heappop(heap)
        if v == goal:
            return paid
        if used >= fewest[v]:
            continue             # earlier visit was better in both
        fewest[v] = used
        if used <= k:
            for w, price in graph[v]:
                heappush(heap, (paid + price, used + 1, w))
    return -1
```

# Correctness
**Invariant.** After round i, `paid[v]` is the lowest price of a journey from `start` to v with at most i trains.

For i = 0 it holds: only `start` is reachable, for 0. A cheapest journey with at most i + 1 trains either has at most i trains, and then the old value is kept, or it consists of a journey with i trains to some a and one last connection from a to v. The invariant gives the first part as `before[a]`, and the loop tries every last connection.

After k + 1 rounds, exactly the journeys with at most k changes have been considered. If a round changes nothing, all later ones would be identical.

# Wrong turns
- Dijkstra with one price per station. It discards the more expensive route with fewer trains.
- Running k rounds instead of k + 1. With k = 0, direct trains would be missed.
- BFS by the number of trains with a stop at the first arrival. The first arrival has the fewest trains, not the lowest price.

# Interview
- How do you return the journey itself? => Store for every round and station the previous station, then walk back from the goal round by round.
- What if a change costs a fixed fee? => Add the fee to every connection and subtract it once at the end.
- What if k is larger than n? => A cheapest journey never visits a station twice, so n − 1 trains are enough. The early exit handles it.

# Edge cases
- `start` equals `goal`: 0.
- k = 0: only direct trains.
- The goal cannot be reached at all.
- A cheaper route that needs one change too many.

# Bug
tag: aliasing
`before = paid` does not copy anything. Both names refer to the same list. Prices improved in this round are read again at once, so several trains fit into one round.

```python
def cheapest_journey(n, trains, start, goal, k):
    inf = float("inf")
    paid = [inf] * n
    paid[start] = 0
    for _ in range(k + 1):
        before = paid
        for a, b, price in trains:
            if before[a] + price < paid[b]:
                paid[b] = before[a] + price
    return paid[goal] if paid[goal] < inf else -1
```

# Tests
```tests
entry = "cheapest_journey"
examples = [
    ((4, [[0, 1, 10], [1, 2, 10], [2, 3, 10], [0, 3, 90], [1, 3, 50]], 0, 3, 1), 60, "0, 1, 3 needs one change. The way for 30 needs two."),
    ((4, [[0, 1, 10], [1, 2, 10], [2, 3, 10], [0, 3, 90], [1, 3, 50]], 0, 3, 0), 90, "only the direct train"),
    ((3, [[0, 1, 5]], 0, 2, 3), -1, "no train goes to station 2"),
]
edges = [((1, [], 0, 0, 0), "single"), ((2, [[0, 1, 3], [1, 0, 3]], 1, 1, 2), "already-there"), ((3, [[0, 1, 1], [1, 2, 1]], 0, 2, 0), "one-too-many"), ((3, [[0, 1, 1], [1, 2, 1], [0, 2, 9]], 0, 2, 1), "boundary"), ((2, [[0, 1, 9], [0, 1, 4]], 0, 1, 0), "parallel"), ((5, [[0, 1, 1], [1, 2, 1], [2, 3, 1], [0, 2, 5], [3, 4, 1]], 0, 4, 2), "cheap-but-late")]
def gen(rng):
    n = rng.randint(2, 6)
    return (n, [[rng.randrange(n), rng.randrange(n), rng.randint(1, 9)] for _ in range(rng.randint(1, 10))], rng.randrange(n), rng.randrange(n), rng.randint(0, 3))
def big(rng, n):
    return (n, [[rng.randrange(n), rng.randrange(n), rng.randint(1, 1000)] for _ in range(8 * n)], 0, n - 1, 10)
sizes = [100, 300, 900]
```
