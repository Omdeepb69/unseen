---
id: gentlest-climb
title: The gentlest way across
level: 4
concepts: [dijkstra, search-answer, mst]
lookalikes: [dp-grid, bfs, greedy]
tier: interview
minutes: 35
signature: def gentlest_route(height: list[list[int]]) -> int:
tell: "Make the worst step as small as possible": a shortest path where the cost is a maximum instead of a sum.
transfer: false
related: [warehouse-walk, longest-descent, cable-the-cabins]
---
# Statement
A path for wheelchairs is to cross a hilly park. The map gives a height for each cell. The path starts at the top left cell and ends at the bottom right one, and moves up, down, left or right. The **steepness** of a path is the largest difference in height between two consecutive cells on it.

Return the smallest steepness that a path can have.

# Constraints
- 1 ≤ rows, columns ≤ 150
- 0 ≤ height[r][c] ≤ 1,000,000

# Hints
1. How do you compute the steepness of a path when you add one more cell? Can it become smaller?
2. The usual shortest path adds up edge costs. Which property of adding does Dijkstra really need?
3. Extending a path never makes it better. That also holds for the maximum. So you can always settle the cell with the smallest steepness so far.
4. Another view: if someone gives you a limit, can you check quickly whether a path within the limit exists? What happens to the answer when the limit grows?

# Coach
## A path has steepness 6 so far, and the next step has a difference of 4. What is the new steepness?
- ( ) 10 :: That would be the sum. Only the worst step counts here.
- (x) 6 :: The maximum of 6 and 4. Small steps after a bad one are free.
- ( ) 4 :: The bad step remains part of the path.

## Why does Dijkstra still work with a maximum instead of a sum?
- ( ) Because height differences are small numbers :: Their size does not matter.
- ( ) It does not, Dijkstra needs a sum :: The proof uses only one property of the sum, and the maximum has it too.
- (x) Extending a path never lowers its value :: So any other way to the cell with the smallest value passes through a cell that is at least as bad.

## Why is a table filled from the top left not enough?
- (x) The best path may lead up or left :: A detour around a cliff can go in any direction. Then cells depend on each other in circles.
- ( ) The table would need too much memory :: One number per cell is nothing.
- ( ) The maximum cannot be computed in a table :: It can. The filling order is the problem.

# Brute
time: O(D × s) for s cells and an answer D
space: O(s)
Try the limits 0, 1, 2, ... For each one, search the map using only steps within the limit. The first limit that connects the two corners is the answer. With differences up to 1,000,000 there can be as many searches.

```python
def gentlest_route(height):
    rows, cols = len(height), len(height[0])

    def connects(limit):
        seen = {(0, 0)}
        stack = [(0, 0)]
        while stack:
            r, c = stack.pop()
            for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
                if (0 <= x < rows and 0 <= y < cols
                        and (x, y) not in seen
                        and abs(height[x][y] - height[r][c]) <= limit):
                    seen.add((x, y))
                    stack.append((x, y))
        return (rows - 1, cols - 1) in seen

    limit = 0
    while not connects(limit):
        limit += 1
    return limit
```

# Optimal
time: O(s log s)
space: O(s)
Dijkstra, where the value of a path is its largest step. An edge changes the value to `max(value, step)`. The first time the goal is taken from the heap, its value is final.

```python
from heapq import heappush, heappop

def gentlest_route(height):
    rows, cols = len(height), len(height[0])
    worst = [[float("inf")] * cols for _ in range(rows)]
    worst[0][0] = 0
    heap = [(0, 0, 0)]
    while heap:
        w, r, c = heappop(heap)
        if (r, c) == (rows - 1, cols - 1):
            return w
        if w > worst[r][c]:
            continue
        for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
            if 0 <= x < rows and 0 <= y < cols:
                step = abs(height[x][y] - height[r][c])
                value = max(w, step)
                if value < worst[x][y]:
                    worst[x][y] = value
                    heappush(heap, (value, x, y))
```

# Idiomatic
time: O(s log s)
space: O(s)
Kruskal's view: sort all steps by their difference and join the cells with union find, starting with the gentlest step. The step that first puts start and goal into one group is the answer.

```python
def gentlest_route(height):
    rows, cols = len(height), len(height[0])
    flat = [h for row in height for h in row]
    parent = list(range(len(flat)))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    right = [(abs(flat[v] - flat[v + 1]), v, v + 1)
             for v in range(len(flat)) if (v + 1) % cols]
    down = [(abs(flat[v] - flat[v + cols]), v, v + cols)
            for v in range(len(flat) - cols)]
    for step, a, b in sorted(right + down):
        parent[find(a)] = find(b)
        if find(0) == find(len(flat) - 1):
            return step
    return 0                     # a single cell
```

# Correctness
Take the moment when a cell v leaves the heap with value w, and any other path to v. It starts at a settled cell. Let u be the first cell on it that is not settled. The part up to u has a value that is at least the entry of u in the heap, and that is at least w, because v was the smallest entry. Extending the path from u to v can only raise the maximum. So this path is not better than w, and w is final.

The argument never used addition. It needs only that the value of a path does not fall when the path grows.

# Wrong turns
- Adding up the differences. A path with ten steps of 1 has the sum 10 but steepness 1, and beats a path with one step of 5.
- Always taking the gentlest next step. It can lead into a hollow whose only exit is a cliff.
- Filling the table only from above and from the left.

# Interview
- Solve it without a heap. => Binary search on the limit, with a plain search as the check. A larger limit never removes a path, so the check changes from false to true once. O(s log H).
- What if many pairs of start and goal are asked about? => The path inside a minimum spanning tree has the smallest possible worst step for every pair. Build the tree once.
- What if the sum counts, but no step may exceed a limit? => Remove the steps above the limit and run ordinary Dijkstra.

# Edge cases
- A single cell: 0.
- A flat map: 0.
- One row: there is only one path without detours.
- The best path moves away from the goal at times.

# Bug
tag: wrong-direction
The table assumes that the best path only leads right and down. If a wall crosses the map and has its gap further back, the path has to turn around, and the table never sees it.

```python
def gentlest_route(height):
    rows, cols = len(height), len(height[0])
    worst = [[0] * cols for _ in range(rows)]
    for r in range(rows):
        for c in range(cols):
            ways = []
            if r > 0:
                step = abs(height[r][c] - height[r-1][c])
                ways.append(max(worst[r-1][c], step))
            if c > 0:
                step = abs(height[r][c] - height[r][c-1])
                ways.append(max(worst[r][c-1], step))
            worst[r][c] = min(ways, default=0)
    return worst[-1][-1]
```

# Tests
```tests
entry = "gentlest_route"
examples = [
    (([[1, 2, 9], [8, 3, 9], [7, 4, 5]],), 1, "1, 2, 3, 4, 5"),
    (([[1, 9, 1, 1, 1], [1, 9, 1, 9, 1], [1, 1, 1, 9, 1]],), 0, "the flat path goes down, up again and down"),
    (([[3, 7]],), 4, "a single step"),
]
edges = [(([[5,],],), "single"), (([[4, 4], [4, 4]],), "all-equal"), (([[0], [1000000]],), "boundary"), (([[1, 5, 1], [5, 5, 5], [1, 5, 1]],), "forced-step"), (([[1, 1, 1], [9, 9, 1], [1, 1, 1], [1, 9, 9], [1, 1, 1]],), "winding")]
def gen(rng):
    c = rng.randint(1, 4)
    top = rng.choice([3, 20])
    return ([[rng.randint(0, top) for _ in range(c)] for _ in range(rng.randint(1, 4))],)
def big(rng, n):
    return ([[rng.randint(0, 1000000) for _ in range(n)] for _ in range(n)],)
sizes = [15, 35, 80]
```
