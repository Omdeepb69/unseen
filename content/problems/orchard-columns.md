---
id: orchard-columns
title: Baskets per tree line
level: 1
concepts: [grids, lists]
lookalikes: [dicts-sets, sort-keys, recursion]
tier: core
minutes: 12
signature: def line_totals(harvest: list[list[int]]) -> list[int]:
tell: The data comes row by row, but the answer is asked per column.
transfer: false
related: [table-diagonal, rotate-scan]
---
# Statement
An orchard has several lines of trees. Every evening the pickers write one row into a notebook: how many baskets came from line 1, line 2, and so on. Every row has the same number of entries.

`harvest` is the notebook, one row per day. Return a list with the total of each line over all days.

# Constraints
- 1 ≤ len(harvest) ≤ 1,000
- 1 ≤ len(harvest[0]) ≤ 1,000
- 0 ≤ harvest[d][t] ≤ 10,000

# Hints
1. How many numbers does the answer have, one per day or one per line of trees?
2. With pencil and paper, you could add a new row to a line of totals at the bottom of the page. What would you do with each entry?
3. Start with a list of zeros, one per line. Every entry is added to the total at its own column.

# Coach
## The notebook has 7 rows of 4 entries. How long is the answer?
- ( ) 7 :: That would be one total per day.
- (x) 4 :: One total per line of trees, so the length is that of a row: `len(harvest[0])`.
- ( ) 28 :: That is the number of entries in the notebook.

## What does `sum(harvest[2])` give?
- ( ) The total of the third line of trees :: `harvest[2]` is a row. Rows are days.
- ( ) An error, because a row is not a number :: `sum` takes a list of numbers, and a row is one.
- (x) The total of the third day over all lines :: Adding a row is easy because it is stored as a list. A column has to be collected from all rows.

## You go through the notebook day by day. What must be remembered?
- (x) One running total per line of trees :: Each new row changes all the totals a little, so they all have to stay open until the last day.
- ( ) One running total :: There are several totals to report, and one number cannot hold them all.
- ( ) The previous day's row :: Once a row has been added, it is not needed any more.

# Brute
time: O(R · C)
space: O(C)
Finish one column at a time: keep the column fixed, walk down all days, note the total, and go to the next column.

```python
def line_totals(harvest):
    totals = []
    for t in range(len(harvest[0])):
        total = 0
        for d in range(len(harvest)):
            total += harvest[d][t]
        totals.append(total)
    return totals
```

# Optimal
time: O(R · C)
space: O(C)
Read the notebook in the order in which it was written. All totals grow together, row by row. The number of additions is the same, and it also works when rows arrive one at a time.

```python
def line_totals(harvest):
    totals = [0] * len(harvest[0])
    for row in harvest:
        for t in range(len(row)):
            totals[t] += row[t]
    return totals
```

# Idiomatic
time: O(R · C)
space: O(C)
`zip(*harvest)` passes every row to zip as its own argument and hands back the columns one after the other.

```python
def line_totals(harvest):
    return [sum(line) for line in zip(*harvest)]
```

# Correctness
After d rows, `totals[t]` is the sum of the first d entries in column t. At the start no row has been read and all totals are 0. Reading a row adds its entry t to `totals[t]` and to no other total. After the last row every total covers its whole column. No faster method is possible, because every entry changes the answer and must be read at least once.

# Wrong turns
- Returning the sums of the rows. In a square notebook the length fits, so the mistake is easy to miss.
- Mixing up the limits: `range(len(harvest))` for the columns works only for square grids.
- Setting the totals back to 0 inside the outer loop. Only the last day remains.

# Interview
- What if the rows have different lengths? => Decide what a missing entry means. If it means 0, `itertools.zip_longest(*harvest, fillvalue=0)` fills the gaps. Plain `zip` would silently drop columns.
- Which order is faster on a large grid? => In languages with compact arrays, row by row, because neighbours in memory are read together. In Python the effect is smaller.
- How would you add the row totals too? => In the same pass: append `sum(row)` for each row.

# Edge cases
- One day: the answer equals that row.
- One line of trees: the answer has one number.
- More columns than rows, and more rows than columns.
- All entries 0.

# Bug
tag: wrong-bound
The number of columns is taken from the number of rows. Square notebooks work. With fewer days than lines, columns are missing, and with more days there is an IndexError.

```python
def line_totals(harvest):
    totals = [0] * len(harvest)
    for row in harvest:
        for t in range(len(harvest)):
            totals[t] += row[t]
    return totals
```

# Tests
```tests
entry = "line_totals"
examples = [
    (([[3, 0, 2], [1, 4, 2]],), [4, 4, 4], "3 + 1, 0 + 4, 2 + 2"),
    (([[5], [1], [2]],), [8], "one line of trees over three days"),
]
edges = [(([[7, 8, 9]],), "one-row"), (([[0, 0], [0, 0]],), "zeros"), (([[1, 2], [3, 4], [5, 6]],), "more-rows"), (([ [6] ],), "single")]
def gen(rng):
    rows, cols = rng.randint(1, 5), rng.randint(1, 5)
    return ([[rng.randint(0, 9) for _ in range(cols)] for _ in range(rows)],)
```
