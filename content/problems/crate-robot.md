---
id: crate-robot
title: The crate robot
level: 2
concepts: [dp-grid, dp-transitions]
lookalikes: [backtracking, bfs, combinatorics]
tier: core
minutes: 20
signature: def crate_robot(floor: list[list[int]]) -> int:
tell: Count routes in a grid where every move goes right or down, so no cell is ever visited twice.
transfer: false
related: [scree-descent, solar-patch]
---
# Statement
A robot stands in the top left corner of a warehouse floor. It can roll one cell to the **right** or one cell **down**. Cells with a 1 are blocked by crates, cells with a 0 are free.

Return the number of different routes to the bottom right corner, **modulo 1,000,000,007**. If the first or the last cell is blocked, there is no route.

# Constraints
- 1 ≤ rows, columns ≤ 300
- floor[r][c] is 0 or 1

# Hints
1. From which cells can the robot enter a given cell?
2. The routes to a cell split into those that come from above and those that come from the left. What do you do with the two numbers?
3. A blocked cell has 0 routes. If you store that 0, no other special case is needed.
4. Be careful with the first row: a crate there cuts off everything to its right.

# Coach
## Many routes run through one cell. What do they share?
- (x) Everything that happens after it :: The remaining routes depend only on the cell. So count the routes per cell instead of following each route.
- ( ) The number of right moves is the only thing they share :: They do share it, since it follows from the column. But the important point is the common future.
- ( ) Nothing, each route is separate :: Then you would list them one by one. An empty 20 × 20 floor has more than 35 billion.

## What value does a blocked cell get?
- ( ) −1, to mark it :: A mark is added to the neighbours like a number and spoils their counts.
- (x) 0, because no route ends there :: This follows directly from the meaning of the cell. The neighbours then add 0 and nothing special has to be done.
- ( ) The value of its neighbour, because the robot goes round it :: Going round is already covered by the routes through other cells.

## Is it right to set the first row to 1 before starting?
- ( ) Yes, there is one way to move right :: Only until the first crate. Behind it no cell of the first row can be reached.
- ( ) No, it should be 1, 2, 3 and so on :: There is only one way along the top row.
- (x) Only if the row has no crate :: After the first crate, all cells to the right have 0 routes.

# Brute
time: O(2^(rows + columns))
space: O(rows + columns)
Follow every route. From each free cell, add the routes of the right and the lower neighbour. The same cell is counted again for every route that reaches it.

```python
def crate_robot(floor):
    rows, cols = len(floor), len(floor[0])
    def routes(r, c):
        if r == rows or c == cols or floor[r][c]:
            return 0
        if r == rows - 1 and c == cols - 1:
            return 1
        return routes(r + 1, c) + routes(r, c + 1)
    return routes(0, 0) % 1_000_000_007
```

# Optimal
time: O(rows · columns)
space: O(columns)
Keep one row of counts. Before the update, `ways[c]` holds the count of the cell above. Adding `ways[c - 1]`, which is already updated, brings in the routes from the left. A crate sets the cell to 0.

```python
def crate_robot(floor):
    mod = 1_000_000_007
    ways = [0] * len(floor[0])
    ways[0] = 1
    for row in floor:
        for c, blocked in enumerate(row):
            if blocked:
                ways[c] = 0
            elif c > 0:
                ways[c] = (ways[c] + ways[c - 1]) % mod
    return ways[-1]
```

# Idiomatic
time: O(rows · columns)
space: O(rows · columns)
A full table with a border of zeros. Every cell uses the same formula, and the single 1 above the start lets the robot in.

```python
def crate_robot(floor):
    mod = 1_000_000_007
    above = [0, 1] + [0] * (len(floor[0]) - 1)
    for row in floor:
        here = [0]
        for up, blocked in zip(above[1:], row):
            here.append(0 if blocked else (here[-1] + up) % mod)
        above = here
    return above[-1]
```

# Correctness
Induction in reading order. The start has one route, or none if it is blocked. A route to any other free cell ends with a move from above or from the left. These two groups have no route in common, and extending each route to such a neighbour by one move gives a route to the cell. So the count is the sum of the two, where cells outside the floor and blocked cells have 0. When a cell is computed, the cell above and the cell to the left are already final.

# Wrong turns
- Filling the first row and column with 1 without looking for crates.
- Using the formula with factorials for free grids. One crate makes it wrong.
- Checking the last cell but not the first. If the start is blocked, the answer is 0.

# Interview
- What if diagonal moves are allowed too? => Add the cell above-left. In the one-row version, save its old value before overwriting it.
- What if one crate may be pushed aside? => Add a second layer: routes that have used the push and routes that have not.
- What if the robot may move in all four directions? => Then a cell can be visited twice, the counts depend on each other in circles, and the question itself changes.

# Edge cases
- A single free cell: one route.
- A single blocked cell: none.
- One row with a crate in the middle.
- The target is walled in.

# Bug
tag: wrong-init
The first row and column are filled with 1 in advance. A crate in the first row does not stop the cells behind it, so the robot seems to drive through it.

```python
def crate_robot(floor):
    mod = 1_000_000_007
    rows, cols = len(floor), len(floor[0])
    if floor[0][0]:
        return 0
    ways = [[1] * cols for _ in range(rows)]
    for r in range(1, rows):
        for c in range(1, cols):
            if floor[r][c]:
                ways[r][c] = 0
            else:
                ways[r][c] = (ways[r - 1][c] + ways[r][c - 1]) % mod
    return ways[-1][-1]
```

# Tests
```tests
entry = "crate_robot"
examples = [
    (([[0, 0, 0], [0, 1, 0], [0, 0, 0]],), 2, "Round the crate, above or below"),
    (([[0, 1, 0], [0, 0, 0]],), 1, "Down first. The crate blocks the top row."),
    (([[0, 1], [1, 0]],), 0, "The start is walled in"),
]
edges = [(([ [0] ],), "single"), (([ [1] ],), "blocked-start"), (([[0, 0, 1, 0]],), "one-row"), (([[0, 0], [0, 1]],), "blocked-end"), (([[0], [0], [0]],), "one-column")]
def gen(rng):
    r, c = rng.randint(1, 5), rng.randint(1, 5)
    return ([[int(rng.random() < 0.2) for _ in range(c)] for _ in range(r)],)
def big(rng, n):
    return ([[0] * n for _ in range(n)],)
sizes = [14, 80, 300]
```
