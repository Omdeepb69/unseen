---
id: grids
claim: A grid is a list of rows, so grid[r][c] first picks the row and then the place in it.
minutes: 24
---
## say: Two things that change
A cinema has 3 rows with 4 seats each. You want to print a label for every seat: row 0 seat 0, row 0 seat 1, and so on.

One loop can count the seats in a single row. But you need that whole loop again for the next row. The step you want to repeat is itself a loop.

## watch: A loop inside a loop
For each value of `r`, the inner loop runs from start to finish. Then `r` moves on and the inner loop starts again from 0.

Watch how `c` races while `r` stands still.

```python
for r in range(2):
    for c in range(3):
        print(r, c)
    print("end of row", r)
```

## quiz: Count the rounds
How often does the innermost line run in the cinema with 3 rows of 4 seats?

- ( ) 7 times :: Adding would be right for two loops one after the other. Here the inner loop runs again in every round of the outer one.
- (x) 12 times :: Each of the 3 outer rounds runs the inner loop 4 times: 3 × 4.
- ( ) 4 times :: That is one row.

## predict: The inner loop can depend on the outer one
Four people meet and each pair shakes hands once. `j` starts after `i`, so no pair appears twice. What does this print?

```python
count = 0
for i in range(4):
    for j in range(i + 1, 4):
        count += 1
print(count)
```

- ( ) 16 :: That is every i with every j, including people shaking their own hand.
- ( ) 12 :: That still counts each pair twice, once from each side.
- (x) 6 :: The inner loop runs 3, 2, 1 and 0 times. For n people that is n(n - 1)/2.

## run: A list whose items are lists
A **grid** is a list of rows, and each row is a list. `grid[1]` is a whole row. `grid[1][2]` takes that row and then picks index 2 from it.

`len(grid)` is the number of rows. `len(grid[0])` is the number of columns.

```python
grid = [
    [3, 1, 4],
    [1, 5, 9],
]
print(grid[1])
print(grid[1][2])
print(len(grid), len(grid[0]))
grid[0][0] = 7
print(grid)
```

## watch: Down a column
A row is a list you can take as a whole. A column is not stored anywhere. You collect it by keeping `c` fixed and moving `r`.

```python
grid = [
    [3, 1, 4],
    [1, 5, 9],
    [2, 6, 5],
]
c = 1
total = 0
for r in range(len(grid)):
    total += grid[r][c]
print(total)
```

## predict: The shortcut that is a trap
`[0] * 3` makes `[0, 0, 0]`. It is tempting to do the same for rows. What does this print?

```python
grid = [[0] * 3] * 2
grid[0][0] = 5
print(grid)
```

- ( ) [[5, 0, 0], [0, 0, 0]] :: That is what you want, and it needs two separate rows. `* 2` repeats a reference to one row.
- ( ) [[5, 5, 5], [0, 0, 0]] :: Only one position in the row was assigned. The surprise is in the other direction.
- (x) [[5, 0, 0], [5, 0, 0]] :: There is only one inner list and the grid holds it twice. This is the sharing you met in [[lists]].

## say: Make each row fresh
Create a new row in every round of a loop, so that each is its own list:

```python
grid = []
for r in range(rows):
    grid.append([0] * cols)
```

`[0] * cols` is safe. It repeats the number 0, and a number cannot be changed in place. Only the outer repetition was the problem.

Copying has the same trap. `grid[:]` makes a new outer list that still holds the **same rows**. To copy a grid, copy each row.

## run: Looking at the neighbours
Many grid questions ask about the cells above, below, left and right. Instead of four nearly equal blocks of code, list the four moves as `[change in row, change in column]`.

Before reading a cell, check that it is inside the grid. Try the corner `r = 0`, `c = 0`.

```python
grid = [[3, 1, 4], [1, 5, 9], [2, 6, 5]]
moves = [[-1, 0], [1, 0], [0, -1], [0, 1]]
r = 0
c = 1
for move in moves:
    nr = r + move[0]
    nc = c + move[1]
    if 0 <= nr < 3 and 0 <= nc < 3:
        print("neighbour", grid[nr][nc])
```

## quiz: What if you forget the check?
You ask for the cell above `grid[0][1]` without checking first. What happens?

- (x) You silently get a cell from the last row :: `grid[-1]` is the last row. No error appears and the answer is wrong, which is worse than a crash.
- ( ) IndexError, because row -1 does not exist :: Below the last row you would get an error. Above the first one, Python has a meaning for -1.
- ( ) None, because the cell is empty :: Python never returns None for a position. It gives an item or raises an error.

## order: Multiplication table
Build the 3 by 4 table in which row r, column c holds (r + 1) × (c + 1).

```python
def table(rows, cols):
    grid = []
    for r in range(rows):
        row = []
        for c in range(cols):
            row.append((r + 1) * (c + 1))
        grid.append(row)
    return grid
print(table(3, 4))
```

```distract
            grid.append(row)
    row = [[0] * cols] * rows
```

## fix: Rows become columns
`flip(grid)` should turn rows into columns: `[[1, 2, 3], [4, 5, 6]]` becomes `[[1, 4], [2, 5], [3, 6]]`. It works for square grids and fails for this one.

- hint: How many rows does the new grid have? And how long is each?
- hint: Each new row is one old column. The outer loop must go through the old columns.

```python
def flip(grid):
    rows = len(grid)
    cols = len(grid[0])
    out = []
    for c in range(rows):
        row = []
        for r in range(cols):
            row.append(grid[r][c])
        out.append(row)
    return out
```

```tests
entry = "flip"
cases = [(([[1, 2, 3], [4, 5, 6]],), [[1, 4], [2, 5], [3, 6]]), (([[1, 2], [3, 4]],), [[1, 3], [2, 4]], "square"), (([ [7] ],), [ [7] ], "one cell"), (([[1], [2], [3]],), [[1, 2, 3]], "one column")]
```

```solution
def flip(grid):
    rows = len(grid)
    cols = len(grid[0])
    out = []
    for c in range(cols):
        row = []
        for r in range(rows):
            row.append(grid[r][c])
        out.append(row)
    return out
```

## write: High points
`grid` holds the heights of a piece of land. A cell is a **high point** if it is strictly higher than each of its neighbours above, below, left and right. Neighbours outside the grid do not exist.

Return the number of high points.

- hint: Solve a smaller question first: a function that says whether the cell at r, c is a high point.
- hint: Go through the four moves. One neighbour inside the grid that is as high or higher is enough to say no.
- hint: You may say yes only after all four moves were checked.

```python
def high_points(grid):
    pass
```

```tests
entry = "high_points"
cases = [(([[1, 9, 1], [2, 3, 8], [1, 1, 1]],), 2), (([ [5] ],), 1, "no neighbours"), (([[4, 4], [4, 4]],), 0, "all equal"), (([[3, 1, 2]],), 2, "one row"), (([[1, 2], [3, 4]],), 1), (([[9, 1, 9], [1, 1, 1], [9, 1, 9]],), 4, "corners")]
```

```solution
def is_high(grid, r, c):
    moves = [[-1, 0], [1, 0], [0, -1], [0, 1]]
    for move in moves:
        nr = r + move[0]
        nc = c + move[1]
        inside = 0 <= nr < len(grid) and 0 <= nc < len(grid[0])
        if inside and grid[nr][nc] >= grid[r][c]:
            return False
    return True

def high_points(grid):
    count = 0
    for r in range(len(grid)):
        for c in range(len(grid[0])):
            if is_high(grid, r, c):
                count += 1
    return count
```

## key: Row first, own row each
`grid[r][c]` picks row r, then item c in it. A grid with R rows and C columns has R × C cells, so visiting all of them takes R × C steps.

Every row must be a list of its own. Check the bounds before you read a neighbour, because -1 is a legal index.

## recall: Why does [[0] * 3] * 2 behave strangely when you change one cell?
Both outer places hold the same inner list, so a change in one row shows in the other. Build each row separately inside a loop.

## recall: Why is reading grid[r - 1][c] without a check more dangerous than grid[r + 1][c]?
Below the last row Python raises IndexError. Above the first row the index is -1, which means the last row, so you get a wrong value without any error.

## recall: How many times does the body of two nested loops run, with R and C rounds?
R × C times. The inner loop runs completely for every single round of the outer loop.

## recall: How do you visit every pair of positions in a list exactly once?
Outer `i` from 0, inner `j` from i + 1. That gives n(n - 1)/2 pairs, with no item paired with itself and no pair twice.

## recall: You copied a grid with copy = grid[:], changed copy[0][0], and the original changed too. Why?
The slice copies only the outer list. Both outer lists hold the same row lists. Copy every row as well.
