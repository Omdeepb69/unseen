---
id: rain-map
title: Rain over a rectangle
level: 3
concepts: [prefix-sums]
lookalikes: [grids, segment-trees, dp-grid]
tier: interview
minutes: 30
signature: class RainMap:\n    def __init__(self, grid: list[list[int]]):\n        pass\n\n    def total(self, top: int, left: int, bottom: int, right: int) -> int:\n        pass
tell: Many questions about sums of rectangles, and the grid never changes in between.
transfer: false
related: [crew-roster, exact-runs]
---
# Statement
A weather service divides a region into a grid. `grid[r][c]` is the rain that fell on cell (r, c).

Write a class `RainMap` that is built once from the grid. Its method `total(top, left, bottom, right)` returns the rain that fell on the rectangle from row `top` to row `bottom` and from column `left` to column `right`, **all included**.

Thousands of people ask at the same time, so `total` must not get slower for larger rectangles.

# Constraints
- 1 ≤ rows, columns ≤ 1,000
- 0 ≤ grid[r][c] ≤ 10,000
- 0 ≤ top ≤ bottom < rows, 0 ≤ left ≤ right < columns
- Up to 100,000 calls of `total`

# Hints
1. How would you answer such questions for a single row, without adding up the cells each time?
2. Running sums per row reduce a question to one step per row. Can the rows be summed up in advance as well?
3. Let S[r][c] be the rain on all cells above row r and left of column c. How do you express the rectangle by such corner blocks?
4. Take the big block, remove the part above and the part to the left. Which cells have now been removed twice?

# Coach
## The grid never changes. What does that allow?
- ( ) Sorting the cells :: Sorting would destroy the positions, and the rectangle is described by positions.
- ( ) Keeping only the largest values of each row :: A sum needs all cells of the rectangle.
- (x) Doing the shared work once, in advance :: All overlapping rectangles use the same partial sums.

## Big block minus the part above minus the part to the left. What is wrong with this?
- (x) The top left was subtracted twice :: It belongs to the part above and to the part on the left. Add it back once.
- ( ) Nothing, that is already the answer :: Try a grid of ones: rows 1 to 1, columns 1 to 1. 4 − 2 − 2 gives 0, not 1.
- ( ) The row `bottom` is missing :: The big block goes up to and including `bottom` if you use `bottom + 1` as its border.

## Why does the table get an extra row and column of zeros?
- ( ) To make it square :: The table is as rectangular as the grid.
- (x) To avoid special cases at the edge :: "Everything above row 0" is an empty block, and its sum is 0.
- ( ) Because positions in Python lists begin at 1 :: They begin at 0. The extra row stands for "no rows yet".

# Brute
time: O(rows · columns) per question
space: O(1) besides the grid
Add up the cells of the rectangle for each question. Nothing has to be prepared, and overlapping rectangles repeat almost everything.

```python
class RainMap:
    def __init__(self, grid):
        self.grid = grid

    def total(self, top, left, bottom, right):
        rain = 0
        for r in range(top, bottom + 1):
            for c in range(left, right + 1):
                rain += self.grid[r][c]
        return rain
```

# Optimal
time: O(rows · columns) once, O(1) per question
space: O(rows · columns)
`S[r][c]` is the sum of the first r rows and first c columns. A new entry is the entry above it plus the running sum of the current row. A question combines four entries: big block, minus above, minus left, plus the corner that was removed twice.

```python
class RainMap:
    def __init__(self, grid):
        width = len(grid[0])
        self.S = S = [[0] * (width + 1)]
        for row in grid:
            above, line, run = S[-1], [0], 0
            for c in range(width):
                run += row[c]                    # this row so far
                line.append(above[c + 1] + run)
            S.append(line)

    def total(self, top, left, bottom, right):
        S = self.S
        return (S[bottom + 1][right + 1] - S[top][right + 1]
                - S[bottom + 1][left] + S[top][left])
```

# Idiomatic
time: O(rows · columns) once, O(1) per question
space: O(rows · columns)
Take running sums along each row with `accumulate`, then add the row above element by element.

```python
from itertools import accumulate

class RainMap:
    def __init__(self, grid):
        self.S = [[0] * (len(grid[0]) + 1)]
        for row in grid:
            runs = accumulate(row, initial=0)
            self.S.append([a + b for a, b in zip(self.S[-1], runs)])

    def total(self, top, left, bottom, right):
        low, high = self.S[top], self.S[bottom + 1]
        return high[right + 1] - high[left] - low[right + 1] + low[left]
```

# Correctness
**The table.** After row r has been read, `S[r+1][c]` is the sum of the first c cells in each of the rows 0 to r. The entry above covers rows 0 to r − 1, and the running sum covers row r.

**The question.** Count how often each cell of the big block `S[bottom+1][right+1]` is used. A cell inside the rectangle is counted once. A cell only above it, or only to the left of it, is added once and subtracted once. A cell above **and** to the left is added, subtracted twice, and added again. So exactly the rectangle remains.

# Wrong turns
- Subtracting `S[bottom][...]` or `S[top + 1][...]`. The rule is the same as for slices: the start as it is, the end plus one.
- Building the first row with `[[0] * w] * h` and then changing it. All rows are then the same list.
- Storing sums per row only. That is one step per row for each question, which is fine for flat rectangles and slow for tall ones.

# Interview
- What if cells change between questions? => One change affects up to all entries of S. A two-dimensional Fenwick tree does both in O(log rows · log columns).
- Can you use it to find the rectangle with the largest sum? => Yes. Fix two rows, treat the columns between them as one line, and look for the best stretch there. That is O(rows² · columns).
- How large do the numbers get? => 1,000 × 1,000 × 10,000 = 10,000,000,000. In Python that is no issue, but a 32-bit integer overflows.

# Edge cases
- A rectangle of a single cell.
- The whole grid.
- A grid with one row or one column.
- Rectangles that touch row 0 or column 0.

# Bug
tag: off-by-one
The formula uses `bottom` and `right` as borders of the big block, but the table counts "the first r rows". The last row and the last column of the rectangle are missing.

```python
class RainMap:
    def __init__(self, grid):
        self.S = S = [[0] * (len(grid[0]) + 1)]
        for row in grid:
            line, run = [0], 0
            for c, x in enumerate(row):
                run += x
                line.append(S[-1][c + 1] + run)
            S.append(line)

    def total(self, top, left, bottom, right):
        S = self.S
        return (S[bottom][right] - S[top][right]
                - S[bottom][left] + S[top][left])
```

# Tests
```tests
entry = "RainMap"
kind = "class"
examples = [
    ((["RainMap", "total", "total"], [[[[1, 2, 3], [4, 5, 6], [7, 8, 9]]], [1, 1, 2, 2], [0, 0, 0, 2]]), [None, 28, 6], "5 + 6 + 8 + 9 = 28, then the first row"),
    ((["RainMap", "total"], [[[[4, 0], [1, 3]]], [0, 0, 1, 1]]), [None, 8], "the whole grid"),
]
edges = [((["RainMap", "total"], [[[ [7] ]], [0, 0, 0, 0]]), "single"), ((["RainMap", "total", "total"], [[[[1, 2, 3, 4]]], [0, 1, 0, 2], [0, 3, 0, 3]]), "one-row"), ((["RainMap", "total", "total"], [[[[1], [2], [3]]], [1, 0, 2, 0], [0, 0, 1, 0]]), "one-column"), ((["RainMap", "total"], [[[[0, 0], [0, 0]]], [0, 0, 1, 1]]), "zeros")]
def _ask(rng, h, w):
    t, b = sorted((rng.randrange(h), rng.randrange(h)))
    l, r = sorted((rng.randrange(w), rng.randrange(w)))
    return [t, l, b, r]
def _make(rng, h, w, q):
    grid = [[rng.randint(0, 9) for _ in range(w)] for _ in range(h)]
    return (["RainMap"] + ["total"] * q, [[ grid ]] + [_ask(rng, h, w) for _ in range(q)])
def gen(rng):
    return _make(rng, rng.randint(1, 5), rng.randint(1, 5), 4)
def big(rng, n):
    ops, params = _make(rng, 160, 160, 0)
    for _ in range(n):
        ops.append("total")
        params.append([rng.randint(0, 40), rng.randint(0, 40), rng.randint(120, 159), rng.randint(120, 159)])
    return (ops, params)
sizes = [500, 1500, 4500]
```
