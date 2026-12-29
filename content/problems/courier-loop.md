---
id: courier-loop
title: The courier's round trip
level: 4
concepts: [dp-bitmask, bitmasks]
lookalikes: [greedy, mst, dijkstra]
tier: contest
minutes: 45
signature: def courier_loop(minutes: list[list[int]]) -> int:
tell: Visit everything once in the best order, with n so small that sets of places can be listed.
transfer: false
related: []
---
# Statement
A courier starts at the depot, place 0. She must visit every other place **exactly once** and return to the depot at the end. `minutes[a][b]` is the travel time from place a to place b. Because of one-way streets it can differ from `minutes[b][a]`.

Return the shortest total time of the round trip.

# Constraints
- 1 ≤ n ≤ 12, where n = len(minutes)
- 0 ≤ minutes[a][b] ≤ 1,000
- minutes[a][a] = 0

# Hints
1. There are 11 places besides the depot. How many orders is that? How many *sets* of places are there?
2. Two routes have visited the same places in different orders and stand at the same place now. Which one can you forget?
3. The state is the set of visited places and the current place. Represent the set as a number with one bit per place.
4. `best[mask][last]`: shortest route from the depot that visits exactly the places in `mask` and ends at `last`. Do not forget the way home at the end.

# Coach
## Two routes have visited {2, 5, 7}. One stands at 5, the other at 7. Can the slower one be dropped?
- ( ) Yes, both have the same places left :: The next leg starts at different places and takes different times.
- (x) No, their current places differ :: Only routes with the same set **and** the same current place have the same futures.
- ( ) Yes, if the difference is large enough :: There is no fixed amount that always makes it safe.

## Always drive to the nearest unvisited place. What is the weakness?
- ( ) It can visit a place twice :: The rule chooses only among unvisited places.
- ( ) It is too slow for 12 places :: It needs only n² steps. It is fast and wrong.
- (x) A far-off place may remain until the end :: Early savings are paid for later. The rule gives a route, but not the shortest one.

## How many steps does the table need for n = 12?
- (x) About 250,000 :: 2¹¹ sets of the other places, 11 possible last places, 11 possible next ones.
- ( ) About 40,000,000 :: That is 11!, the number of orders.
- ( ) About 144 :: n² would be enough only if the visited set did not matter.

# Brute
time: O(n!)
space: O(n)
Try every order of the other places and add up the legs. Orders that begin with the same places in a different sequence share nothing.

```python
from itertools import permutations

def courier_loop(minutes):
    best = float("inf")
    for order in permutations(range(1, len(minutes))):
        here = total = 0
        for place in order:
            total += minutes[here][place]
            here = place
        best = min(best, total + minutes[here][0])
    return best
```

# Optimal
time: O(2ⁿ · n²)
space: O(2ⁿ · n)
The depot does not need a bit, since every route starts there. Bit k stands for place k + 1. Go through the masks upwards: each route is extended by one unvisited place, which leads to a larger mask. At the end, add the way home from every possible last place.

```python
def courier_loop(minutes):
    n = len(minutes) - 1
    if n == 0:
        return 0
    inf = float("inf")
    best = [[inf] * n for _ in range(1 << n)]
    for k in range(n):
        best[1 << k][k] = minutes[0][k + 1]
    for mask in range(1, 1 << n):
        free = [k for k in range(n) if not mask >> k & 1]
        for last in range(n):
            so_far = best[mask][last]
            if so_far == inf:
                continue
            leg = minutes[last + 1]
            for k in free:
                total = so_far + leg[k + 1]
                if total < best[mask | 1 << k][k]:
                    best[mask | 1 << k][k] = total
    home = (best[-1][k] + minutes[k + 1][0] for k in range(n))
    return min(home)
```

# Idiomatic
time: O(2ⁿ · n²)
space: O(2ⁿ · n)
Top-down, with the question "how long is the rest?" When every place has been visited, the rest is the way home. Now the depot has a bit as well, and the empty case needs no special treatment.

```python
from functools import cache

def courier_loop(minutes):
    n = len(minutes)
    everything = (1 << n) - 1

    @cache
    def rest(mask, here):
        if mask == everything:
            return minutes[here][0]
        return min(minutes[here][k] + rest(mask | 1 << k, k)
                   for k in range(n) if not mask >> k & 1)

    return rest(1, 0)
```

# Correctness
**Claim.** When a mask is processed, `best[mask][last]` is the shortest time of a route from the depot that visits exactly the places in the mask and ends at `last`.

For a single place this is the direct leg. A route with more places has a second to last place p. Without its last leg it is a route for the smaller set that ends at p. It must be a shortest one, otherwise exchanging it would shorten the whole. The exchange is allowed because the same places are visited. Removing a bit makes the number smaller, so the smaller set was processed earlier.

A complete round trip visits all places, ends somewhere, and drives home. The minimum over all last places covers every trip.

# Wrong turns
- Remembering only the set and not the current place. The next leg is then unknown.
- Forgetting the way home. The best open route can end far from the depot.
- Building a minimum spanning tree. It connects all places cheaply but is not a route.

# Interview
- How do you return the order? => Store for each state the place before. Walk back from the best last place and remove its bit in each step.
- What if the route need not end at the depot? => Take the minimum of the last row without the way home.
- What if there are 100 places? => Exact tables are out of reach. Use a good heuristic: start with the nearest neighbour and improve the route by swapping legs, without a guarantee of the optimum.

# Edge cases
- Only the depot: 0.
- One other place: there and back.
- Different times in the two directions.
- All times 0.

# Bug
tag: missing-case
The way home is missing. The function finds the shortest route that ends anywhere, and this is often not the beginning of the shortest round trip.

```python
from functools import cache

def courier_loop(minutes):
    n = len(minutes)

    @cache
    def rest(mask, here):
        if mask == (1 << n) - 1:
            return 0
        return min(minutes[here][k] + rest(mask | 1 << k, k)
                   for k in range(n) if not mask >> k & 1)

    return rest(1, 0)
```

# Tests
```tests
entry = "courier_loop"
examples = [
    (([[0, 1, 9], [9, 0, 2], [3, 9, 0]],), 6, "0, 1, 2, 0 takes 1 + 2 + 3"),
    (([[0, 5], [7, 0]],), 12, "There and back"),
    (([[0, 2, 9, 4], [2, 0, 3, 8], [9, 3, 0, 1], [4, 8, 1, 0]],), 10, "0, 1, 2, 3, 0 takes 2 + 3 + 1 + 4"),
]
edges = [(([ [0] ],), "single"), (([[0, 0, 0], [0, 0, 0], [0, 0, 0]],), "zeros"), (([[0, 4, 4], [4, 0, 4], [4, 4, 0]],), "all-equal"), (([[0, 1, 50], [50, 0, 1], [1, 50, 0]],), "one-way")]
def gen(rng):
    n = rng.randint(1, 6)
    return ([[0 if a == b else rng.randint(1, 20) for b in range(n)] for a in range(n)],)
def big(rng, n):
    return ([[0 if a == b else rng.randint(1, 1000) for b in range(n)] for a in range(n)],)
sizes = [6, 9, 12]
```
