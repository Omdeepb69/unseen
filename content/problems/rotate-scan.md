---
id: rotate-scan
title: The sideways scan
level: 2
concepts: [grids, pythonic]
lookalikes: [sort-keys, recursion, dp-grid]
tier: interview
minutes: 20
signature: def straighten(image: list[list[int]], turns: int) -> list[list[int]]:
tell: Turning only moves cells to new places, so the work is to say where each one comes from.
transfer: false
related: [spiral-mower, orchard-columns]
---
# Statement
A scanner saves a page as a grid of grey values. Pages are often fed in sideways. The operator presses a button that turns the picture by a quarter turn **clockwise**, and sometimes keeps the button pressed for a long time.

Return the picture after `turns` quarter turns. Leave `image` itself unchanged.

# Constraints
- 1 ≤ rows, columns ≤ 300
- 0 ≤ turns ≤ 1,000,000,000
- 0 ≤ image[r][c] ≤ 255

# Hints
1. Draw a grid with 2 rows and 3 columns and turn the paper. How many rows does it have now? Where did the first row go?
2. After how many quarter turns does the picture look as it did at the start?
3. Row c of the turned picture is an old column. Which one, and do you read it upwards or downwards?

# Coach
## The button was pressed 1,000,001 times. How many turns must you carry out?
- ( ) 1,000,001 :: It gives the right picture, after touching every cell a million times.
- ( ) 250,000 :: That is the number of full circles. Those are the ones you can skip.
- (x) 1 :: Four quarter turns change nothing, so only the remainder after dividing by 4 counts.

## The picture has R rows and C columns. After one clockwise turn, what is in its first row?
- ( ) The last column, read from top to bottom :: That is the first row after a turn in the other direction.
- ( ) The first column, read from top to bottom :: That swaps rows and columns. It is a mirror image and not a turn.
- (x) The first column, read from bottom to top :: The bottom left corner moves to the top left.

## The cell at (r, c) moves to which place?
- (x) (c, R - 1 - r) :: The old column becomes the new row. The old top row ends up on the right, so small r gives a large column.
- ( ) (C - 1 - c, r) :: That is a turn to the left.
- ( ) (c, r) :: That is the mirror at the diagonal, and is half of the job.

# Brute
time: O(turns · R · C)
space: O(R · C)
Do what the operator did: turn the picture once for every press, building a new grid each time.

```python
def straighten(image, turns):
    grid = [row[:] for row in image]
    for _ in range(turns):
        rows, cols = len(grid), len(grid[0])
        turned = [[0] * rows for _ in range(cols)]
        for r in range(rows):
            for c in range(cols):
                turned[c][rows - 1 - r] = grid[r][c]
        grid = turned
    return grid
```

# Optimal
time: O(R · C)
space: O(R · C)
Four quarter turns are a full circle, so `turns % 4` turns are enough. Each one places every cell at its new position. The new grid has as many rows as the old one had columns.

```python
def straighten(image, turns):
    grid = [row[:] for row in image]
    for _ in range(turns % 4):
        rows, cols = len(grid), len(grid[0])
        turned = [[0] * rows for _ in range(cols)]
        for r in range(rows):
            for c in range(cols):
                turned[c][rows - 1 - r] = grid[r][c]
        grid = turned
    return grid
```

# Idiomatic
time: O(R · C)
space: O(R · C)
A clockwise turn is two simple steps: turn the order of the rows around, then swap rows and columns. `zip(*rows)` does the swap.

```python
def straighten(image, turns):
    grid = [list(row) for row in image]
    for _ in range(turns % 4):
        grid = [list(row) for row in zip(*grid[::-1])]
    return grid
```

# Correctness
One turn sends (r, c) to (c, R - 1 - r) in a grid with C rows and R columns. A second turn sends that to (R - 1 - r, C - 1 - c), and two more bring it back to (r, c). So four turns change nothing, and `turns` and `turns % 4` give the same picture. Different old cells go to different new cells, so the new grid is filled completely and no value is overwritten.

# Wrong turns
- Creating the new grid with the old measurements. It works for squares and fails for every other picture.
- Swapping rows and columns only. The text then reads as in a mirror.
- Making the new grid with `[[0] * rows] * cols`: all rows are the same list.

# Interview
- Can you turn a square picture without a second grid? => Yes. Swap the cells across the diagonal in place, then reverse every row. Or move the cells in groups of four, ring by ring.
- How do you turn to the left? => It equals three turns to the right. Directly: swap rows and columns, then turn the order of the rows around.
- Could you avoid moving anything? => Keep the picture and remember the number of turns. When somebody asks for a cell, work out where it is stored. That helps when pictures are turned often and read rarely.

# Edge cases
- 0 turns: an equal picture, but a new grid.
- One row becomes one column.
- One cell.
- `turns` is a large multiple of 4.

# Bug
tag: wrong-order
The new row is an old column read from top to bottom, which gives the picture mirrored at its diagonal. For `[[1, 2], [3, 4]]` it returns `[[1, 3], [2, 4]]` instead of `[[3, 1], [4, 2]]`.

```python
def straighten(image, turns):
    grid = [row[:] for row in image]
    for _ in range(turns % 4):
        rows, cols = len(grid), len(grid[0])
        grid = [[grid[r][c] for r in range(rows)] for c in range(cols)]
    return grid
```

# Tests
```tests
entry = "straighten"
examples = [
    (([[1, 2, 3], [4, 5, 6]], 1), [[4, 1], [5, 2], [6, 3]], "the bottom left corner moves to the top left"),
    (([[1, 2], [3, 4]], 2), [[4, 3], [2, 1]], "upside down"),
    (([[1, 2]], 5), [[1], [2]], "five turns are one turn"),
]
edges = [(([ [7] ], 3), "single"), (([[1, 2, 3]], 0), "no-turn"), (([[1], [2], [3]], 3), "one-column"), (([[1, 2], [3, 4], [5, 6]], 4), "full-circle")]
def gen(rng):
    rows, cols = rng.randint(1, 4), rng.randint(1, 4)
    return ([[rng.randint(0, 9) for _ in range(cols)] for _ in range(rows)], rng.randint(0, 9))
def big(rng, n):
    return ([[rng.randint(0, 255) for _ in range(20)] for _ in range(20)], n)
sizes = [2001, 20001, 200001]
```
