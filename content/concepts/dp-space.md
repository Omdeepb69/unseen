---
id: dp-space
claim: Keep only the cells the future will still read. Everything else may be overwritten.
minutes: 22
---
## say: A table that does not fit
You compare two texts of 5,000 characters each, with one cell for every pair of positions. That is 25 million cells. The running time might be bearable. The memory is another matter.

A Python list stores an 8-byte reference per cell, before counting the numbers themselves.

## predict: The bill
The first number is the full table in megabytes. The second is two rows of it in **kilobytes**.

```python
n, reference = 5000, 8
print(n * n * reference // 10**6, 2 * n * reference // 10**3)
```

- (x) 200 80 :: 200 MB against 80 KB. If two rows are enough, the table is 2,500 times larger than it needs to be.
- ( ) 200 80000 :: 2 × 5,000 × 8 is 80,000 bytes. Divided by 1,000 that is 80 kilobytes.
- ( ) 25 10 :: Those are the numbers of cells, in millions and thousands. Each reference takes 8 bytes.

## say: Look at the arrows again
In a cheapest-route table, a cell reads the one above and the one to the left. So row 7 reads row 6 and itself. Row 5 will never be read again.

Ask the state question about the *table*: what must be remembered about the finished rows so that the next row can be computed? Only the last one.

That gives the first saving: two lists, `previous` and `current`.

## run: Two rows
Print `current` for every row and compare it with the full table you would have drawn.

```python
def cheapest(toll):
    inf = float("inf")
    previous = [0] + [inf] * (len(toll[0]) - 1)
    for row in toll:
        current = []
        for c, price in enumerate(row):
            left = current[c - 1] if c > 0 else inf
            current.append(price + min(previous[c], left))
        print(current)
        previous = current
    return previous[-1]

print(cheapest([[1, 3, 1], [1, 5, 1], [4, 2, 1]]))
```

## watch: One row is enough
Now a single list. Before the update, `row[c]` still holds the value from the row above. After it, `row[c]` belongs to the current row.

```python
def routes(rows, cols):
    row = [1] * cols
    for r in range(1, rows):
        for c in range(1, cols):
            row[c] = row[c] + row[c - 1]
    return row[-1]

print(routes(4, 4))
```

## quiz: Old or new?
In `row[c] = row[c] + row[c - 1]`, with `c` running from left to right, what are the two values on the right side?

- ( ) Both come from the row above :: `row[c - 1]` was updated one step earlier in this same pass.
- (x) `row[c]` is from the row above, `row[c - 1]` is already from the current row :: That is exactly "above plus left", which is why the one-row version is correct.
- ( ) `row[c]` is from the current row, `row[c - 1]` from the row above :: The other way round. `row[c]` is about to be overwritten, so it still holds the old value.

## key: Know the age of every cell
When you overwrite in place, every read is either **old** (last row) or **new** (this row).

Reads to the left are new when you go left to right, and old when you go right to left.

Choose the direction that gives the age your recurrence needs.

## fix: One row, wrong age
Each entry of the next line is the old entry plus its **old** left neighbour: `[1, 3, 3, 1]` becomes `[1, 4, 6, 4, 1]`. The function should return line `n` of this triangle, starting with line 0 = `[1]`. It returns `[1, 2, 3]` for n = 2 instead of `[1, 2, 1]`.

- hint: Trace the second pass. When cell 2 reads cell 1, has cell 1 been changed already?
- hint: The recurrence needs the old left neighbour. In which direction must you walk so that the left cell is updated later?

```python
def triangle_line(n):
    row = [1] + [0] * n
    for _ in range(n):
        for c in range(1, n + 1):
            row[c] += row[c - 1]
    return row
```

```tests
entry = "triangle_line"
cases = [((2,), [1, 2, 1]), ((0,), [1], "first line"), ((1,), [1, 1]), ((4,), [1, 4, 6, 4, 1]), ((6,), [1, 6, 15, 20, 15, 6, 1])]
```

```solution
def triangle_line(n):
    row = [1] + [0] * n
    for _ in range(n):
        for c in range(n, 0, -1):
            row[c] += row[c - 1]
    return row
```

## say: The diagonal problem
Some recurrences read three cells: above, left **and** the corner above-left. Now one row is not quite enough. You need `row[c - 1]` in both ages: new for "left", old for "corner".

The fix is one extra variable. Before overwriting a cell, save its old value. In the next step it is the corner.

The invariant: when cell `c` is computed, `corner` holds the old value of cell `c - 1`.

## order: One row and a saved corner
Routes with moves right, down and diagonal. Put the lines in order. The save must happen before the overwrite.

```python
def routes(rows, cols):
    row = [1] * cols
    for _ in range(rows - 1):
        corner = 1
        for c in range(1, cols):
            above = row[c]
            row[c] = above + row[c - 1] + corner
            corner = above
    return row[-1]
print(routes(3, 3))
```

```distract
            corner = row[c]
            corner = row[c - 1]
```

## predict: Two names, one list
Someone wants two rows but writes `current = previous`. Each cell should become the old left neighbour plus 1. What is printed?

```python
previous = [0, 0, 0, 0]
current = previous
for c in range(1, 4):
    current[c] = previous[c - 1] + 1
print(current)
```

- ( ) [0, 1, 1, 1] :: That would be right with two separate lists. Assignment does not copy.
- ( ) [0, 0, 0, 0] :: The loop does write into the list.
- (x) [0, 1, 2, 3] :: Both names refer to the same list, so each step reads the value written one step before. Use `previous[:]` or build a new list.

## say: What you give up
Overwritten rows are gone. If you need the **route** and not only its cost, you cannot walk back through a table that no longer exists. The next lesson needs the full table, or a separate record of the choices.

Three more practical points:

- Put the **shorter** dimension in the row. Two texts of 20 and 100,000 characters need 21 cells, not 100,001.
- One-dimensional tables with a reach of two shrink to two variables.
- Save memory last. First make the full table correct, because it is much easier to inspect.

## quiz: How many rows does this need?
A recurrence reads `t[i - 1][j]`, `t[i - 2][j]` and `t[i][j - 1]`. How much must be kept?

- ( ) One row :: `t[i - 1][j]` and `t[i - 2][j]` sit in the same column with different ages. One cell cannot hold both.
- (x) The two previous rows and the current one :: The reach in i is 2. The current row may reuse the storage of the oldest one if you overwrite it carefully.
- ( ) The full table, because there are three reads :: The number of reads does not matter. How far back they go does.

## write: Longest shared block
Two strings. Return the length of the longest block of **consecutive** characters that appears in both. For `"abcdef"` and `"zcdez"` it is 3, the block `cde`.

`t[i][j]` is the length of the shared block that **ends** at `a[i - 1]` and `b[j - 1]`: one more than `t[i - 1][j - 1]` if the characters match, otherwise 0. Use a single row.

- hint: The only cell you read is the corner, so you need the old left neighbour.
- hint: Go through the row from right to left. Then `row[j - 1]` has not been touched yet.
- hint: A block can end anywhere, so the answer is the largest value ever written, not the last cell. Mismatches must write 0.

```python
def shared_block(a, b):
    pass
```

```tests
entry = "shared_block"
cases = [(("abcdef", "zcdez"), 3), (("aaaa", "aa"), 2, "repeats"), (("abc", "xyz"), 0, "nothing shared"), (("", "abc"), 0, "empty"), (("banana", "ananas"), 5), (("abab", "baba"), 3)]
def big(rng, n): return ("".join(rng.choice("ab") for _ in range(n)), "".join(rng.choice("ab") for _ in range(n)))
sizes = [100, 300, 900]
```

```solution
def shared_block(a, b):
    row = [0] * (len(b) + 1)
    best = 0
    for x in a:
        for j in range(len(b), 0, -1):
            row[j] = row[j - 1] + 1 if x == b[j - 1] else 0
            best = max(best, row[j])
    return best
```

## recall: How do you decide how many rows of a table to keep?
Look at how far back the recurrence reads in the row index. A reach of 1 needs one previous row, a reach of 2 needs two.

## recall: In a one-row update, when do you walk right to left?
When the recurrence needs the old value of a cell to the left. Walking right to left updates that cell later, so it is still old when you read it.

## recall: The recurrence reads above, left and the corner. How does one row suffice?
Save the old value of each cell before overwriting it. In the next step, that saved value is the corner.

## recall: What do you lose by keeping only one row?
The ability to walk back through the table and recover the choices behind the answer.

## recall: Why should you not start with the space-saving version?
Its cells change meaning during the run, so mistakes are hard to see. A correct full table is easy to inspect and gives you something to compare against.
