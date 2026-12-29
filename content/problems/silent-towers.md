---
id: silent-towers
title: Towers that never see each other
level: 4
concepts: [backtracking, bitmasks]
lookalikes: [dp-grid, greedy, graph-modelling]
tier: interview
minutes: 35
signature: def tower_plans(n: int) -> int:
tell: Place one item per row under rules that involve only the items already placed, for a small n.
transfer: false
related: [running-orders, letter-tiles]
---
# Statement
A square field is divided into n × n plots. Exactly n radio towers must be built, each on its own plot.

A tower sends beams in eight directions: along its row, along its column and along both diagonals, without any limit. No tower may stand in the beam of another one.

Return the number of different ways to place the n towers. Plans that are rotations or mirror images of each other count separately.

# Constraints
- 1 ≤ n ≤ 10

# Hints
1. How many towers can stand in one row? So how many stand in each row exactly?
2. Decide row by row in which column the tower goes. When you add a tower, which earlier facts do you need?
3. Going down-right, row − column never changes. Going down-left, row + column never changes.
4. Keep three sets: used columns, used values of row − column, and used values of row + column. Testing a plot is then three lookups.

# Coach
## Why is it enough to choose one column per row?
- (x) n towers in n rows with at most one per row means exactly one per row :: That reduces the choices from any n of n² plots to n columns in each of n rows.
- ( ) Because towers in different rows never see each other :: They can, along columns and diagonals.
- ( ) Because the field is symmetric :: The symmetry is not used here. All plans count separately.

## Two towers stand at (1, 4) and (3, 2), as (row, column). Do they see each other?
- ( ) No, rows and columns differ :: The diagonals count as well.
- ( ) Yes, because 1 - 4 equals 3 - 2 :: -3 and 1 are different. This is the wrong diagonal.
- (x) Yes, because 1 + 4 equals 3 + 2 :: Both lie on the down-left diagonal with the sum 5.

## What must happen after the recursive call returns?
- ( ) Nothing, the sets are rebuilt in every row :: They are shared by the whole search and not rebuilt.
- ( ) All three sets are cleared :: The towers in the rows above are still standing.
- (x) The column and both diagonals of this tower are released :: Only the changes made for this tower are undone, so that the next column starts from the same state.

# Brute
time: O(n · n!)
space: O(n)
One tower per row and per column means that every plan is a permutation of the columns. Create all of them and check the diagonals at the end. A clash in the first two rows is found again for every way to fill the rest.

```python
from itertools import permutations

def tower_plans(n):
    count = 0
    for columns in permutations(range(n)):
        falling = {row - col for row, col in enumerate(columns)}
        rising = {row + col for row, col in enumerate(columns)}
        if len(falling) == n and len(rising) == n:
            count += 1
    return count
```

# Optimal
time: O(n!) at worst, far less in practice
space: O(n)
Place towers row by row, and test each plot against the used columns and diagonals before going deeper. For n = 10 the search enters about 35,000 states instead of 3,628,800 orders.

```python
def tower_plans(n):
    columns, falling, rising = set(), set(), set()

    def go(row):
        if row == n:
            return 1
        plans = 0
        for col in range(n):
            if (col in columns or row - col in falling
                    or row + col in rising):
                continue
            columns.add(col)
            falling.add(row - col)
            rising.add(row + col)
            plans += go(row + 1)
            columns.remove(col)
            falling.remove(row - col)
            rising.remove(row + col)
        return plans

    return go(0)
```

# Idiomatic
time: O(n!) at worst, with a smaller constant
space: O(n)
The three sets as three integers. When you move to the next row, the diagonals move by one column, which is a shift. The masks are passed as arguments, so there is nothing to undo. The loop visits free columns only.

```python
def tower_plans(n):
    full = (1 << n) - 1

    def go(columns, left, right):
        if columns == full:
            return 1
        plans = 0
        free = full & ~(columns | left | right)
        while free:
            bit = free & -free           # lowest free column
            free ^= bit
            plans += go(columns | bit, (left | bit) << 1,
                        (right | bit) >> 1)
        return plans

    return go(0, 0, 0)
```

# Correctness
**The three tests are complete.** Two plots lie on a common falling diagonal exactly when row − column is equal, and on a common rising diagonal exactly when row + column is equal. Rows cannot clash, because each row gets one tower.

**Every plan is counted once.** A valid plan has one tower in each row. The search tries every column in row 0, and by induction reaches the plan's first k rows, because none of its towers clash. The column in each row determines the path, so there is only one path per plan.

**Undo.** The three values of a new tower were not in the sets before, or it would have been rejected. So removing them restores exactly the earlier state.

# Wrong turns
- Checking neighbouring rows only. In rows 0 and 2 the columns 0 and 2 clash as well.
- Marking attacked plots in a grid of True and False. When a tower is removed, plots that another tower also attacks are set free by mistake. Counters or the three sets avoid this.
- Counting one plan and multiplying by 8 for the symmetries. Some plans are their own mirror image or rotation.

# Interview
- What changes if you need the plans themselves? => Keep the chosen columns in a list and store a copy at the last row.
- How could you halve the work? => Put the first tower only in the left half of row 0 and double the result. For odd n, count the middle column separately.
- Is there a formula? => None is known. Even with strong pruning the count grows too quickly for large n. Finding one single plan is easy, however: there are direct constructions for every n from 4 on.

# Edge cases
- n = 1: one plan
- n = 2 and n = 3: no plan
- n = 4: two plans, mirror images of each other

# Bug
tag: missing-constraint
Only the columns and one kind of diagonal are checked. Towers on a rising diagonal see each other without being noticed. For n = 3 the code already finds plans, although there are none.

```python
def tower_plans(n):
    columns, falling = set(), set()

    def go(row):
        if row == n:
            return 1
        plans = 0
        for col in range(n):
            if col in columns or row - col in falling:
                continue
            columns.add(col)
            falling.add(row - col)
            plans += go(row + 1)
            columns.remove(col)
            falling.remove(row - col)
        return plans

    return go(0)
```

# Tests
```tests
entry = "tower_plans"
examples = [
    ((4,), 2, "Columns 1, 3, 0, 2 from top to bottom, and the mirror image."),
    ((1,), 1, "A single tower sees nobody."),
    ((3,), 0, "Two towers always see each other."),
]
edges = [((2,), "impossible"), ((5,), "odd"), ((6,), "even"), ((8,), "larger")]
def gen(rng):
    return (rng.randint(1, 6),)
def big(rng, n):
    return (n,)
sizes = [6, 8, 10]
```
