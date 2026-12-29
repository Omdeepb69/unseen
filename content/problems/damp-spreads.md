---
id: damp-spreads
title: Damp in the archive
level: 3
concepts: [graph-modelling, bfs, grids]
lookalikes: [union-find, dp-grid, monotonic-queue]
tier: interview
minutes: 25
signature: def hours_until_damp(room: list[list[int]]) -> int:
tell: Something spreads by one cell per unit of time from several places at once: one BFS with many starts.
transfer: false
related: [warehouse-walk, siren-relay]
---
# Statement
An archive stores boxes on a floor divided into squares. In `room`, 0 is an empty square, 1 is a dry box and 2 is a damp box. Every hour, each damp box makes the dry boxes directly above, below, left and right of it damp. Empty squares do not pass anything on.

Return the number of hours until no dry box is left. If some box stays dry for ever, return `-1`.

# Constraints
- 1 ≤ rows, columns ≤ 300
- Each entry is 0, 1 or 2

# Hints
1. When does one particular dry box become damp? Which damp box decides that?
2. The answer for one box is its distance to the nearest damp box. Running a search from each damp box repeats a lot of work.
3. In hour 0, all damp boxes are equally "close". What happens if they all stand in the queue at the start?
4. Run one BFS with every damp box at distance 0. Count the dry boxes at the beginning and subtract each one that is reached. What does a remainder mean?

# Coach
## What is the answer in terms of distances?
- ( ) The sum of all distances to damp boxes :: All boxes get damp at the same time, side by side. Hours do not add up.
- ( ) The smallest distance between two damp boxes :: That tells when two spots meet, but not when the last box is reached.
- (x) The largest distance to a nearest damp box :: Each box falls to its nearest source. The process ends with the box that is farthest from all sources.

## There are 1,000 damp boxes on 90,000 squares. What does a separate search from each cost?
- ( ) About 90,000 steps :: That is the cost of a single search.
- (x) About 90,000,000 steps, too slow in Python :: 1,000 searches over the whole floor. One search with 1,000 starts costs 90,000.
- ( ) Nothing extra, since the searches stop when they meet :: Separate searches do not know about each other.

## The search ends, but some dry boxes are left. Why?
- (x) Empty squares cut them off :: The search reaches exactly what can be reached. A remainder means -1.
- ( ) The search stopped too early :: It runs until the queue is empty, so everything reachable has been reached.
- ( ) They need more hours :: Each box that can be reached receives its hour during the search.

# Brute
time: O(s²) for s squares
space: O(s)
Play the process hour by hour. In each hour, scan the entire floor for dry boxes next to a damp one. When a spot creeps through a long corridor, one box per hour changes, and each hour costs a complete scan.

```python
def hours_until_damp(room):
    rows, cols = len(room), len(room[0])
    room = [row[:] for row in room]
    hours = 0
    while True:
        falling = []
        for r in range(rows):
            for c in range(cols):
                if room[r][c] != 1:
                    continue
                for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
                    if (0 <= x < rows and 0 <= y < cols
                            and room[x][y] == 2):
                        falling.append((r, c))
                        break
        if not falling:
            break
        for r, c in falling:
            room[r][c] = 2
        hours += 1
    return -1 if any(1 in row for row in room) else hours
```

# Optimal
time: O(rows × cols)
space: O(rows × cols)
Only boxes that became damp in the last hour can make others damp. So keep exactly these on the frontier. All damp boxes start in the queue with hour 0. Each dry box is reached once, by its nearest source, and the hour of the last one is the answer.

```python
from collections import deque

def hours_until_damp(room):
    rows, cols = len(room), len(room[0])
    hour = {}
    dry = 0
    for r in range(rows):
        for c in range(cols):
            if room[r][c] == 2:
                hour[r, c] = 0
            elif room[r][c] == 1:
                dry += 1
    queue = deque(hour)
    last = 0
    while queue:
        r, c = queue.popleft()
        last = hour[r, c]
        for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
            if (0 <= x < rows and 0 <= y < cols
                    and room[x][y] == 1 and (x, y) not in hour):
                hour[x, y] = last + 1
                dry -= 1
                queue.append((x, y))
    return last if dry == 0 else -1
```

# Idiomatic
time: O(rows × cols)
space: O(rows × cols)
Two sets: the dry boxes and those that became damp in the last hour. One round of the loop is one hour. The set intersection does the bounds check, the test for a dry box and the removal of duplicates.

```python
def hours_until_damp(room):
    boxes = {(r, c): x for r, row in enumerate(room)
             for c, x in enumerate(row)}
    dry = {p for p, x in boxes.items() if x == 1}
    damp = {p for p, x in boxes.items() if x == 2}
    hours = 0
    while dry:
        near = {p for r, c in damp for p in
                ((r+1, c), (r-1, c), (r, c+1), (r, c-1))}
        damp = near & dry
        if not damp:
            return -1
        dry -= damp
        hours += 1
    return hours
```

# Correctness
Imagine an extra square that is joined to every damp box. A BFS from it reaches all damp boxes in its first round, and that is the state in which our queue starts. So `hour` is the distance to the nearest damp box, by the usual argument for BFS.

A box becomes damp in hour h exactly when its nearest source is h steps away through boxes: by induction, in each hour all neighbours of damp boxes fall. The last box taken from the queue has the largest distance, because the queue is ordered by distance. A box without a chain of boxes to a source is never reached, and then `dry` stays above 0.

# Wrong turns
- Changing the floor while scanning it for the same hour. In `[[2, 1, 1]]` both dry boxes would fall in the first hour.
- Returning the number of hours without checking for boxes that stay dry.
- Forgetting the case without dry boxes: the answer is 0, not -1, even if there is no damp box.

# Interview
- What if damp also spreads at corners? => Use eight neighbours. The structure stays the same.
- What if some boxes take 2 hours to get damp? => Costs differ, so use Dijkstra with all sources at 0.
- Which single dry box should be treated so that the damp stops earliest? => Try each candidate with a new search. With s boxes that costs O(s²), which is fine for small floors only.

# Edge cases
- No dry boxes at all: 0.
- Dry boxes but no damp one: -1.
- An empty floor: 0.
- Two spots that meet in the middle.

# Bug
tag: off-by-one
The hour is counted at the end of every round, including the last one. In that round the newest damp boxes look for neighbours and find none. So the result is one too large, except when there was nothing damp.

```python
from collections import deque

def hours_until_damp(room):
    room = [row[:] for row in room]
    rows, cols = len(room), len(room[0])
    queue = deque((r, c) for r in range(rows) for c in range(cols)
                  if room[r][c] == 2)
    hours = 0
    while queue:
        for _ in range(len(queue)):
            r, c = queue.popleft()
            for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
                if (0 <= x < rows and 0 <= y < cols
                        and room[x][y] == 1):
                    room[x][y] = 2
                    queue.append((x, y))
        hours += 1
    return -1 if any(1 in row for row in room) else hours
```

# Tests
```tests
entry = "hours_until_damp"
examples = [
    (([[2, 1, 1], [0, 1, 0], [1, 1, 1]],), 4, "the box at the bottom left or right is 4 steps away"),
    (([[2, 0, 1]],), -1, "the empty square protects the last box"),
    (([[2, 1, 1, 1, 2]],), 2, "two spots meet in the middle"),
]
edges = [(([[0,]],), "empty"), (([[1,]],), "single"), (([[2,]],), "all-damp"), (([[0, 0], [0, 0]],), "no-boxes"), (([[1, 1], [1, 1]],), "no-source"), (([[2, 1, 1], [1, 1, 1], [1, 1, 2]],), "two-sources")]
def gen(rng):
    c = rng.randint(1, 5)
    return ([[rng.choice([0, 1, 1, 1, 2]) if rng.random() < 0.6 else 1 for _ in range(c)] for _ in range(rng.randint(1, 4))],)
def big(rng, n):
    return ([[2] + [1] * (n - 1)],)
sizes = [1000, 4000, 12000]
```
