---
id: warehouse-walk
title: Shortest way through the warehouse
level: 2
concepts: [bfs, grids]
lookalikes: [dfs, dp-grid, greedy]
tier: core
minutes: 20
signature: def fewest_steps(plan: list[str]) -> int:
tell: "Fewest steps" on a grid where every step costs the same.
transfer: false
related: [damp-spreads, gentlest-climb]
---
# Statement
A picker stands in a warehouse and has to reach a parcel. The plan of the warehouse has one character per square: `S` is the picker, `P` is the parcel, `#` is a shelf and `.` is free floor. One step leads to the next square up, down, left or right. Shelves cannot be crossed.

Return the fewest steps to the parcel, or `-1` if it cannot be reached.

# Constraints
- 1 ≤ rows, columns ≤ 300
- There is exactly one `S` and exactly one `P`
- All rows have the same length

# Hints
1. Which squares can the picker reach with exactly one step? And with exactly two?
2. If a square can be reached in 5 steps, is it ever useful to reach it again in 9?
3. Explore the floor in rings: first everything at distance 1, then distance 2, and so on. The first ring that contains the parcel is the answer.
4. A queue does this for you. Take the square that has waited longest and add its unseen neighbours at the back, one step further away.

# Coach
## Which method guarantees the fewest steps here?
- ( ) Depth-first search, stopping at the parcel :: It finds some way, perhaps a long detour through the whole hall.
- (x) Breadth-first search :: Every step costs the same, and squares are settled in order of distance. The first arrival is the shortest.
- ( ) Always stepping towards the parcel :: A shelf in the way may force you to walk away from the parcel first.

## Could you compute this as a table, using only the squares above and to the left?
- ( ) Yes, like other grid path problems :: That works when moves lead only down and right. Here the way may lead up or left.
- ( ) Yes, if you fill the table twice :: A winding corridor can need any number of passes.
- (x) No, the dependencies go in circles :: Each square depends on all four neighbours, so there is no fixed filling order. The distance itself provides the order.

## How many squares are put into the queue in total?
- (x) Each square at most once :: It is marked when it is added. For 300 × 300 squares that is 90,000 entries.
- ( ) Up to four times each, once per neighbour :: That would happen if squares were marked only on leaving the queue.
- ( ) As many as there are routes :: Routes are exponentially many. The point of the method is to look at squares and not at routes.

# Brute
time: O(3ˢ) for s free squares
space: O(s)
Try every route that visits no square twice, and keep the shortest. The number of such routes explodes on open floor: from the corner of an empty 6 × 6 hall to the opposite corner there are already 1,262,816.

```python
def fewest_steps(plan):
    rows, cols = len(plan), len(plan[0])
    start = next((r, c) for r in range(rows) for c in range(cols)
                 if plan[r][c] == "S")
    best = [-1]
    used = {start}

    def walk(r, c, steps):
        if plan[r][c] == "P":
            if best[0] == -1 or steps < best[0]:
                best[0] = steps
            return
        for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
            if (0 <= x < rows and 0 <= y < cols
                    and plan[x][y] != "#" and (x, y) not in used):
                used.add((x, y))
                walk(x, y, steps + 1)
                used.remove((x, y))

    walk(*start, 0)
    return best[0]
```

# Optimal
time: O(rows × cols)
space: O(rows × cols)
Breadth-first search from the picker. `dist` stores the number of steps and also tells which squares have been seen. The search ends when the parcel is taken from the queue.

```python
from collections import deque

def fewest_steps(plan):
    rows, cols = len(plan), len(plan[0])
    start = next((r, c) for r in range(rows) for c in range(cols)
                 if plan[r][c] == "S")
    dist = {start: 0}
    queue = deque([start])
    while queue:
        r, c = queue.popleft()
        if plan[r][c] == "P":
            return dist[r, c]
        for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
            if (0 <= x < rows and 0 <= y < cols
                    and plan[x][y] != "#" and (x, y) not in dist):
                dist[x, y] = dist[r, c] + 1
                queue.append((x, y))
    return -1
```

# Idiomatic
time: O(rows × cols)
space: O(rows × cols)
Work with whole rings as sets. `free` holds the squares nobody has reached, so bounds, shelves and seen squares are one test. The ring number is the answer.

```python
def fewest_steps(plan):
    where = {(r, c): square for r, row in enumerate(plan)
             for c, square in enumerate(row) if square != "#"}
    start = next(p for p in where if where[p] == "S")
    goal = next(p for p in where if where[p] == "P")
    free = set(where) - {start}
    ring, steps = {start}, 0
    while ring:
        if goal in ring:
            return steps
        near = {p for r, c in ring for p in
                ((r+1, c), (r-1, c), (r, c+1), (r, c-1))}
        ring = near & free
        free -= ring
        steps += 1
    return -1
```

# Correctness
**Claim.** Squares leave the queue in order of their distance, and `dist` is the true distance.

By induction over the distance d: suppose all squares at distance at most d have the right value and stand in the queue before all others. A square at distance d + 1 has a neighbour at distance d. When the first such neighbour is settled, the square is still unseen, because no nearer square touches it, so it receives d + 1 and goes to the back, behind all squares at distance d. So the claim holds for d + 1.

If the parcel is never reached, the queue runs empty after all squares connected to the start have been settled. Then no way exists.

# Wrong turns
- Returning the first route found by a depth-first search. In an open 2 × 2 hall it may take 3 steps to a neighbour that is 1 step away.
- Filling a table from the top left with "1 + the smaller of upper and left". It fails when the way leads up.
- Counting the squares of the route instead of the steps. A route over n squares has n − 1 steps.

# Interview
- How do you return the route itself? => Store for every square the one it was discovered from, walk back from the parcel and reverse the list.
- What if there are several parcels and you want the nearest one? => Nothing changes: stop at the first parcel that leaves the queue.
- What if crossing a wet square costs 3 instead of 1? => The costs differ, so use Dijkstra with a heap.

# Edge cases
- The parcel is next to the picker: 1.
- The parcel is walled in: -1.
- The way leads away from the parcel first.
- A single row.

# Bug
tag: wrong-order
`pop()` takes the newest square, not the oldest. The queue has become a stack and the search a depth-first one. The marks are set at the first arrival, but that arrival may come from a long detour.

```python
from collections import deque

def fewest_steps(plan):
    rows, cols = len(plan), len(plan[0])
    start = next((r, c) for r in range(rows) for c in range(cols)
                 if plan[r][c] == "S")
    dist = {start: 0}
    queue = deque([start])
    while queue:
        r, c = queue.pop()
        if plan[r][c] == "P":
            return dist[r, c]
        for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
            if (0 <= x < rows and 0 <= y < cols
                    and plan[x][y] != "#" and (x, y) not in dist):
                dist[x, y] = dist[r, c] + 1
                queue.append((x, y))
    return -1
```

# Tests
```tests
entry = "fewest_steps"
examples = [
    ((["S.#", "..#", "#.P"],), 4, "down, right, down, right"),
    ((["S#P"],), -1, "the shelf blocks the only way"),
    ((["S#.", ".#P", "..."],), 5, "down twice, right twice, up once"),
]
edges = [((["SP"],), "adjacent"), ((["P..S"],), "one-row"), ((["P", ".", "S"],), "one-column"), ((["#P#", "###", ".S."],), "walled-in"), ((["S...", ".##.", ".#P.", "...."],), "around"), ((["P#...", ".#.#.", "...#S"],), "away-first")]
def gen(rng):
    r, c = rng.randint(1, 4), rng.randint(2, 4)
    cells = [rng.choice("...#") for _ in range(r * c)]
    i, j = rng.sample(range(r * c), 2)
    cells[i], cells[j] = "S", "P"
    return (["".join(cells[k * c:k * c + c]) for k in range(r)],)
def big(rng, n):
    rows = [[("#" if rng.random() < 0.1 else ".") for _ in range(n)] for _ in range(n)]
    rows[0][0], rows[n - 1][n - 1] = "S", "P"
    rows[0][1] = rows[1][0] = rows[1][1] = "."
    return (["".join(r) for r in rows],)
sizes = [12, 40, 120]
```
