---
id: longest-descent
title: The longest descent
level: 4
concepts: [dag-paths, memoization, topological]
lookalikes: [dp-grid, dijkstra, dp-lis]
tier: interview
minutes: 35
signature: def longest_descent(height: list[list[int]]) -> int:
tell: Every step goes strictly down, so no route can return: the grid is a DAG and each cell needs one answer.
transfer: true
related: [gentlest-climb, kitchen-order]
---
# Statement
A ski area is surveyed as a grid of heights. A run starts at any cell and continues from cell to cell up, down, left or right on the map, always to a cell that is **strictly lower**.

Return the number of cells on the longest possible run.

# Constraints
- 1 ≤ rows, columns ≤ 200
- 0 ≤ height[r][c] ≤ 1,000,000

# Hints
1. Suppose you stand on a cell and know the longest run from each of its lower neighbours. What is the longest run from your cell?
2. Two different runs often pass through the same cell. Does the rest of the way depend on how you got there?
3. Can a run ever come back to a cell? What does that say about the graph of moves?
4. Compute each cell once, when all lower cells are done. Which order guarantees that?

# Coach
## Does the best way onwards from a cell depend on where you came from?
- ( ) Yes, you must not use visited cells again :: You cannot meet them anyway: every cell behind you is higher.
- (x) No, only on the cell itself :: All moves lead strictly down, so what lies behind never matters. One number per cell is enough.
- ( ) Yes, on the number of cells so far :: That number is added in front. It does not change which continuation is longest.

## In which order can the cells be computed?
- ( ) Row by row, from the top left :: A cell can depend on its right or lower neighbour, which would not be known yet.
- ( ) From the edge of the map inwards :: The height has nothing to do with the distance from the edge.
- (x) By height, lowest first :: A cell depends only on lower cells. After sorting, these are all finished.

## Why is a visited set not needed here, unlike in other grid walks?
- (x) Strictly falling moves cannot form a circle :: Each step lowers the height, so no cell can occur twice on a run.
- ( ) Because the grid is small :: With equal heights allowed, even a grid of two cells would loop for ever.
- ( ) Because each cell has only four neighbours :: Ordinary grids have the same four neighbours and do need one.

# Brute
time: exponential in the length of the runs
space: O(length of the longest run)
From every cell, try all runs. On an evenly sloping hillside there are two ways on from almost every cell, so the number of runs doubles with each step, and the same cells are computed over and over.

```python
def longest_descent(height):
    rows, cols = len(height), len(height[0])

    def run(r, c):
        best = 1
        for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
            if (0 <= x < rows and 0 <= y < cols
                    and height[x][y] < height[r][c]):
                best = max(best, 1 + run(x, y))
        return best

    return max(run(r, c) for r in range(rows) for c in range(cols))
```

# Optimal
time: O(s log s) for s cells
space: O(s)
Sort the cells by height. That is a topological order of the moves, read backwards: when a cell is computed, all lower cells are finished. Each cell takes the best value of its lower neighbours plus one.

```python
def longest_descent(height):
    rows, cols = len(height), len(height[0])
    cells = sorted((height[r][c], r, c)
                   for r in range(rows) for c in range(cols))
    run = [[1] * cols for _ in range(rows)]
    for h, r, c in cells:                # lowest first
        for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
            if (0 <= x < rows and 0 <= y < cols
                    and height[x][y] < h and run[x][y] >= run[r][c]):
                run[r][c] = run[x][y] + 1
    return max(map(max, run))
```

# Idiomatic
time: O(s log s)
space: O(s)
Take the brute-force function and add `@cache`. The recursion finds the right order by itself. The nesting can get as deep as the longest run, up to 40,000 cells here, so the function computes the cells from low to high first. Without that line, a long spiral would exceed the recursion limit.

```python
from functools import cache

def longest_descent(height):
    rows, cols = len(height), len(height[0])

    @cache
    def run(r, c):
        near = ((r+1, c), (r-1, c), (r, c+1), (r, c-1))
        return 1 + max((run(x, y) for x, y in near
                        if 0 <= x < rows and 0 <= y < cols
                        and height[x][y] < height[r][c]), default=0)

    cells = [(r, c) for r in range(rows) for c in range(cols)]
    cells.sort(key=lambda p: height[p[0]][p[1]])
    return max(run(r, c) for r, c in cells)
```

# Correctness
Draw an edge from each cell to every lower neighbour. Heights fall along every edge, so there is no circle and the graph is a DAG.

**Induction over the sorted order.** Suppose all lower cells have the right value. The longest run from a cell either consists of this cell alone, or goes on to a lower neighbour and continues there with the longest run from it. The loop takes the best of these possibilities. Equal cells do not depend on each other, so their order is irrelevant.

The longest run starts somewhere, so the answer is the maximum over all cells.

# Wrong turns
- Filling the table row by row, with only the upper and left neighbours. In `[[3, 2, 1]]` read from the left, the value of 3 is needed last, not first.
- Always going to the lowest neighbour. From 9 with the neighbours 1 and 8, the way over 8 may be much longer.
- Allowing equal heights. Then two equal cells depend on each other and the recursion never ends.

# Interview
- How do you return the run itself? => Store the best next cell for each cell, then follow it from the cell with the maximum.
- What if you may also move to equal heights, but use each cell once? => Then the graph has circles and the simple recurrence fails. Finding the longest path is hard in general.
- Can it be done without sorting? => Yes. Count the lower neighbours of each cell and peel off layer by layer, as in Kahn's algorithm. The number of layers is the answer, in O(s).

# Edge cases
- A single cell: 1.
- All heights equal: 1.
- A spiral that passes through every cell.
- One row, rising or falling.

# Bug
tag: greedy
The run always continues to the lowest neighbour. That loses height quickly and ends early. The longest run usually wants to lose as little height as possible, and not even that rule is always right: all lower neighbours have to be compared.

```python
def longest_descent(height):
    rows, cols = len(height), len(height[0])
    best = 1
    for r in range(rows):
        for c in range(cols):
            i, j, steps = r, c, 1
            while True:
                near = [(height[x][y], x, y) for x, y in
                        ((i+1, j), (i-1, j), (i, j+1), (i, j-1))
                        if 0 <= x < rows and 0 <= y < cols]
                if not near or min(near)[0] >= height[i][j]:
                    break
                _, i, j = min(near)
                steps += 1
            best = max(best, steps)
    return best
```

# Tests
```tests
entry = "longest_descent"
examples = [
    (([[9, 8, 1], [2, 7, 6], [3, 4, 5]],), 8, "9, 8, 7, 6, 5, 4, 3, 2 falls by one each time"),
    (([[5, 5], [5, 5]],), 1, "equal cells do not count as lower"),
    (([[1, 2, 3], [6, 5, 4]],), 6, "6, 5, 4, 3, 2, 1"),
]
edges = [(([[7,],],), "single"), (([[4, 3, 2, 1]],), "falling"), (([[1], [2], [3]],), "one-column"), (([[1, 9, 1], [9, 1, 9], [1, 9, 1]],), "chessboard"), (([[0, 0, 0], [0, 1, 0]],), "low-plain")]
def gen(rng):
    c = rng.randint(1, 4)
    top = rng.choice([3, 9, 30])
    return ([[rng.randint(0, top) for _ in range(c)] for _ in range(rng.randint(1, 4))],)
def big(rng, n):
    return ([[2 * n - r - c for c in range(n)] for r in range(n)],)
sizes = [12, 40, 110]
```
