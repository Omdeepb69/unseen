---
id: letter-tiles
title: A word on the floor
level: 3
concepts: [backtracking, grids]
lookalikes: [dp-grid, bfs, tries]
tier: interview
minutes: 35
signature: def can_walk(floor: list[str], word: str) -> bool:
tell: A path through a grid may not use a cell twice, so what you may do depends on the way you came.
transfer: false
related: [silent-towers, mirror-cuts]
---
# Statement
The floor of a hall is covered with square tiles, and each tile shows one letter. `floor[r][c]` is the letter in row `r` and column `c`.

You step onto any tile and walk from tile to tile, always to one that shares a side with the current one. You may not step on the same tile twice. The letters you step on, in order, form a word.

Return whether you can walk `word`.

# Constraints
- 1 ≤ rows, columns ≤ 30
- 1 ≤ len(word) ≤ 15
- `floor` and `word` contain lowercase letters

# Hints
1. Suppose you stand on a tile that fits letter k of the word. What do you have to decide next?
2. Up to four neighbours may fit. If the first one leads nowhere, what do you need in order to try the second?
3. Mark the tiles on the current path. When you leave a tile because the path failed, what must happen to its mark?
4. Write a function that answers "can I walk word[k:] beginning on this tile?". It tests the tile, marks it, asks its neighbours and removes the mark.

# Coach
## Why must the mark on a tile be removed when a path fails?
- ( ) To save memory :: The marks are tiny. The result would be wrong.
- (x) Another path may need the same tile :: A tile is forbidden only for the path that is standing on it. The next attempt starts fresh.
- ( ) The tile has to be tested again for the same path :: The same path never returns to it.

## The word has 10 letters. How many paths can begin at one tile at most?
- ( ) 10 :: That is the length of one path.
- ( ) 4¹⁰ :: The first step has 4 directions, but afterwards one of them leads back to where you came from.
- (x) 4 × 3⁸ :: Nine steps: 4 options for the first and at most 3 for each of the other eight.

## Could you cache the result for (tile, k) with memoization?
- ( ) Yes, the same tile and position always give the same answer :: They do not. It matters which tiles are already used on the way.
- (x) No, the answer also depends on the tiles already used :: They would have to be part of the key, and then almost no key repeats.
- ( ) Yes, if the word has no repeated letters :: In that special case it would work, but the task allows any word.

# Brute
time: O(R · C · 3ᴸ), all walks are built
space: O(L)
From every tile, build every walk of L tiles without repetition and compare the finished word at the end. A wrong first letter is noticed only after all steps have been made.

```python
def can_walk(floor, word):
    rows, cols = len(floor), len(floor[0])
    path = []

    def go(r, c):
        if not (0 <= r < rows and 0 <= c < cols):
            return False
        if (r, c) in path:
            return False
        path.append((r, c))
        if len(path) == len(word):
            ok = "".join(floor[a][b] for a, b in path) == word
        else:
            ok = (go(r + 1, c) or go(r - 1, c)
                  or go(r, c + 1) or go(r, c - 1))
        path.pop()
        return ok

    return any(go(r, c) for r in range(rows) for c in range(cols))
```

# Optimal
time: O(R · C · 3ᴸ) at worst, short in practice
space: O(L)
Compare the letter first. A tile that does not fit ends the attempt at once, so most starting tiles cost one comparison. Tiles on the current path are kept in a set, and each one is released when its attempt is over.

```python
def can_walk(floor, word):
    rows, cols = len(floor), len(floor[0])
    used = set()

    def go(r, c, k):                 # walk word[k:] from (r, c)
        if not (0 <= r < rows and 0 <= c < cols):
            return False
        if floor[r][c] != word[k] or (r, c) in used:
            return False
        if k == len(word) - 1:
            return True
        used.add((r, c))
        ok = (go(r + 1, c, k + 1) or go(r - 1, c, k + 1)
              or go(r, c + 1, k + 1) or go(r, c - 1, k + 1))
        used.remove((r, c))
        return ok

    return any(go(r, c, 0) for r in range(rows) for c in range(cols))
```

# Idiomatic
time: O(R · C · 3ᴸ) at worst
space: O(R · C)
Two cheap ideas that help a lot. First count the letters: if the floor has too few of one, stop. Then walk the word backwards if its last letter is rarer than its first, because a rare start means fewer attempts. The path is marked in a copy of the floor.

```python
from collections import Counter

def can_walk(floor, word):
    have = Counter("".join(floor))
    if Counter(word) - have:         # some letter is missing
        return False
    if have[word[0]] > have[word[-1]]:
        word = word[::-1]
    grid = [["", *row, ""] for row in floor]
    edge = [""] * len(grid[0])
    grid = [edge, *grid, edge]       # frame of empty tiles

    def go(r, c, k):
        if grid[r][c] != word[k]:
            return False
        if k == len(word) - 1:
            return True
        grid[r][c] = ""              # stand on it
        ok = any(go(r + dr, c + dc, k + 1)
                 for dr, dc in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        grid[r][c] = word[k]         # step off
        return ok

    return any(go(r, c, 0) for r in range(1, len(grid) - 1)
               for c in range(1, len(edge) - 1))
```

# Correctness
`go(r, c, k)` promises: with the tiles in `used` forbidden, it returns True exactly when a walk beginning at (r, c) spells `word[k:]`.

For the last letter this is the comparison itself. For an earlier one, a walk exists exactly when the tile fits, is free, and one of its four neighbours can walk the rest without this tile. That is what the code tests, with the tile in `used` during the calls.

After the calls the tile is removed, so `used` has its old content, and the other branches see the correct set. The outer loop tries every tile as the beginning.

# Wrong turns
- Never removing the marks. On the floor `cb`, `ac`, `bc` with the word `bcacc`, the attempt that goes down from the upper b fails. It leaves marks on tiles that the correct walk to the left needs.
- Searching level by level with one shared visited set. That finds shortest ways, but here two walks to the same tile are not interchangeable.
- Marking the tile before comparing the letter and returning without removing the mark.

# Interview
- How do you search for 10,000 words at once? => Put the words into a trie and walk the floor once. The path in the trie replaces the index k, and one walk serves all words with the same beginning.
- What if tiles may be used again? => Then the past does not matter, and the state is (tile, k). Memoization gives O(R · C · L).
- Is there a polynomial algorithm for this problem? => None is known. A word as long as the floor has tiles asks for a path through every tile, which is hard in general.

# Edge cases
- A word with one letter
- A word longer than the number of tiles
- A floor with one tile or one row
- The same letter everywhere

# Bug
tag: missing-undo
The tile is marked, but the mark stays when the attempt fails. A dead end that was explored first makes its tiles unavailable for the correct walk. Many small floors hide this, because a second attempt that needs the same tiles is rare.

```python
def can_walk(floor, word):
    rows, cols = len(floor), len(floor[0])

    def go(r, c, k, used):
        if not (0 <= r < rows and 0 <= c < cols):
            return False
        if floor[r][c] != word[k] or (r, c) in used:
            return False
        if k == len(word) - 1:
            return True
        used.add((r, c))
        return (go(r + 1, c, k + 1, used) or go(r - 1, c, k + 1, used)
                or go(r, c + 1, k + 1, used)
                or go(r, c - 1, k + 1, used))

    return any(go(r, c, 0, set())
               for r in range(rows) for c in range(cols))
```

# Tests
```tests
entry = "can_walk"
examples = [
    ((["cat", "xre", "xxs"], "cares"), True, "c, a, then down to r, right to e, down to s."),
    ((["ab", "cd"], "abca"), False, "c does not touch b, and the a is already used."),
    ((["aaa"], "aaaa"), False, "Four steps need four tiles."),
]
edges = [((["z"], "z"), "single"), ((["z"], "a"), "absent"), ((["aa", "aa"], "aaaa"), "all-equal"), ((["abc"], "cba"), "backwards"), ((["ab"], "aba"), "tile-used-twice"), ((["cb", "ac", "bc"], "bcacc"), "dead-end-first")]
def gen(rng):
    r, c = rng.randint(1, 3), rng.randint(1, 4)
    floor = ["".join(rng.choice("ab") for _ in range(c)) for _ in range(r)]
    return (floor, "".join(rng.choice("ab") for _ in range(rng.randint(1, 7))))
def big(rng, n):
    floor = ["".join(rng.choice("abcdef") for _ in range(n)) for _ in range(n)]
    return (floor, "".join(rng.choice("abcdef") for _ in range(9)) + "zz")
sizes = [6, 12, 24]
```
