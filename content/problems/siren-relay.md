---
id: siren-relay
title: The siren relay
level: 3
concepts: [dijkstra]
lookalikes: [bfs, mst, topological]
tier: interview
minutes: 25
signature: def all_alarmed(n: int, links: list[list[int]], start: int) -> int:
tell: A signal spreads over connections with different delays, and the arrival at the last station counts.
transfer: false
related: [damp-spreads, cheapest-with-few-changes, quiet-depot]
---
# Statement
Along a coast stand n warning towers, numbered 0 to n − 1. A link `[a, b, t]` means: when tower `a` sounds its siren, tower `b` hears it `t` seconds later and sounds its own at once. Links work in one direction only.

At second 0, tower `start` begins. Return the second at which the last tower sounds its siren. If some tower never does, return `-1`.

# Constraints
- 1 ≤ n ≤ 10,000
- 0 ≤ len(links) ≤ 50,000
- 0 ≤ t ≤ 1,000
- There may be several links from a to b with different delays

# Hints
1. A tower may hear the siren over several ways. Which one decides when it sounds?
2. So you need the shortest time from `start` to every tower. How do you combine these numbers into the answer?
3. Imagine you see the towers sound in the order of time. After the towers known so far, which one comes next, and why can nothing overtake it?
4. Keep all pending arrivals in a heap, ordered by time. Take the earliest. If this tower has not sounded yet, that is its time, and its links create new arrivals.

# Coach
## Tower 4 is reached after 9 seconds over one link and after 2 + 3 seconds over two. What counts?
- ( ) 9, because one link is more direct :: The number of links does not matter. A search by links would make exactly this mistake.
- (x) 5, the earliest arrival :: The tower sounds as soon as it hears the first siren.
- ( ) 14, since both have to arrive :: One siren is enough.

## What is the answer, once the time of every tower is known?
- ( ) The sum of all times :: The towers sound side by side, not one after another.
- ( ) The time of tower n − 1 :: The numbers say nothing about who is last.
- (x) The largest of these times :: The last tower to sound ends the process.

## Why may you fix the earliest arrival in the heap for good?
- (x) Every other way must still pass through a later arrival :: Delays are never negative, so a way through something later cannot be earlier.
- ( ) Because each tower has only one incoming link :: It can have many. That is why there are several arrivals for it.
- ( ) Because the heap is sorted :: A heap only delivers the smallest entry. That it is final follows from the delays.

# Brute
time: O(n × m) for m links
space: O(n)
Go through all links again and again and improve the arrival times until nothing changes. In a bad order of links, each pass brings the signal forward by one tower only.

```python
def all_alarmed(n, links, start):
    time = [float("inf")] * n
    time[start] = 0
    changed = True
    while changed:
        changed = False
        for a, b, t in links:
            if time[a] + t < time[b]:
                time[b] = time[a] + t
                changed = True
    last = max(time)
    return last if last < float("inf") else -1
```

# Optimal
time: O((n + m) log n)
space: O(n + m)
Dijkstra from `start`. Each tower gets its final time when it is first taken from the heap. The heap returns times in rising order, so the answer is the time of the last tower that is settled, provided all n have been.

```python
from heapq import heappush, heappop

def all_alarmed(n, links, start):
    graph = [[] for _ in range(n)]
    for a, b, t in links:
        graph[a].append((b, t))
    time = [float("inf")] * n
    time[start] = 0
    heap = [(0, start)]
    settled = last = 0
    while heap:
        now, v = heappop(heap)
        if now > time[v]:
            continue                 # an outdated arrival
        settled += 1
        last = now
        for w, t in graph[v]:
            if now + t < time[w]:
                time[w] = now + t
                heappush(heap, (now + t, w))
    return last if settled == n else -1
```

# Idiomatic
time: O((n + m) log m)
space: O(n + m)
A set of silent towers replaces the list of times. The heap may contain several arrivals per tower. Only the first one finds the tower still silent.

```python
from collections import defaultdict
from heapq import heappush, heappop

def all_alarmed(n, links, start):
    graph = defaultdict(list)
    for a, b, t in links:
        graph[a].append((b, t))
    silent = set(range(n))
    heap = [(0, start)]
    while heap:
        now, v = heappop(heap)
        if v not in silent:
            continue
        silent.remove(v)
        if not silent:
            return now
        for w, t in graph[v]:
            if w in silent:
                heappush(heap, (now + t, w))
    return -1
```

# Correctness
**Claim.** When a tower is taken from the heap with an entry that is not outdated, its time is the earliest possible.

Suppose there were an earlier way to tower v. It begins at `start`, which is settled, and ends at v, which is not. Consider the first tower u on it that is not settled. The tower before it is settled, and the link between them has been examined, so u is in the heap with a time that is at most its time on this way. Since delays are not negative, that is at most the total time of the way, and so smaller than the entry of v. Then u would have been taken first. Contradiction.

The maximum over all towers is the second at which the last one sounds.

# Wrong turns
- BFS over the links. It finds the way with the fewest links, not the fastest one.
- Returning the time of the last tower that was **pushed**. The order of pushing says nothing about the order of sounding.
- Storing the links in both directions.

# Interview
- How do you name the way the signal took to the last tower? => Store for each tower which one improved its time last, and walk back from the last tower to the start.
- What if there are several starting towers? => Push all of them with time 0.
- What if a delay can be negative? => Then settling is no longer safe. Use Bellman-Ford and watch out for negative cycles.

# Edge cases
- A single tower: 0.
- A tower without incoming links that is not the start: -1.
- Delays of 0.
- Several links between the same towers.

# Bug
tag: wrong-order
A tower gets its time when it is **first reached**, and later improvements are ignored. That is the BFS rule. It is right when all delays are equal. Here a direct slow link can be overtaken by a detour.

```python
from heapq import heappush, heappop

def all_alarmed(n, links, start):
    graph = [[] for _ in range(n)]
    for a, b, t in links:
        graph[a].append((b, t))
    time = {start: 0}
    heap = [(0, start)]
    while heap:
        now, v = heappop(heap)
        for w, t in graph[v]:
            if w not in time:
                time[w] = now + t
                heappush(heap, (now + t, w))
    return max(time.values()) if len(time) == n else -1
```

# Tests
```tests
entry = "all_alarmed"
examples = [
    ((4, [[0, 1, 4], [0, 2, 1], [2, 1, 2], [1, 3, 5]], 0), 8, "1 sounds at second 3 over tower 2, tower 3 at second 8"),
    ((3, [[0, 1, 2], [2, 1, 1]], 0), -1, "no link leads to tower 2"),
    ((3, [[1, 0, 7], [1, 2, 3]], 1), 7, "both hear tower 1 directly"),
]
edges = [((1, [], 0), "single"), ((2, [], 1), "no-links"), ((3, [[0, 1, 0], [1, 2, 0]], 0), "zero-delays"), ((2, [[0, 1, 9], [0, 1, 2], [0, 1, 5]], 0), "parallel"), ((4, [[0, 1, 1], [1, 2, 1], [2, 3, 1], [0, 3, 10], [3, 0, 1]], 0), "cycle"), ((2, [[0, 0, 5], [0, 1, 1]], 0), "self-link")]
def gen(rng):
    n = rng.randint(1, 6)
    links = [[rng.randrange(n), rng.randrange(n), rng.randint(0, 9)] for _ in range(rng.randint(0, 12))]
    if rng.random() < 0.6:
        links += [[v - 1, v, rng.randint(0, 9)] for v in range(1, n)]
    return (n, links, 0 if rng.random() < 0.6 else rng.randrange(n))
def big(rng, n):
    return (n, [[v - 1, v, 1] for v in range(n - 1, 0, -1)] + [[rng.randrange(n), rng.randrange(n), 1000] for _ in range(n)], 0)
sizes = [1000, 3000, 9000]
```
