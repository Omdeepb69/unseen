---
id: matching-tiles
title: Jumping on matching tiles
level: 4
concepts: [graph-modelling, bfs, hash-tables]
lookalikes: [dp-1d, two-pointers, greedy]
tier: interview
minutes: 35
signature: def fewest_jumps(tiles: list[int]) -> int:
tell: "Fewest moves" between positions of an array, with moves in both directions: the positions are vertices.
transfer: true
related: [one-letter-at-a-time, warehouse-walk]
---
# Statement
A row of floor tiles shows one number each. You stand on the first tile. With one jump you can get

- to the neighbouring tile on the left or on the right, or
- to any other tile that shows the same number as yours.

Return the fewest jumps to the last tile.

# Constraints
- 1 ≤ len(tiles) ≤ 50,000
- −1,000,000,000 ≤ tiles[i] ≤ 1,000,000,000

# Hints
1. Jumps can also lead backwards. Why does that rule out filling a table from left to right?
2. Every jump counts 1, and the fewest are wanted. Which search fits, and what are its vertices?
3. How do you find all tiles with the same number, without going through the whole row each time?
4. If all 50,000 tiles show the same number, every tile has 49,999 neighbours. Do you have to read this list again for the second tile that shows the number?

# Coach
## Why does "fewest jumps to i, from the values further left" fail?
- ( ) The table would be too large :: One number per tile is no problem.
- (x) The best way may come from the right :: You can jump past a tile and walk back. So tile i depends on tiles on both sides, and there is no fixed order.
- ( ) Jumps to the same number are not allowed there :: They could be entered in a table. The direction is the obstacle.

## All tiles show 7. How many edges does the graph have?
- ( ) About 100,000 :: That is the number of edges to neighbours.
- ( ) About 50,000 :: Each tile is joined with every other one of the same number, not only with the next one.
- (x) About 1,250,000,000 :: 50,000 × 49,999 / 2. Reading all these edges takes too long, although there are only 50,000 vertices.

## You have used the list of all sevens once. What do you do with it?
- (x) Empty it :: All its tiles have been reached now, with the same or a smaller distance. Reading it again finds nothing new.
- ( ) Keep it, since other sevens need it :: Another seven would only find tiles that are already marked.
- ( ) Remove only the current tile :: Then the next seven reads almost the entire list again, and the total stays quadratic.

# Brute
time: O(n²)
space: O(n)
Breadth-first search in which each tile looks through the entire row for equal numbers. The result is right, but if n tiles are taken from the queue, each one looks at n tiles.

```python
from collections import deque

def fewest_jumps(tiles):
    n = len(tiles)
    dist = {0: 0}
    queue = deque([0])
    while queue:
        i = queue.popleft()
        if i == n - 1:
            return dist[i]
        for j in range(n):
            if j not in dist and (abs(i - j) == 1
                                  or tiles[i] == tiles[j]):
                dist[j] = dist[i] + 1
                queue.append(j)
```

# Optimal
time: O(n)
space: O(n)
A dictionary leads from each number to its positions. When the first tile of a number is settled, all tiles with this number are reached. Then the list is removed with `pop`. So each position is read once from a list and twice as a neighbour.

```python
from collections import defaultdict, deque

def fewest_jumps(tiles):
    n = len(tiles)
    places = defaultdict(list)
    for i, x in enumerate(tiles):
        places[x].append(i)
    dist = [-1] * n
    dist[0] = 0
    queue = deque([0])
    while queue:
        i = queue.popleft()
        if i == n - 1:
            return dist[i]
        near = places.pop(tiles[i], [])      # used once only
        near += [i - 1, i + 1]
        for j in near:
            if 0 <= j < n and dist[j] == -1:
                dist[j] = dist[i] + 1
                queue.append(j)
```

# Idiomatic
time: O(n)
space: O(n)
Give each **number** its own vertex. A jump to an equal tile becomes two half steps: from the tile to its number and from there to any tile. Entering the number costs 1 and leaving it 0. That is 0-1 BFS, and the graph has only about 4n edges instead of n².

```python
from collections import defaultdict, deque

def fewest_jumps(tiles):
    n = len(tiles)
    places = defaultdict(list)
    for i, x in enumerate(tiles):
        places[x].append(i)
    settled = set()
    queue = deque([(0, 0, None)])        # jumps, tile, number
    while queue:
        jumps, i, x = queue.popleft()
        if (i, x) in settled:
            continue
        settled.add((i, x))
        if i is None:                    # leave a number: free
            queue.extendleft((jumps, j, None) for j in places[x])
            continue
        if i == n - 1:
            return jumps
        queue.append((jumps + 1, None, tiles[i]))
        for j in (i - 1, i + 1):
            if 0 <= j < n:
                queue.append((jumps + 1, j, None))
```

# Correctness
The tiles are vertices and the allowed jumps are edges. Every jump costs 1, so BFS gives the fewest jumps.

It remains to show that emptying a list loses nothing. Let i be the first tile with the number x that is settled, at distance d. At this moment, all tiles with the number x receive a distance of at most d + 1. Each further tile k with number x is settled later, so it has a distance of at least d, and through the list it could offer at most distance d + 1 or worse to tiles that already have at most d + 1. So there is nothing to improve.

# Wrong turns
- A table from left to right. For `[1, 2, 3, 4, 1, 5, 3]` the last tile is reached by 0 → 1 → 2 → 6, but for other rows the way leads back to the left.
- Always jumping as far to the right as possible. A short step to a neighbour may open a longer jump.
- Clearing only the marks and not the lists. On a row of equal numbers the time stays quadratic.

# Interview
- What if a jump to an equal tile costs 2 and a step costs 1? => Use Dijkstra, or give each number a vertex that is entered for 1 and left for 1, so that BFS works again.
- How do you return the jumps themselves? => Store for each tile the one it was reached from, and walk back.
- Is a search from both ends worth it? => On rows with many different numbers, yes. In the worst case nothing changes, since every tile is read once anyway.

# Edge cases
- A single tile: 0.
- First and last tile show the same number: 1.
- All numbers are different: n − 1.
- All numbers are equal.

# Bug
tag: wrong-direction
A table from left to right considers the left neighbour and equal tiles further left. It never considers coming from the right. If the best way jumps past a tile and then goes back, the value of that tile is too large, and so are all that depend on it.

```python
def fewest_jumps(tiles):
    dist = [0] * len(tiles)
    best = {tiles[0]: 0}
    for i in range(1, len(tiles)):
        dist[i] = dist[i - 1] + 1
        if tiles[i] in best:
            dist[i] = min(dist[i], best[tiles[i]] + 1)
        best[tiles[i]] = min(dist[i], best.get(tiles[i], dist[i]))
    return dist[-1]
```

# Tests
```tests
entry = "fewest_jumps"
examples = [
    (([5, 1, 9, 9, 5, 3, 1, 8],), 3, "0 to 1, over the ones to 6, then to 7"),
    (([4, 4, 4, 4, 2],), 2, "to the fourth tile, then one step"),
    (([1, 2, 3, 5, 4, 1, 6, 7, 8, 9, 4, 0],), 4, "over the ones to 5, back to 4, over the fours to 10, then one step"),
]
edges = [(([7],), "single"), (([3, 3],), "two-equal"), (([1, 2, 3, 4],), "all-different"), (([6, 1, 2, 3, 6],), "ends-equal"), (([1, 2, 7, 8, 1, 7, 3, 4],), "steps-between"), (([0, 1, 2, 3, 4, 5, 0, 9, 5, 8, 8, 4, 6],), "backwards")]
def gen(rng):
    return ([rng.randint(0, rng.choice([3, 6])) for _ in range(rng.randint(1, 12))],)
def big(rng, n):
    return ([7] * (n - 2) + [1, 2],)
sizes = [1000, 4000, 12000]
```
