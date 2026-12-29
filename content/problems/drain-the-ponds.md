---
id: drain-the-ponds
title: Fill the enclosed ponds
level: 3
concepts: [components, dfs, grids]
lookalikes: [monotonic-stack, prefix-sums, dp-grid]
tier: interview
minutes: 25
signature: def fill_ponds(land: list[list[str]]) -> None:
tell: "Enclosed" is awkward to check, but its opposite, "connected to the border", is one walk from the border.
transfer: false
related: [counting-floes, widest-field]
---
# Statement
A map shows water `~` and earth `.`. Squares of water that share a side belong together. Water that is connected to the border of the map runs off the map. Water that has no connection to the border is an enclosed pond.

Fill all enclosed ponds with earth. Change `land` in place and return nothing.

# Constraints
- 1 ≤ rows, columns ≤ 300
- Each entry is `~` or `.`

# Hints
1. How would you decide for one square of water whether it is enclosed? How much of the map might you have to look at?
2. Enclosed means: no connection to the border. Which squares have one for certain?
3. Turn the question around. Find all the water that **does** reach the border, starting from the border itself.
4. Walk inwards from every square of water on the border and note what you reach. All other water is enclosed.

# Coach
## Why start from the border and not from the ponds?
- ( ) The border has fewer squares, so it is always faster :: Speed is not the main point. Walking each region once from inside would also be linear.
- (x) From the border you know the result before you start :: Everything reached from there is open. From inside, you must finish the whole region before you may change anything.
- ( ) Ponds cannot be found from inside :: They can. You collect the region, note whether it touches the border, and decide afterwards.

## A square of water has earth on all four sides of its row and column. Is it enclosed?
- ( ) Yes, it is surrounded :: Water can wind around: the region may leave through another square and reach the border.
- (x) Not necessarily, its region may still reach the border :: Rays in four directions do not follow bends. Only a walk through the region decides.
- ( ) No, enclosed ponds have at least four squares :: A single square of water with four squares of earth around it is enclosed.

## You overwrite water with earth as soon as you visit it. What can go wrong?
- (x) The region may be open after all :: Then you have destroyed water that had to stay. Decide first, change afterwards.
- ( ) The walk loses its way :: The walk keeps its own list of squares, so it could continue.
- ( ) Neighbouring ponds merge :: Filling adds earth, which separates water.

# Brute
time: O(w²) for w squares of water
space: O(w)
For every square of water, walk through its region and stop if the border is reached. Collect the squares that never get there and fill them at the end. All squares of one pond repeat the same walk.

```python
def fill_ponds(land):
    rows, cols = len(land), len(land[0])

    def runs_off(r, c):
        seen = {(r, c)}
        stack = [(r, c)]
        while stack:
            i, j = stack.pop()
            if i in (0, rows - 1) or j in (0, cols - 1):
                return True
            for x, y in ((i+1, j), (i-1, j), (i, j+1), (i, j-1)):
                if land[x][y] == "~" and (x, y) not in seen:
                    seen.add((x, y))
                    stack.append((x, y))
        return False

    fill = [(r, c) for r in range(rows) for c in range(cols)
            if land[r][c] == "~" and not runs_off(r, c)]
    for r, c in fill:
        land[r][c] = "."
```

# Optimal
time: O(rows × cols)
space: O(rows × cols)
Put all water on the border on the frontier and walk inwards. `keep` contains the water that runs off. Afterwards, one pass over the map fills every other square of water.

```python
def fill_ponds(land):
    rows, cols = len(land), len(land[0])
    border = [(r, c) for r in range(rows) for c in range(cols)
              if r in (0, rows - 1) or c in (0, cols - 1)]
    stack = [(r, c) for r, c in border if land[r][c] == "~"]
    keep = set(stack)
    while stack:
        r, c = stack.pop()
        for x, y in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
            if (0 <= x < rows and 0 <= y < cols
                    and land[x][y] == "~" and (x, y) not in keep):
                keep.add((x, y))
                stack.append((x, y))
    for r in range(rows):
        for c in range(cols):
            if (r, c) not in keep:
                land[r][c] = "."
```

# Idiomatic
time: O(rows × cols)
space: O(rows × cols)
Take all water as a set and remove what is connected to the border. What remains in the set is enclosed.

```python
def fill_ponds(land):
    rows, cols = len(land), len(land[0])
    water = {(r, c) for r in range(rows) for c in range(cols)
             if land[r][c] == "~"}
    stack = [(r, c) for r, c in water
             if r in (0, rows - 1) or c in (0, cols - 1)]
    water -= set(stack)
    while stack:
        r, c = stack.pop()
        for near in ((r+1, c), (r-1, c), (r, c+1), (r, c-1)):
            if near in water:
                water.remove(near)
                stack.append(near)
    for r, c in water:
        land[r][c] = "."
```

# Correctness
The walk starts at all water on the border and moves only through water that shares a side. So every square in `keep` is connected to the border and must stay.

Conversely, let a square of water be connected to the border. Then a chain of water leads from a border square to it. The first square of the chain is in `keep`, and each square in `keep` adds its neighbours in the chain. So the whole chain is in `keep`. All water outside `keep` is therefore enclosed, and exactly that is filled.

# Wrong turns
- Looking in the four directions for earth. In a winding channel each square has earth in all directions somewhere, and yet the water runs off.
- Filling while walking. The walk may meet the border after half the region has been changed.
- Starting only from the corners. Water can touch the border anywhere.

# Interview
- What if you must return the number of enclosed ponds? => Count the walks needed to cover the remaining water.
- Can you avoid the extra set? => Yes. Mark water that runs off with a third character in the map, then replace it in the final pass.
- What if connection at a corner counts too? => Use eight neighbours in the walk.

# Edge cases
- One row or one column: everything lies on the border, nothing changes.
- No water.
- Everything is water.
- A pond inside a ring of earth inside open water.

# Bug
tag: stale-state
`open_water` is overwritten by every square. Only the last square visited decides whether the region counts as open. A region that touched the border earlier in the walk is filled although it runs off.

```python
def fill_ponds(land):
    rows, cols = len(land), len(land[0])
    seen = set()
    for r in range(rows):
        for c in range(cols):
            if land[r][c] != "~" or (r, c) in seen:
                continue
            seen.add((r, c))
            stack, region = [(r, c)], []
            open_water = False
            while stack:
                i, j = stack.pop()
                region.append((i, j))
                open_water = (i in (0, rows - 1)
                              or j in (0, cols - 1))
                for x, y in ((i+1, j), (i-1, j), (i, j+1), (i, j-1)):
                    if (0 <= x < rows and 0 <= y < cols
                            and land[x][y] == "~"
                            and (x, y) not in seen):
                        seen.add((x, y))
                        stack.append((x, y))
            if not open_water:
                for i, j in region:
                    land[i][j] = "."
```

# Tests
```tests
entry = "fill_ponds"
inplace = 0
examples = [
    (([list("...."), list(".~~."), list("..~."), list(".~..")],), [list("...."), list("...."), list("...."), list(".~..")], "the pond of three is filled, the water at the lower border stays"),
    (([list(".~."), list(".~."), list("...")],), [list(".~."), list(".~."), list("...")], "connected to the upper border"),
]
edges = [(([["~"]],), "single"), (([list("~~~"), list("~~~"), list("~~~")],), "all-equal"), (([list("...")],), "one-row"), (([list("....."), list(".~~~."), list(".~.~."), list(".~~~."), list(".....")],), "ring"), (([list("~...."), list("~~~~."), list("...~."), list(".~.~."), list(".....")],), "winding"), (([list("~~~~~"), list("~...~"), list("~.~.~"), list("~...~"), list("~~~~~")],), "pond-in-a-ring")]
def gen(rng):
    c = rng.randint(1, 6)
    return ([[rng.choice("~~.") if rng.random() < 0.8 else "." for _ in range(c)] for _ in range(rng.randint(1, 6))],)
def big(rng, n):
    return ([["." if r in (0, n - 1) or c in (0, n - 1) or rng.random() < 0.03 else "~" for c in range(n)] for r in range(n)],)
sizes = [20, 50, 120]
```
