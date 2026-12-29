---
id: pythonic
claim: When the shape of the data is visible in the code, half of the index mistakes cannot happen.
minutes: 24
---
## say: Three index names for a simple idea
Two lists belong together: names and points. You want to print "1. Ann 40", "2. Bo 35".

```python
i = 0
while i < len(names):
    name = names[i]
    p = points[i]
    print(i + 1, name, p)
    i += 1
```

The idea is "for each name with its points". Most of the lines are about `i`. Every one of them is a place for a mistake.

## run: Take a value apart
A tuple is several values in a fixed order. You can **unpack** it: as many names on the left as there are values on the right.

The commas make the tuple. The round brackets are often optional.

```python
point = (3, 8)
x, y = point
print(x, y)

low, high = 2, 9
print(low, high)

first, *rest = [5, 6, 7]
print(first, rest)
```

## predict: Swap in one line
What does this print?

```python
a, b = 3, 8
a, b = b, a + b
print(a, b)
```

- (x) 8 11 :: The whole right side is worked out first with the old values: 8 and 3 + 8. Then both names move at once.
- ( ) 8 16 :: That would use the new `a` in `a + b`. The right side is finished before any name moves.
- ( ) 8 8 :: This is what two separate lines `a = b`, `b = a` would do. One line needs no helper name.

## run: enumerate and zip
`enumerate(items)` hands out pairs of index and value. An optional `start` changes where the counting begins.

`zip(a, b)` walks through several sequences side by side. It stops at the end of the **shortest** one.

```python
names = ["Ann", "Bo", "Cem"]
points = [40, 35, 52]
for i, name in enumerate(names):
    print(i, name)
for name, p in zip(names, points):
    print(name, p)
for i, name in enumerate(names, start=1):
    print(i, name)
```

## predict: Neighbours with zip
`gaps[1:]` is the list without its first value. What does this print?

```python
nums = [4, 9, 7]
for a, b in zip(nums, nums[1:]):
    print(b - a)
```

- ( ) 5\n-2\n-7 :: The shorter list has two values, so there is no third round.
- (x) 5\n-2 :: The pairs are (4, 9) and (9, 7). zip stops with the shorter list, so no index can run past the end.
- ( ) 0\n0\n0 :: The second list is shifted by one place, so the values do not meet themselves.

## say: From loop to comprehension
This loop builds a list by transforming and filtering:

```python
out = []
for w in words:
    if len(w) > 3:
        out.append(len(w))
```

The same as one expression, a **list comprehension**:

```python
out = [len(w) for w in words if len(w) > 3]
```

Read it as: "the length of w, for each w in words, if it is longer than 3". The first part is what you collect. The `if` at the end decides who gets in.

If you need more than one loop and one test, write the plain loop. It is easier to read and to debug.

## predict: Read a comprehension
What does this print?

```python
nums = [3, -1, 4, -5]
print([n * n for n in nums if n > 0])
```

- ( ) [9, 1, 16, 25] :: The test at the end removes the negative numbers before they are squared.
- ( ) [3, 4] :: These are the ones that pass the test. What is collected is n * n.
- (x) [9, 16] :: 3 and 4 pass the test, and their squares are collected.

## run: Dictionaries, sets and grids too
With curly brackets the same form builds a dictionary or a set. A comprehension inside another builds a grid, and every row is a fresh list, so the trap `[[0] * 3] * 2` from [[grids]] is gone.

`_` is an ordinary name. People use it to say "I do not need this value".

```python
words = ["tea", "milk", "egg"]
print({w: len(w) for w in words})
print({len(w) for w in words} == {3, 4})

grid = [[0] * 3 for _ in range(2)]
grid[0][0] = 5
print(grid)
```

## run: Questions about a whole sequence
`any` is true if at least one item is true. `all` is true if every item is. Both stop as soon as the answer is certain.

Without the square brackets, the values are handed over one at a time and no list is built. `sum`, `min` and `max` accept that too.

`all` of nothing is `True`, and `any` of nothing is `False`.

```python
ages = [31, 17, 44]
print(any(a < 18 for a in ages))
print(all(a < 18 for a in ages))
print(sum(1 for a in ages if a > 20))
print(all(a > 0 for a in []))
print(max([], default=0))
```

## run: Ready-made dictionaries for counting and grouping
The `collections` module comes with Python. `import` makes it available.

- `Counter(items)` counts. A missing key counts as 0.
- `defaultdict(list)` creates an empty list the first time you touch a new key.

Reading a missing key of a `defaultdict` also **creates** it. Use `in` or `get` if you only want to ask.

```python
from collections import Counter, defaultdict

count = Counter("banana")
print(count["a"], count["x"])
print(count.most_common(1))

groups = defaultdict(list)
for w in ["to", "cat", "is"]:
    groups[len(w)].append(w)
print(dict(groups))
```

## order: Who improved?
Two rounds of scores, in the same order of players. Collect the names of those whose second score is higher.

```python
names = ["Ann", "Bo", "Cem"]
before = [40, 35, 52]
after = [44, 35, 60]
better = []
for name, b, a in zip(names, before, after):
    if a > b:
        better.append(name)
print(better)
```

```distract
for name, b, a in names, before, after:
        better.append(a, b)
```

## fix: The missing passenger
`seats(names)` should return a dictionary from each name to its seat number, starting at 1. For `["Ann", "Bo"]` it returns `{"Bo": 1}`.

- hint: Which value does `i` have in the first round?
- hint: Two things are wrong because of one decision. Every pair gets lost or moved when counting starts at the wrong number.
- hint: Let `enumerate` do the counting from 1, and keep every name.

```python
def seats(names):
    return {name: i for i, name in enumerate(names) if i}
```

```tests
entry = "seats"
cases = [((["Ann", "Bo"],), {"Ann": 1, "Bo": 2}), (([],), {}, "nobody"), ((["Cem"],), {"Cem": 1}, "one passenger")]
```

```solution
def seats(names):
    return {name: i for i, name in enumerate(names, start=1)}
```

## write: Turn the grid
Return a new grid in which the rows of `grid` have become columns. `[[1, 2, 3], [4, 5, 6]]` becomes `[[1, 4], [2, 5], [3, 6]]`. The grid has at least one row and one column.

You wrote this with two loops in [[grids]]. Try a comprehension this time.

- hint: Row c of the result holds `row[c]` for every row of the grid.
- hint: That is one comprehension inside another. The outer one runs through the column numbers.
- hint: Another way: `zip(*grid)` hands every row to zip as a separate argument.

```python
def turn(grid):
    pass
```

```tests
entry = "turn"
cases = [(([[1, 2, 3], [4, 5, 6]],), [[1, 4], [2, 5], [3, 6]]), (([[1], [2]],), [[1, 2]], "one column"), (([[8, 9]],), [[8], [9]], "one row")]
```

```solution
def turn(grid):
    return [[row[c] for row in grid] for c in range(len(grid[0]))]
```

## key: Say what, not where
Take values apart by name, walk with `enumerate` and `zip`, and collect with a comprehension. An index you never write cannot be off by one.

Go back to a plain loop when the steps depend on each other.

## recall: Why does a, b = b, a swap without a helper name?
The right side is evaluated completely first and forms a tuple of the old values. Only then are the names on the left tied to them.

## recall: What does zip do when the sequences have different lengths, and when does that hide a bug?
It stops at the shortest one and drops the rest silently. If the lengths should be equal, use `zip(a, b, strict=True)`, which raises an error.

## recall: What do all([]) and any([]) return, and why?
`all([])` is True: there is no item that fails. `any([])` is False: there is no item that succeeds.

## recall: When should you prefer a plain loop to a comprehension?
When a round depends on earlier rounds, when you need `break`, or when there are several loops and tests. A comprehension is for transform and filter.

## recall: What surprise does defaultdict have when you only want to check a key?
Reading `d[key]` creates the key with its default value, so the dictionary grows. Ask with `key in d` or `d.get(key)`.
