---
id: widest-field
title: The largest field
level: 2
concepts: [components, dfs, grids]
lookalikes: [monotonic-stack, dp-grid, frequency]
tier: core
minutes: 20
signature: def largest_field(land: list[str]) -> int:
tell: "Largest connected area of equal cells": one walk per region, and keep the maximum size.
transfer: false
related: [counting-floes, drain-the-ponds]
---
# Statement
An aerial photo of farmland has been divided into squares. Each square shows the letter of the crop that grows there. A **field** is a group of squares with the same crop that are connected through shared sides. The same crop may form several fields.

Return the number of squares in the largest field.

# Constraints
- 1 ≤ rows, columns ≤ 300
- All rows have the same length
- Each character is a lowercase letter

# Hints
1. Is it enough to count how often each letter occurs?
2. Start at one square. Which neighbours belong to the same field, and how do you avoid counting a square twice?
3. Walk through one field completely and count its squares. Then go on with the next square that no walk has touched.
4. Every square belongs to exactly one field, so one shared record of seen squares is enough for the whole photo.

# Coach
## Why is counting the letters not enough?
- ( ) Letters could occur more than 26 times :: That is no problem for a counter.
- (x) One crop can form several separate fields :: In `"aba"` the letter a occurs twice, but its largest field has one square.
- ( ) Fields may contain different crops :: By definition, a field has a single crop.

## Which work would be repeated if every square started its own walk?
- (x) A field of k squares would be walked k times :: For a single field of 90,000 squares that is 8,100,000,000 steps. One walk already gives the size for all its squares.
- ( ) Each square would be compared with all letters :: A walk compares a square with one letter only, the one of its own field.
- ( ) Nothing, each walk visits different squares :: Walks from two squares of the same field visit exactly the same squares.

## What do you need to know when you look at a neighbour?
- ( ) Whether its field is larger than the best so far :: You learn the size only when the walk is finished.
- ( ) How far it is from the start :: Distance does not matter for the size of a region.
- (x) Whether it has the same crop and is unseen :: Same crop means it belongs to the field. Unseen means it has not been counted.

# Brute
time: O(s²) for s squares
space: O(s)
Start a fresh walk from every square and take the largest result. Each field is measured again from each of its own squares.

```python
def largest_field(land):
    rows, cols = len(land), len(land[0])
    best = 0
    for r in range(rows):
        for c in range(cols):
            seen = {(r, c)}
            stack = [(r, c)]
            while stack:
                i, j = stack.pop()
                for x, y in ((i+1, j), (i-1, j), (i, j+1), (i, j-1)):
                    if (0 <= x < rows and 0 <= y < cols
                            and land[x][y] == land[r][c]
                            and (x, y) not in seen):
                        seen.add((x, y))
                        stack.append((x, y))
            best = max(best, len(seen))
    return best
```

# Optimal
time: O(rows × cols)
space: O(rows × cols)
Share the record of seen squares between all walks. Each square is then counted once, in the walk of its own field. Count a square when it is taken from the list.

```python
def largest_field(land):
    rows, cols = len(land), len(land[0])
    seen = [[False] * cols for _ in range(rows)]
    best = 0
    for r in range(rows):
        for c in range(cols):
            if seen[r][c]:
                continue
            crop = land[r][c]
            seen[r][c] = True
            stack = [(r, c)]
            size = 0
            while stack:
                i, j = stack.pop()
                size += 1
                for x, y in ((i+1, j), (i-1, j), (i, j+1), (i, j-1)):
                    if (0 <= x < rows and 0 <= y < cols
                            and land[x][y] == crop and not seen[x][y]):
                        seen[x][y] = True
                        stack.append((x, y))
            best = max(best, size)
    return best
```

# Idiomatic
time: O(rows × cols)
space: O(rows × cols)
Union find looks only at the right and lower neighbour of each square, because each shared side needs to be considered once. Afterwards a `Counter` over the representatives gives the sizes. No walk and no stack.

```python
from collections import Counter

def largest_field(land):
    cols = len(land[0])
    crops = "".join(land)
    parent = list(range(len(crops)))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    for v, crop in enumerate(crops):
        if (v + 1) % cols and crops[v + 1] == crop:
            parent[find(v)] = find(v + 1)
        if v + cols < len(crops) and crops[v + cols] == crop:
            parent[find(v)] = find(v + cols)
    return max(Counter(map(find, range(len(crops)))).values())
```

# Correctness
Within one walk, only squares of the starting crop that touch the field are added, so the walk stays inside the field. Every square of the field is connected to the start by a chain of equal neighbours, and each square on the chain adds the next one if it is still unseen. So the walk covers the field completely.

A square is added to the list once, at the moment it is marked, and counted once when it is taken out. So `size` is the exact size of the field, and the maximum runs over all fields.

# Wrong turns
- Counting letters over the whole photo. `"aba"` would give 2 instead of 1.
- Looking only for full rectangles. A field can have any shape, such as an L.
- Using one seen record per letter. It works, but costs 26 grids and gains nothing.

# Interview
- What if you may change the crop of one square? => Number the fields and store their sizes. For each square, add up the sizes of the different neighbouring fields of the same crop, plus one.
- What if you need the perimeter of the field as well? => Every side whose neighbour is outside the photo or has another crop counts 1.
- How would you do it without extra memory? => If the photo may be changed, overwrite visited squares with a sign that is not a crop. The list of open squares still needs memory.

# Edge cases
- A single square: 1.
- All squares have the same crop: rows × columns.
- No two neighbours are equal: 1.
- A ring that encloses another crop.

# Bug
tag: missing-visited
Squares are marked when they are taken from the list, not when they are added. In a block of 2 × 2, the last square is added by two neighbours before it is marked, and is counted twice. The size is too large as soon as a field contains a block.

```python
def largest_field(land):
    rows, cols = len(land), len(land[0])
    seen = [[False] * cols for _ in range(rows)]
    best = 0
    for r in range(rows):
        for c in range(cols):
            if seen[r][c]:
                continue
            stack = [(r, c)]
            size = 0
            while stack:
                i, j = stack.pop()
                seen[i][j] = True
                size += 1
                for x, y in ((i+1, j), (i-1, j), (i, j+1), (i, j-1)):
                    if (0 <= x < rows and 0 <= y < cols
                            and land[x][y] == land[r][c]
                            and not seen[x][y]):
                        stack.append((x, y))
            best = max(best, size)
    return best
```

# Tests
```tests
entry = "largest_field"
examples = [
    ((["wwr", "rwr", "rrr"],), 6, "the r squares run around the bottom right: 1 + 2 + 3"),
    ((["aba"],), 1, "the two a squares are not connected"),
    ((["bb", "bb"],), 4, "one block"),
]
edges = [((["a"],), "single"), ((["aaaa", "aaaa", "aaaa"],), "all-equal"), ((["ab", "ba"],), "corners-only"), ((["aaa", "aba", "aaa"],), "ring"), ((["a", "a", "b"],), "one-column")]
def gen(rng):
    c = rng.randint(1, 5)
    return (["".join(rng.choice("aab") for _ in range(c)) for _ in range(rng.randint(1, 5))],)
def big(rng, n):
    return (["".join("a" if rng.random() < 0.96 else "b" for _ in range(n)) for _ in range(n)],)
sizes = [20, 50, 120]
```
