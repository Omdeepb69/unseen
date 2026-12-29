---
id: counting-floes
title: Counting ice floes
level: 2
concepts: [components, dfs, grids]
lookalikes: [dp-grid, prefix-sums, two-pointers]
tier: core
minutes: 20
signature: def count_floes(chart: list[str]) -> int:
tell: "How many separate pieces" on a map where cells touch: count how often a walk has to start again.
transfer: false
related: [widest-field, drain-the-ponds, damp-spreads]
---
# Statement
A ship receives a chart of the sea ahead as rows of text. `#` is a square of ice and `.` is open water. Squares of ice that share a side belong to the same floe. Squares that touch only at a corner do not.

Return the number of separate floes.

# Constraints
- 1 ≤ rows, columns ≤ 300
- All rows have the same length
- Each character is `#` or `.`

# Hints
1. Put your finger on one square of ice. How would you find all the squares of the same floe?
2. If you mark every square you find, what does an unmarked square of ice tell you later on?
3. Read the chart row by row. An unmarked square of ice is a new floe: count it, then mark the whole floe before you read on.
4. Keep the squares still to be looked at in a list. Take one, look at its four neighbours, and mark each new square of ice at the moment you add it.

# Coach
## The chart can have 300 × 300 squares. What can you afford?
- (x) A few steps per square :: That is some 90,000 squares with four neighbours each, under half a second in Python.
- ( ) A walk through the floe for every square of ice :: If all is ice, that is 90,000 walks over 90,000 squares: 8,100,000,000 steps.
- ( ) Trying all ways to divide the ice into groups :: The number of ways explodes, and nothing here needs a choice. The groups are fixed by the chart.

## You find ice that no walk has marked. What do you know?
- ( ) It is a floe of size one :: It may have neighbours further on that you have not read yet.
- (x) It belongs to a floe you have not counted :: A walk marks its floe completely. If this square belonged to a counted floe, it would be marked.
- ( ) It is the top left corner of a floe :: It is the first square in reading order, but a floe may reach further left in a lower row.

## When is a square marked?
- ( ) When it is taken from the list :: Until then other neighbours can add it again, and the list fills with copies.
- ( ) After its neighbours have been looked at :: Then two neighbours can add each other without end.
- (x) When it is added to the list :: Then it can be added only once, and the total work stays proportional to the chart.

# Brute
time: O(k²) for k squares of ice
space: O(k)
From every square of ice, walk through its complete floe. Count the floe only if the start is its first square in reading order. This counts each floe once, but it walks through a floe as many times as it has squares.

```python
def count_floes(chart):
    rows, cols = len(chart), len(chart[0])

    def floe(r, c):
        seen = {(r, c)}
        stack = [(r, c)]
        while stack:
            i, j = stack.pop()
            for x, y in ((i+1, j), (i-1, j), (i, j+1), (i, j-1)):
                if (0 <= x < rows and 0 <= y < cols
                        and chart[x][y] == "#" and (x, y) not in seen):
                    seen.add((x, y))
                    stack.append((x, y))
        return seen

    count = 0
    for r in range(rows):
        for c in range(cols):
            if chart[r][c] == "#" and min(floe(r, c)) == (r, c):
                count += 1
    return count
```

# Optimal
time: O(rows × cols)
space: O(rows × cols)
One pass over the chart with one shared record of what has been seen. An unseen square of ice starts a new floe. The walk that follows marks all of it, so none of its squares can start another count.

```python
def count_floes(chart):
    rows, cols = len(chart), len(chart[0])
    seen = [[False] * cols for _ in range(rows)]
    count = 0
    for r in range(rows):
        for c in range(cols):
            if chart[r][c] != "#" or seen[r][c]:
                continue
            count += 1                    # a new floe
            seen[r][c] = True
            stack = [(r, c)]
            while stack:                  # mark all of it
                i, j = stack.pop()
                for x, y in ((i+1, j), (i-1, j), (i, j+1), (i, j-1)):
                    if (0 <= x < rows and 0 <= y < cols
                            and chart[x][y] == "#" and not seen[x][y]):
                        seen[x][y] = True
                        stack.append((x, y))
    return count
```

# Idiomatic
time: O(rows × cols)
space: O(rows × cols)
Put all squares of ice into a set and remove what you visit. The set replaces both the bounds check and the record of seen squares: a position outside the chart is not in the set. `while ice` ends when every floe has been removed.

```python
def count_floes(chart):
    ice = {(r, c) for r, row in enumerate(chart)
           for c, square in enumerate(row) if square == "#"}
    count = 0
    while ice:
        count += 1
        stack = [ice.pop()]
        while stack:
            r, c = stack.pop()
            for near in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
                if near in ice:
                    ice.remove(near)
                    stack.append(near)
    return count
```

# Correctness
A walk from a square adds only ice that shares a side with ice already in the floe, so it never leaves the floe. It also misses nothing: if a square of the floe stayed unmarked, there would be a chain of neighbouring ice from the start to it. The first unmarked square on that chain has a marked neighbour, and that neighbour was taken from the list and examined all its neighbours. Contradiction.

So each walk marks exactly one floe. The counter goes up only at unmarked ice, which happens once per floe.

# Wrong turns
- Counting squares of ice whose upper and left neighbours are water. In `[".#", "##"]` two squares fit that description, but there is one floe.
- Marking squares only when they are taken from the list. The result is right, but large floes are added many times over.
- Recursing from square to square. A floe with more than about 1,000 squares exceeds Python's recursion limit.

# Interview
- What if squares that touch at a corner also belong together? => Use eight neighbours instead of four. Nothing else changes.
- What if the chart is too large for memory and arrives row by row? => Keep only the previous row, with a floe number per square, and merge numbers with union find when a row joins two floes.
- What if ice is added square by square and you need the count after each step? => Union find: a new square adds one floe, and each neighbour in a different group subtracts one.

# Edge cases
- No ice at all: 0.
- Everything is ice: 1.
- A single row or a single column.
- A chessboard: every square of ice is its own floe.

# Bug
tag: off-by-one
The lower bound is missing. In Python `chart[-1]` is the last row, so the top row is treated as a neighbour of the bottom row, and floes on opposite edges are merged. There is no error message.

```python
def count_floes(chart):
    rows, cols = len(chart), len(chart[0])
    seen = [[False] * cols for _ in range(rows)]
    count = 0
    for r in range(rows):
        for c in range(cols):
            if chart[r][c] != "#" or seen[r][c]:
                continue
            count += 1
            seen[r][c] = True
            stack = [(r, c)]
            while stack:
                i, j = stack.pop()
                for x, y in ((i+1, j), (i-1, j), (i, j+1), (i, j-1)):
                    if (x < rows and y < cols
                            and chart[x][y] == "#" and not seen[x][y]):
                        seen[x][y] = True
                        stack.append((x, y))
    return count
```

# Tests
```tests
entry = "count_floes"
examples = [
    ((["##..", "#..#", "...#"],), 2, "three squares at the top left, two at the right"),
    ((["#.#", ".#.", "#.#"],), 5, "corners do not connect"),
    ((["..", ".."],), 0, "open water"),
]
edges = [((["#"],), "single"), ((["###", "###"],), "all-equal"), ((["#", ".", "#"],), "one-column"), ((["#.##.#"],), "one-row"), ((["###", "#.#", "###"],), "ring"), (([".#", "##"],), "corner-shape")]
def gen(rng):
    c = rng.randint(1, 5)
    return (["".join(rng.choice("##.") for _ in range(c)) for _ in range(rng.randint(1, 5))],)
def big(rng, n):
    return (["".join("#" if rng.random() < 0.97 else "." for _ in range(n)) for _ in range(n)],)
sizes = [20, 50, 120]
```
