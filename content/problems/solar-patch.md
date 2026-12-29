---
id: solar-patch
title: Room for a solar panel
level: 3
concepts: [dp-grid, dp-transitions]
lookalikes: [prefix-sums, monotonic-stack, sliding-window]
tier: interview
minutes: 30
signature: def solar_patch(roof: list[list[int]]) -> int:
tell: The largest full square in a grid, and a square is held together by three smaller squares.
transfer: false
related: [crate-robot]
---
# Statement
A roof is divided into square tiles. `roof[r][c]` is 1 if the tile gets sun all day, and 0 if a chimney shades it. A solar panel is a **square** of any size and may cover only sunny tiles.

Return the number of tiles covered by the largest possible panel, or 0 if there is no sunny tile.

# Constraints
- 1 ≤ rows, columns ≤ 300
- roof[r][c] is 0 or 1

# Hints
1. Describe a square by its bottom right corner. How large can the square be that ends at a given tile?
2. A 3 × 3 square that ends here contains 2 × 2 squares. Where do they end?
3. The square at (r, c) is limited by the squares ending above, to the left and diagonally above-left. Which of the three decides?
4. `side[r][c] = 1 + min(above, left, corner)` on a sunny tile, otherwise 0. The answer is the largest side, squared.

# Coach
## Which sentence makes a good state?
- ( ) The largest square in the first r rows and c columns :: That square may lie far away. It cannot be extended by the tile (r, c).
- (x) The side of the largest sunny square ending at (r, c) :: Now the new tile is part of the square, so the state can be built from its neighbours.
- ( ) The number of sunny tiles above and to the left :: A count says nothing about the shape.

## Above, left and corner have sides 3, 2 and 3. What is possible at a sunny tile?
- ( ) 4 :: A side of 4 would need a square of side 3 ending to the left, and there it is only 2.
- ( ) 2 :: The sunny tile adds one row and one column to a common 2 × 2 core.
- (x) 3 :: 1 + min(3, 2, 3). The smallest of the three is the limit, and the tile adds one.

## What is the final answer?
- (x) The largest side anywhere, squared :: A state "ending here" needs the best over all cells, and the question asks for tiles, not for the side.
- ( ) The cell in the bottom right corner :: It describes only squares that end there.
- ( ) The largest side :: A panel with side 3 covers 9 tiles.

# Brute
time: O(rows · columns · side³)
space: O(1)
For every tile as the top left corner, test squares of growing size, and check all tiles of each square again. Growth stops at the first shaded tile.

```python
def solar_patch(roof):
    rows, cols = len(roof), len(roof[0])
    best = 0
    for r in range(rows):
        for c in range(cols):
            size = 1
            while r + size <= rows and c + size <= cols and all(
                    roof[y][x] for y in range(r, r + size)
                    for x in range(c, c + size)):
                best = max(best, size)
                size += 1
    return best * best
```

# Optimal
time: O(rows · columns)
space: O(columns)
Store for each tile the side of the largest square that ends there. One row is enough: `side[c]` still holds the value from above, `side[c - 1]` the value from the left, and `corner` the old value that was overwritten one step earlier.

```python
def solar_patch(roof):
    side = [0] * (len(roof[0]) + 1)
    best = 0
    for row in roof:
        corner = 0
        for c, sunny in enumerate(row, 1):
            above = side[c]
            if sunny:
                side[c] = 1 + min(above, side[c - 1], corner)
                best = max(best, side[c])
            else:
                side[c] = 0
            corner = above
    return best * best
```

# Idiomatic
time: O(rows · columns)
space: O(rows · columns)
The full table with a border of zeros. This is the version to write first, and each cell can be printed and checked.

```python
def solar_patch(roof):
    rows, cols = len(roof), len(roof[0])
    side = [[0] * (cols + 1) for _ in range(rows + 1)]
    for r in range(rows):
        for c in range(cols):
            if roof[r][c]:
                side[r + 1][c + 1] = 1 + min(
                    side[r][c + 1], side[r + 1][c], side[r][c])
    return max(map(max, side)) ** 2
```

# Correctness
Let m be the smallest of the three neighbouring sides, and let the tile be sunny.

**A square of side m + 1 exists.** The squares of side m that end above, left and at the corner together cover the whole square of side m + 1, except for the tile itself, which is sunny.

**A larger one does not.** If a square of side k ends at the tile, then squares of side k − 1 end above, left and at the corner. So k − 1 ≤ m.

Hence the side is exactly m + 1. The largest square has some bottom right corner, so the maximum over all tiles finds it.

# Wrong turns
- Looking only at the tiles above and left. An L shape of sunny tiles round a shaded corner then counts as a square.
- Using `max` instead of `min`. One long side does not replace the other.
- Returning the side instead of the number of tiles.

# Interview
- What about the largest rectangle instead of a square? => The three neighbours are no longer enough, since width and height trade against each other. Keep column heights and use a monotonic stack for each row.
- How many sunny squares of any size are there? => Add up all sides: a tile with side s is the bottom right corner of exactly s squares.
- What if up to k shaded tiles are allowed? => Prefix sums in two dimensions count the shaded tiles of any square, and a binary search or a growing side finds the largest one.

# Edge cases
- No sunny tile: 0.
- Every tile is sunny: the shorter side, squared.
- One row or one column: at most 1.
- Two equally large squares.

# Bug
tag: missing-case
The corner is not checked. Three sunny tiles round a shaded one look like the start of a 2 × 2 square, because the squares above and to the left are both long enough.

```python
def solar_patch(roof):
    rows, cols = len(roof), len(roof[0])
    side = [[0] * (cols + 1) for _ in range(rows + 1)]
    best = 0
    for r in range(1, rows + 1):
        for c in range(1, cols + 1):
            if roof[r - 1][c - 1]:
                side[r][c] = 1 + min(side[r - 1][c], side[r][c - 1])
                best = max(best, side[r][c])
    return best * best
```

# Tests
```tests
entry = "solar_patch"
examples = [
    (([[1, 0, 1, 1], [1, 1, 1, 1], [0, 1, 1, 1]],), 4, "Several 2 × 2 squares, no 3 × 3"),
    (([[0, 1], [1, 1]],), 1, "The corner is shaded"),
    (([[1, 1, 1], [1, 1, 1], [1, 1, 1]],), 9, "The whole roof"),
]
edges = [(([ [0] ],), "zeros"), (([ [1] ],), "single"), (([[1, 1, 1, 1]],), "one-row"), (([[1], [0], [1]],), "one-column"), (([[1, 1, 0], [1, 1, 0], [0, 0, 1]],), "in-the-corner")]
def gen(rng):
    r, c = rng.randint(1, 5), rng.randint(1, 5)
    return ([[int(rng.random() < 0.75) for _ in range(c)] for _ in range(r)],)
def big(rng, n):
    return ([[1] * n for _ in range(n)],)
sizes = [16, 80, 300]
```
