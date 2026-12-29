---
id: moss-wall
title: Moss on the wall
level: 2
concepts: [grids, functions]
lookalikes: [bfs, dp-grid, recursion]
tier: interview
minutes: 22
signature: def next_spring(wall: list[list[int]]) -> list[list[int]]:
tell: All cells change at the same moment, so every new value must be computed from the old grid.
transfer: false
related: [rotate-scan, orchard-columns]
---
# Statement
Moss grows on a brick wall. `wall[r][c]` is 1 if the brick carries moss and 0 if it is bare. The neighbours of a brick are the up to eight bricks that touch it, including those at its corners.

From one spring to the next, all bricks change **at the same time**:

- A mossy brick with 2 or 3 mossy neighbours keeps its moss. With fewer it dries out, with more it is crowded out.
- A bare brick with exactly 3 mossy neighbours becomes mossy. Otherwise it stays bare.

Return the wall next spring. Do not change `wall`.

# Constraints
- 1 ≤ rows, columns ≤ 200
- `wall[r][c]` is 0 or 1

# Hints
1. Take three mossy bricks in a row and work out the next spring on paper. Which of your two drawings did you count on?
2. For one brick, how do you visit its neighbours without writing eight nearly equal lines? What about bricks at the border?
3. Write a function that counts the mossy neighbours of one brick. The rule is then a single decision.
4. Write the new values into a second grid, so that the counting only ever sees the old one.

# Coach
## Why can you not change the wall brick by brick while you go through it?
- (x) Later bricks would count neighbours that already belong to next spring :: "At the same time" means that all counts refer to the old wall.
- ( ) Because a list must not be changed during a loop :: Assigning to an existing position is allowed. The values would be wrong, not the access.
- ( ) Because the border bricks would be missing :: The border is a separate matter.

## How many mossy bricks must be looked at for one brick in the middle?
- ( ) 4 :: Those are above, below, left and right. Here the corners count as well.
- ( ) 9 :: That includes the brick itself, a very common mistake with two loops from -1 to 1.
- (x) 8 :: Three above, three below, one on each side. The brick itself does not count.

## The wall has R rows and C columns. How much work is one spring?
- ( ) About 8 · (R + C) :: That would be the border only.
- (x) About 8 · R · C :: A fixed number of looks per brick. For 200 by 200 that is 320,000.
- ( ) About (R · C)² :: This happens if you search the whole wall for the neighbours of every brick.

# Brute
time: O((R · C)²)
space: O(R · C)
Make a list of all bricks. For every brick, go through the whole list and count the mossy ones that are at most one row and one column away. No border check is needed, but almost all of the search is wasted.

```python
def next_spring(wall):
    bricks = []
    for r, row in enumerate(wall):
        for c, x in enumerate(row):
            bricks.append((r, c, x))
    new = [row[:] for row in wall]
    for r, c, x in bricks:
        near = -x
        for r2, c2, y in bricks:
            if abs(r - r2) <= 1 and abs(c - c2) <= 1:
                near += y
        new[r][c] = 1 if near == 3 or (x == 1 and near == 2) else 0
    return new
```

# Optimal
time: O(R · C)
space: O(R · C)
The neighbours of a brick are found by moving one step in each of eight directions. Count them on the old wall and write the result into a new grid. Both rules together say: moss next spring if there are 3 neighbours, or 2 and moss now.

```python
STEPS = [(-1, -1), (-1, 0), (-1, 1), (0, -1),
         (0, 1), (1, -1), (1, 0), (1, 1)]

def next_spring(wall):
    rows, cols = len(wall), len(wall[0])

    def mossy_near(r, c):
        count = 0
        for dr, dc in STEPS:
            nr, nc = r + dr, c + dc
            if 0 <= nr < rows and 0 <= nc < cols:
                count += wall[nr][nc]
        return count

    new = [[0] * cols for _ in range(rows)]
    for r in range(rows):
        for c in range(cols):
            near = mossy_near(r, c)
            if near == 3 or (near == 2 and wall[r][c] == 1):
                new[r][c] = 1
    return new
```

# Idiomatic
time: O(R · C), or O(number of mossy bricks) if the wall is stored as a set
space: O(R · C)
Turn the view around: every mossy brick adds 1 to each of its neighbours. A `Counter` with positions as keys needs no border check while counting. Bricks that get no point at all are bare next spring.

```python
from collections import Counter

def next_spring(wall):
    near = Counter()
    for r, row in enumerate(wall):
        for c, moss in enumerate(row):
            if moss:
                for dr in (-1, 0, 1):
                    for dc in (-1, 0, 1):
                        if dr or dc:
                            near[(r + dr, c + dc)] += 1

    def lives(r, c):
        return near[r, c] == 3 or (near[r, c] == 2 and wall[r][c] == 1)

    rows, cols = range(len(wall)), range(len(wall[0]))
    return [[int(lives(r, c)) for c in cols] for r in rows]
```

# Correctness
`mossy_near(r, c)` visits the eight positions around the brick, skips those outside the wall, and adds the others from `wall`. Since `wall` is never written to, every count refers to the old spring, whatever the order of the loops.

The rule gives moss in exactly these cases: a mossy brick with 2 or 3 neighbours, or a bare one with 3. With 3 neighbours the result is moss in both cases. With 2 it depends on the brick itself. This is the condition in the code, and all other bricks keep the 0 of the new grid.

# Wrong turns
- Writing into the same grid. Every later count is then a mixture of old and new.
- Copying with `wall[:]`. The rows are still shared, so the old wall changes anyway.
- Counting the brick itself as its own neighbour.
- Leaving out the border check. Row -1 is the last row in Python, so the top and the bottom of the wall would touch.

# Interview
- Can you do it without a second grid? => Store two facts in one number: add 2 to a cell if it will be mossy. The old value is `x % 2`, and a last pass replaces each cell by `x // 2`.
- What if the wall has no borders and only few bricks are mossy? => Store the positions of the mossy bricks in a set and use the counting version. The work then depends on the moss and not on the size of the wall.
- What if you need the state after a billion springs? => On a finite wall the states must repeat at some point. Remember each state as a tuple with its number, find the length of the cycle, and use the remainder.

# Edge cases
- A single brick: it has no neighbours and is bare next spring.
- A wall with one row.
- All bricks mossy: only the corners survive, if there are at least 3 rows and 3 columns.
- No moss: nothing changes.

# Bug
tag: aliasing
`wall[:]` copies the outer list only. `new` and `wall` share their rows, so every change shows up in the grid that is still being counted. Copy each row: `[row[:] for row in wall]`.

```python
def next_spring(wall):
    rows, cols = len(wall), len(wall[0])
    new = wall[:]
    for r in range(rows):
        for c in range(cols):
            near = -wall[r][c]
            for nr in range(max(0, r - 1), min(rows, r + 2)):
                for nc in range(max(0, c - 1), min(cols, c + 2)):
                    near += wall[nr][nc]
            if near == 3 or (near == 2 and wall[r][c] == 1):
                new[r][c] = 1
            else:
                new[r][c] = 0
    return new
```

# Tests
```tests
entry = "next_spring"
examples = [
    (([[0, 0, 0], [1, 1, 1], [0, 0, 0]],), [[0, 1, 0], [0, 1, 0], [0, 1, 0]], "the ends dry out, moss appears above and below the middle"),
    (([[1, 1], [1, 0]],), [[1, 1], [1, 1]], "the bare brick has exactly 3 mossy neighbours"),
]
edges = [(([ [1] ],), "single"), (([[1, 1, 1, 1]],), "one-row"), (([[1, 1, 1], [1, 1, 1], [1, 1, 1]],), "all-equal"), (([[0, 0], [0, 0]],), "no-moss"), (([[1, 0, 0], [0, 0, 0], [1, 0, 1]],), "corners")]
def gen(rng):
    rows, cols = rng.randint(1, 5), rng.randint(1, 5)
    return ([[rng.randint(0, 1) for _ in range(cols)] for _ in range(rows)],)
def big(rng, n):
    return ([[rng.randint(0, 1) for _ in range(n)] for _ in range(n)],)
sizes = [20, 40, 70]
```
