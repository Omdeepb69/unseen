---
id: table-diagonal
title: Gold on the diagonal
level: 1
concepts: [grids, loops]
lookalikes: [dicts-sets, sort-keys, recursion]
tier: core
minutes: 10
signature: def gold_total(n: int) -> int:
tell: Only the cells whose row and column are equal are needed, so one loop replaces two.
transfer: false
related: [orchard-columns]
---
# Statement
A school paints a multiplication table on a wall. It has `n` rows and `n` columns. Counting from 1, the cell in row r and column c shows r × c.

The cells from the top left corner to the bottom right corner are painted gold. Return the sum of the gold numbers.

# Constraints
- 1 ≤ n ≤ 100,000

# Hints
1. Write down the table for n = 3 and circle the gold cells. What do their rows and columns have in common?
2. How many gold cells are there, compared with all cells?
3. In row r, the only gold cell is in column r. Which number does it show?

# Coach
## Which cells are gold?
- ( ) Those with r + c equal to n + 1 :: That is the other diagonal, from the top right to the bottom left.
- ( ) Those in the last row :: The last row has only one gold cell, the last one.
- (x) Those with r equal to c :: The corner at the top left is (1, 1). One step down and one step right keeps the two numbers equal.

## n is 100,000. How many cells does the table have?
- ( ) 200,000 :: That adds rows and columns. Every row has a full set of columns.
- ( ) 100,000 :: That is the number of gold cells.
- (x) 10,000,000,000 :: 100,000 rows of 100,000 cells. Python needs more than a quarter of an hour to visit them all.

## What is the cheapest way to reach all gold cells?
- (x) One loop over r, using r × r :: The column is known as soon as the row is. No search is needed.
- ( ) Two loops with the test r == c :: Correct, but for every gold cell it visits n - 1 others for nothing.
- ( ) Build the table first, then read the diagonal :: Building it costs n² steps and a lot of memory.

# Brute
time: O(n²)
space: O(1)
Visit every cell and add the number if row and column agree. It follows the statement word for word. For n = 1,000 it looks at 1,000,000 cells to use 1,000.

```python
def gold_total(n):
    total = 0
    for r in range(1, n + 1):
        for c in range(1, n + 1):
            if r == c:
                total += r * c
    return total
```

# Optimal
time: O(n)
space: O(1)
The gold cell of row r is in column r and shows r × r. Go through the rows once and add the squares.

```python
def gold_total(n):
    total = 0
    for r in range(1, n + 1):
        total += r * r
    return total
```

# Idiomatic
time: O(1)
space: O(1)
The sum of the first n squares has a known formula: n(n + 1)(2n + 1) / 6. The product is always divisible by 6, so `//` loses nothing.

```python
def gold_total(n):
    return n * (n + 1) * (2 * n + 1) // 6
```

# Correctness
Every row r contains exactly one cell with column r, so the loop visits each gold cell once and no other cell. The cell shows r × c = r × r. After round r, `total` is the sum of the gold numbers in rows 1 to r, and after round n it covers the whole diagonal.

# Wrong turns
- Counting from 0 and forgetting it: `range(n)` with `r * r` leaves out n² and adds a useless 0.
- Adding the two diagonals. Only one is gold.
- Building the whole table for a large n: with 100,000 rows the memory runs out long before the sum is ready.

# Interview
- What if both diagonals are gold? => Add r × (n + 1 - r) for the other one. If n is odd, the middle cell lies on both, so subtract it once.
- What if you get any grid instead of the table? => The same loop with `grid[r][r]`. The formula no longer applies, because the numbers follow no rule.
- How would you find the formula yourself? => Compute the first few sums, then prove your guess by induction: adding (n + 1)² to the formula for n must give the formula for n + 1.

# Edge cases
- n = 1: one cell, and it is gold. The answer is 1.
- n = 2: 1 + 4 = 5.
- The largest n: the sum has 15 digits, which Python handles without extra care.

# Bug
tag: off-by-one
`range(1, n)` stops before n, so the last and largest gold number is missing. For n = 3 it returns 5 instead of 14.

```python
def gold_total(n):
    total = 0
    for r in range(1, n):
        total += r * r
    return total
```

# Tests
```tests
entry = "gold_total"
examples = [
    ((3,), 14, "1 + 4 + 9"),
    ((1,), 1, "a single cell"),
]
edges = [((2,), "small"), ((10,), "round"), ((101,), "odd")]
def gen(rng):
    return (rng.randint(1, 30),)
def big(rng, n):
    return (n,)
sizes = [1500, 4000, 12000]
```
