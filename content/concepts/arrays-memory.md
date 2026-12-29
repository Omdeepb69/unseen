---
id: arrays-memory
claim: A list finds any position in one step because every place has the same width. That same layout makes inserting slow.
minutes: 20
---
## say: Position 700,000, please
`a[3]` and `a[700_000]` take the same time. How can a computer reach the 700,000th item without passing the ones before it?

Think of a street where every house is exactly 8 metres wide and the first begins at metre 4,000. Where does house 700,000 begin?

You do not walk. You calculate: 4,000 + 700,000 × 8.

## say: Memory is one long street
Memory is a row of numbered bytes. The number of a byte is its **address**.

An **array** is a block of neighbouring places, all the same width. So the address of item i is

**start + i × width.**

One multiplication, one addition, one jump. That is why indexing is O(1), for any i and any length.

It works only under two conditions: the places have **equal width**, and they lie **without gaps** next to each other. Everything an array does well or badly follows from these two.

## predict: Compute an address
A block begins at address 4000, and each place is 8 bytes wide. Where does the item with index 5 begin?

```python
start, width = 4000, 8
index = 5
print(start + index * width)
```

- ( ) 4032 :: That is the fifth item counted from 1. Index 5 has five places before it, not four.
- (x) 4040 :: 5 places of 8 bytes lie before it. Index 0 has an offset of 0, which is why counting from 0 is natural here.
- ( ) 4005 :: Addresses count bytes, not items.

## say: But a Python list holds anything
`[7, "seven", [7, 7]]` contains things of different sizes. How can the places be equal?

A Python list does not store the items. Each place holds a **reference**, the address of an object somewhere else. A reference is 8 bytes on a 64-bit device, whatever it points to.

So `a[i]` is two jumps: compute the place, read the address there, go to the object.

This explains a lot. Two places can refer to the *same* object. `b = a[:]` copies the references, not the objects. And a list of a million numbers needs more memory than a million numbers.

## run: Weigh a list
`getsizeof` shows the size of one object without the things it refers to. Sizes are for a 64-bit device.

```python
import sys
from array import array

n = 1000
numbers = list(range(1000, 1000 + n))
print("list of references:", sys.getsizeof(numbers))
print("one int object:    ", sys.getsizeof(numbers[0]))
packed = array("i", numbers)       # 4 bytes per number
print("packed array:      ", sys.getsizeof(packed))
```

## predict: Two names for one row
What happens here?

```python
row = [0, 0]
grid = [row] * 3
grid[0][0] = 5
print(grid)
```

- ( ) [[5, 0], [0, 0], [0, 0]] :: That needs three separate rows, as `[[0, 0] for _ in range(3)]` creates them.
- ( ) [[5, 5], [0, 0], [0, 0]] :: Only one place of the row changes, not both.
- (x) [[5, 0], [5, 0], [5, 0]] :: `* 3` copied the reference three times. All three places lead to the same row.

## key: The price of no gaps
Equal places without gaps: any index in one step.

No gaps also means: to insert or remove in the middle, everything behind must move. Reading by index is O(1), changing the front is O(n).

## watch: Making room
Insert 99 at index 1. The items move from the **back**, each one place to the right. Watch what `i` does, and think about what would happen in the other direction.

```python
def insert_at(a, index, value):
    a.append(None)               # one free place at the end
    i = len(a) - 1
    while i > index:
        a[i] = a[i - 1]          # move right
        i -= 1
    a[index] = value

shelf = [10, 20, 30, 40]
insert_at(shelf, 1, 99)
print(shelf)
```

## quiz: Why start at the back?
What happens to [10, 20, 30, 40, None] if you move items to the right beginning at index 1 instead?

- ( ) The same, only slower :: Order matters here, because each move overwrites a place.
- (x) 20 is copied into every place behind it :: a[2] = a[1] destroys the 30 before it was moved. Then a[3] = a[2] copies the 20 again.
- ( ) An IndexError, since the list is too short :: The free place exists. The code runs and gives a wrong result, which is worse.

## fill: Remove in the middle
Remove the item at `index` without `del`, `pop(index)` or slicing. Close the gap by moving the later items to the left, then drop the last place.

- hint: To move left, each place takes the value of its right neighbour.
- hint: Which place is the last one that has a right neighbour?

```python
def remove_at(a, index):
    for i in range(index, ___):
        a[i] = ___
    a.pop()
```

```tests
entry = "remove_at"
inplace = 0
cases = [(([10, 20, 30, 40], 1), [10, 30, 40]), (([10, 20, 30], 0), [20, 30], "first"), (([10, 20, 30], 2), [10, 20], "last"), (([7], 0), [], "only one")]
```

```solution
def remove_at(a, index):
    for i in range(index, len(a) - 1):
        a[i] = a[i + 1]
    a.pop()
```

## say: Neighbours are cheap
A processor does not fetch single bytes from memory. It fetches a **cache line**, usually 64 bytes. If you read one place of an array, its neighbours arrive as well.

So going through an array in order is much faster than jumping around in it, although both are O(n). This is called **locality**.

Grids stored row by row follow the same rule: walk along the rows, not down the columns. In Python the effect is weaker, because the references lead elsewhere. In C++ it can make a factor of 10.

## say: A grid in one row
Memory has one dimension. A grid with `cols` columns is stored row after row, and cell (r, c) sits at

**r × cols + c.**

Going back: `r = index // cols` and `c = index % cols`, or both at once with `divmod(index, cols)`.

You multiply by the number of **columns**, because that is the length of each row you skip. Using the number of rows is a classic mistake that stays invisible on square grids.

## lab: memory
Run “Grid trap” and count how many separate rows each grid has. Then edit the code: build a list that holds the same inner list twice, change it through one position, and predict the drawing before you run it.

## order: Flatten and find
Build a program that stores a 2 × 3 grid in one flat list and reads the cell in row 1, column 2. It prints 6 and then (1, 2).

```python
grid = [[1, 2, 3], [4, 5, 6]]
cols = len(grid[0])
flat = []
for row in grid:
    flat.extend(row)
index = 1 * cols + 2
print(flat[index])
print(divmod(index, cols))
```

```distract
cols = len(grid)
    flat.append(row)
```

## optimise: Many removals at once
Remove every occurrence of `value` from `a`, in place. This version is correct, but each `pop(i)` moves everything behind it, so it is O(n²) if there are many matches.

Do it in one pass, moving each kept item only once.

- hint: Read with one index and write with another. The write index marks the end of the kept items.
- hint: At the end, cut off the rest with `del a[write:]`. Cutting at the end moves nothing.

```python
def remove_all(a, value):
    i = 0
    while i < len(a):
        if a[i] == value:
            a.pop(i)
        else:
            i += 1
```

```tests
entry = "remove_all"
inplace = 0
cases = [(([3, 1, 3, 2], 3), [1, 2]), (([3, 3], 3), [], "all"), (([1, 2], 9), [1, 2], "none"), (([], 1), [], "empty"), (([1, 3, 3, 4], 3), [1, 4], "neighbours")]
def big(rng, n): return ([i % 2 for i in range(n)], 0)
sizes = [50000, 200000, 600000]
```

```solution
def remove_all(a, value):
    write = 0
    for x in a:
        if x != value:
            a[write] = x
            write += 1
    del a[write:]
```

## write: Turn the grid
A grid is stored row by row in the flat list `cells`, with `cols` columns. Return a flat list with the same grid **transposed**: old columns become new rows.

[1, 2, 3, 4, 5, 6] with 3 columns is the grid 1 2 3 / 4 5 6. Transposed it is 1 4 / 2 5 / 3 6, so return [1, 4, 2, 5, 3, 6].

- hint: The result lists column 0 from top to bottom, then column 1, and so on.
- hint: Cell (r, c) sits at r * cols + c. How many rows are there?

```python
def transpose(cells, cols):
    pass
```

```tests
entry = "transpose"
cases = [(([1, 2, 3, 4, 5, 6], 3), [1, 4, 2, 5, 3, 6]), (([1, 2, 3, 4], 2), [1, 3, 2, 4], "square"), (([1, 2, 3], 3), [1, 2, 3], "one row"), (([1, 2, 3], 1), [1, 2, 3], "one column"), (([], 4), [], "empty")]
```

```solution
def transpose(cells, cols):
    rows = len(cells) // cols
    return [cells[r * cols + c]
            for c in range(cols) for r in range(rows)]
```

## recall: Why is reading a[i] O(1) for any i?
All places have the same width and lie next to each other, so the address is start + i × width. No other item is touched.

## recall: How can a Python list hold items of different sizes and still index in O(1)?
Its places hold references of equal size. The objects themselves are stored elsewhere.

## recall: Why does `[[0] * 3] * 2` cause trouble?
The outer `*` copies the reference to one row. Changing a cell in one row changes it in both. Create each row separately with a comprehension.

## recall: When you shift items right to make room, why must you start at the end?
Going forward would overwrite the next item before it has been moved, and the first value would spread over the rest.

## recall: How do you convert between a cell (r, c) and a flat index?
index = r × cols + c, and back with divmod(index, cols). Use the number of columns, not rows.
