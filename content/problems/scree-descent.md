---
id: scree-descent
title: Down the scree
level: 2
concepts: [dp-grid, dp-space]
lookalikes: [greedy, dijkstra, prefix-sums]
tier: core
minutes: 20
signature: def scree_descent(effort: list[list[int]]) -> int:
tell: One cell per row, neighbouring rows are linked by at most one column, and the total should be smallest.
transfer: false
related: [crate-robot]
---
# Statement
A slope is mapped as a grid. Crossing the cell in row `r`, column `c` takes `effort[r][c]`. A hiker starts on any cell of the top row and wants to reach any cell of the bottom row.

Each step leads to the next row, either straight down or diagonally by one column to the left or right.

Return the smallest total effort, counting the first and the last cell.

# Constraints
- 1 ≤ rows, columns ≤ 250
- 0 ≤ effort[r][c] ≤ 1,000

# Hints
1. The hiker has arrived at a cell in row 5. From which cells of row 4 could she have come?
2. Let `best` hold the least effort to reach each cell of one row. How do you get the next row from it?
3. The start is free and the end is free. What does that mean for the first row, and for the final answer?
4. At the left and right edge one of the three neighbours is missing. A border with infinity saves the special cases.

# Coach
## Always stepping onto the easiest of the three cells below is quick. Where does it fail?
- ( ) Nowhere, every step is as cheap as possible :: Each step is cheap, but it also decides which cells can be reached later.
- (x) When a cheap cell leads into an expensive area :: In the last cells before a boulder field, saving 1 now can cost 100 in the next row.
- ( ) Only when efforts are 0 :: Zeros make no difference to the argument.

## Which summary of the way so far is sufficient?
- (x) The current cell :: Everything that follows depends only on the row and column. Of all ways to this cell, only the cheapest is worth keeping.
- ( ) The current cell and the cell before :: No rule limits turning, so the previous cell has no influence.
- ( ) The current row and the effort so far :: Without the column you do not know which cells can be reached next.

## Where is the answer in the finished table?
- ( ) In the bottom right cell :: That would be the least effort for ending exactly there. The hiker may end anywhere in the last row.
- ( ) In the smallest cell of the table :: That could be a cell near the top. The route would not be finished.
- (x) In the smallest cell of the last row :: All cells of the last row are allowed ends.

# Brute
time: O(columns · 3^rows)
space: O(rows)
Start at every cell of the top row and follow all three directions. Routes that meet in a cell solve the rest of the slope again each time.

```python
def scree_descent(effort):
    rows, cols = len(effort), len(effort[0])
    def least(r, c):
        if c < 0 or c == cols:
            return float("inf")
        if r == rows - 1:
            return effort[r][c]
        below = min(least(r + 1, c + d) for d in (-1, 0, 1))
        return effort[r][c] + below
    return min(least(0, c) for c in range(cols))
```

# Optimal
time: O(rows · columns)
space: O(columns)
Keep the least effort for each cell of the current row. A cell in the next row adds its own effort to the smallest of its up to three predecessors. The slices at the edges are cut off automatically.

```python
def scree_descent(effort):
    best = effort[0][:]
    for row in effort[1:]:
        following = []
        for c, x in enumerate(row):
            above = best[max(0, c - 1):c + 2]
            following.append(x + min(above))
        best = following
    return min(best)
```

# Idiomatic
time: O(rows · columns)
space: O(columns)
With infinity on both sides, every cell has exactly three predecessors. Zipping three shifted copies of the row lines them up without any index.

```python
def scree_descent(effort):
    inf = float("inf")
    best = effort[0]
    for row in effort[1:]:
        padded = [inf, *best, inf]
        best = [x + min(three) for x, three in
                zip(row, zip(padded, padded[1:], padded[2:]))]
    return min(best)
```

# Correctness
**Invariant.** After row r, `best[c]` is the least effort of a route that starts anywhere in the top row and ends at (r, c).

For the top row this is the cell itself. A route to (r, c) comes from one of the up to three cells above. Its beginning must be a cheapest route to that cell, otherwise exchanging it would make the whole cheaper. So the smallest predecessor plus the cell's own effort is right. Every complete route ends in some cell of the last row, so the minimum of that row is the answer.

# Wrong turns
- Choosing the cheapest next cell each time.
- Reading `best[c - 1]` for c = 0. In Python this is the last cell of the row, and the hiker jumps across the slope.
- Writing into the same row while reading it. Cell c + 1 would then see the new value of cell c.

# Interview
- How do you return the route? => Keep all rows, start at the smallest cell of the last one and walk up, each time to the predecessor that explains the value.
- What if two hikers go down and must not use the same cell? => The state becomes the pair of columns, row by row. That is rows · columns² states with 9 transitions.
- What if she may also move sideways? => Within a row, cells then depend on each other in both directions. Two sweeps per row, left to right and back, solve it for non-negative efforts.

# Edge cases
- One row: the smallest cell.
- One column: the sum of the column.
- All cells equal.
- The cheapest route runs along the edge.

# Bug
tag: boundary
The left neighbour is read without a check. For the first column, index −1 wraps round to the last column, so routes appear that jump from one side of the slope to the other.

```python
def scree_descent(effort):
    best = effort[0][:]
    cols = len(best)
    for row in effort[1:]:
        following = []
        for c, x in enumerate(row):
            above = min(best[c - 1], best[c])
            if c + 1 < cols:
                above = min(above, best[c + 1])
            following.append(x + above)
        best = following
    return min(best)
```

# Tests
```tests
entry = "scree_descent"
examples = [
    (([[2, 1, 3], [6, 5, 4], [7, 8, 9]],), 13, "1 + 5 + 7"),
    (([[9, 9, 1], [1, 9, 9], [1, 9, 9]],), 11, "1 + 9 + 1. The 1s on the left cannot be reached directly from the 1 on the right."),
    (([[5, 3, 8]],), 3, "One row"),
]
edges = [(([ [4] ],), "single"), (([[1], [2], [3]],), "one-column"), (([[7, 7], [7, 7]],), "all-equal"), (([[0, 0, 0], [0, 0, 0]],), "zeros"), (([[1, 9, 9, 9], [9, 9, 9, 1]],), "far-apart")]
def gen(rng):
    r, c = rng.randint(1, 5), rng.randint(1, 5)
    return ([[rng.randint(0, 9) for _ in range(c)] for _ in range(r)],)
def big(rng, n):
    return ([[rng.randint(0, 1000) for _ in range(n)] for _ in range(n)],)
sizes = [13, 70, 250]
```
