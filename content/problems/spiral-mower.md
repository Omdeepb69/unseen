---
id: spiral-mower
title: The mower's spiral
level: 2
concepts: [grids, words-to-steps]
lookalikes: [recursion, sort-keys, bfs]
tier: interview
minutes: 25
signature: def mowing_order(field: list[list[int]]) -> list[int]:
tell: A walk along the edge that repeats on a smaller rectangle until nothing is left.
transfer: false
related: [rotate-scan]
---
# Statement
A mowing robot starts in the top left corner of a rectangular field and drives along the edge: to the right, down, to the left, up. Then it does the same with the part that is still uncut, always moving inward, until the whole field is done.

The field is divided into squares, and `field[r][c]` is the plot number of a square. Return the plot numbers in the order in which they are mown.

# Constraints
- 1 ≤ rows, columns ≤ 200
- 0 ≤ field[r][c] ≤ 1,000,000

# Hints
1. Do it by hand on 3 rows and 4 columns. After the first full round, what shape is left?
2. Four numbers describe the uncut part: its top row, bottom row, left column and right column. Which one changes after each side?
3. What if the uncut part is a single row? Which of the four sides would be mown twice?

# Coach
## What is the smallest description of "what is still uncut"?
- ( ) A grid of True and False values :: It works and costs one entry per square. The uncut part always has a simpler shape.
- (x) Four borders: top, bottom, left, right :: The uncut part is always a rectangle. Every side that is mown moves one border inward by one.
- ( ) The current position and direction :: They tell you where the robot is, but not when it has to turn.

## The robot has mown the top row. What happens to the borders before it goes down the right side?
- (x) `top` goes up by one :: The corner square is already done, so the way down starts one row lower.
- ( ) `right` goes down by one :: That happens after the right side has been mown.
- ( ) Nothing until the round is complete :: Then the corner squares would be mown twice.

## Why does a single remaining row need care?
- ( ) The robot cannot turn in it :: It does not need to. After going right, there is nothing left.
- (x) After mowing it to the right, `top` has passed `bottom`, and going left would mow it again :: So before the bottom side and the left side, check that a row or a column is really left.
- ( ) It has to be mown from right to left :: Every round starts by going to the right.

# Brute
time: O(R² · C²)
space: O(R · C)
Keep the list of plots visited so far as positions. Drive ahead, and turn right when the next square is outside or already in the list. The search through the list on every step makes it slow.

```python
def mowing_order(field):
    rows, cols = len(field), len(field[0])
    moves = [(0, 1), (1, 0), (0, -1), (-1, 0)]
    done, out = [], []
    r = c = d = 0
    for _ in range(rows * cols):
        done.append((r, c))
        out.append(field[r][c])
        nr, nc = r + moves[d][0], c + moves[d][1]
        inside = 0 <= nr < rows and 0 <= nc < cols
        if not inside or (nr, nc) in done:
            d = (d + 1) % 4
            nr, nc = r + moves[d][0], c + moves[d][1]
        r, c = nr, nc
    return out
```

# Optimal
time: O(R · C)
space: O(1) besides the answer
Describe the uncut rectangle by four borders. Mow the top side and move `top` inward, then the right side, then the bottom, then the left. Before the last two sides, check that something is left.

```python
def mowing_order(field):
    top, bottom = 0, len(field) - 1
    left, right = 0, len(field[0]) - 1
    out = []
    while top <= bottom and left <= right:
        for c in range(left, right + 1):
            out.append(field[top][c])
        top += 1
        for r in range(top, bottom + 1):
            out.append(field[r][right])
        right -= 1
        if top <= bottom:
            for c in range(right, left - 1, -1):
                out.append(field[bottom][c])
            bottom -= 1
        if left <= right:
            for r in range(bottom, top - 1, -1):
                out.append(field[r][left])
            left += 1
    return out
```

# Idiomatic
time: O(min(R, C) · R · C)
space: O(R · C)
Mow the first row, remove it, and turn the rest of the field to the left. The next side is now on top. It is short to write. Every turn copies the whole rest, so it does more work than the four borders. On a field of 200 by 200 that is still quick.

```python
def mowing_order(field):
    out = []
    rest = [tuple(row) for row in field]
    while rest:
        out.extend(rest[0])
        rest = list(zip(*rest[1:]))[::-1]
    return out
```

# Correctness
**Invariant:** the uncut squares are exactly those with top ≤ r ≤ bottom and left ≤ c ≤ right, and the robot continues at the top left corner of this rectangle.

Each side mows one complete outer row or column of the rectangle and then moves its border, so the invariant about the uncut squares holds after every side, not only after every round. A side is mown only if the rectangle is not empty, so no square is visited twice. Every round removes at least one row, so the loop ends, and it ends when the rectangle is empty.

# Wrong turns
- Leaving out the two checks: a field with one row is listed forwards and then backwards again.
- Moving all four borders at the end of the round. The corners appear twice.
- Ending the loop with `top < bottom`: the middle row of a field with an odd number of rows is never mown.

# Interview
- How would you fill an empty n by n grid with 1, 2, 3 in this order? => The same loop, but write a counter into the square and do not read it.
- What if the robot starts in the middle and moves outward? => Reverse the answer if any end is allowed. For a fixed start, walk 1, 1, 2, 2, 3, 3 squares and turn after each piece, skipping what lies outside.
- Which square is number k? => Subtract whole rings, each with 2(R + C) - 4 squares, until k lies in the current one. Then work out the side. No full walk is needed.

# Edge cases
- One row, one column, one square.
- An odd square: the last ring is a single square.
- Two rows: the round ends without a left side.

# Bug
tag: missing-check
Both checks before the bottom and the left side are missing. As soon as a single row or column is left, it is mown a second time in the other direction. `[[1, 2, 3]]` gives 1, 2, 3, 2, 1.

```python
def mowing_order(field):
    top, bottom = 0, len(field) - 1
    left, right = 0, len(field[0]) - 1
    out = []
    while top <= bottom and left <= right:
        for c in range(left, right + 1):
            out.append(field[top][c])
        top += 1
        for r in range(top, bottom + 1):
            out.append(field[r][right])
        right -= 1
        for c in range(right, left - 1, -1):
            out.append(field[bottom][c])
        bottom -= 1
        for r in range(bottom, top - 1, -1):
            out.append(field[r][left])
        left += 1
    return out
```

# Tests
```tests
entry = "mowing_order"
examples = [
    (([[1, 2, 3], [4, 5, 6], [7, 8, 9]],), [1, 2, 3, 6, 9, 8, 7, 4, 5], "one ring, then the middle"),
    (([[1, 2, 3, 4], [5, 6, 7, 8]],), [1, 2, 3, 4, 8, 7, 6, 5], "nothing is left after the bottom side"),
]
edges = [(([ [5] ],), "single"), (([[1, 2, 3]],), "one-row"), (([[1], [2], [3]],), "one-column"), (([[1, 2], [3, 4], [5, 6]],), "two-columns")]
def gen(rng):
    rows, cols = rng.randint(1, 5), rng.randint(1, 5)
    return ([[rng.randint(0, 99) for _ in range(cols)] for _ in range(rows)],)
def big(rng, n):
    return ([[rng.randint(0, 99) for _ in range(n)] for _ in range(n)],)
sizes = [30, 70, 160]
```
