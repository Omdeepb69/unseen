---
id: mislabelled
title: The mislabelled box
level: 3
concepts: [dp-strings, dp-subsequence]
lookalikes: [two-pointers, frequency, greedy]
tier: interview
minutes: 35
signature: def mislabelled(old: str, new: str) -> int:
tell: Turn one text into another with the fewest single-letter changes, where an insertion shifts everything after it.
transfer: false
related: [uncrossed-cables, mirror-beads]
---
# Statement
A box carries the label `old`, made of letter tiles in a rail. It should read `new`. In one move you can

- take out one tile, and the others close the gap,
- push in one tile at any place,
- or swap one tile for another letter.

Return the fewest moves that turn `old` into `new`.

# Constraints
- 0 ≤ len(old), len(new) ≤ 600
- Both labels consist of lowercase letters

# Hints
1. Compare only the last letters. If they are equal, do they cost anything?
2. If they differ, the last move at the end of the label is one of three. Which smaller pair of labels does each one leave?
3. `t[i][j]`: fewest moves that turn the first i letters of `old` into the first j letters of `new`.
4. Taking out a tile leads to `t[i - 1][j]`, pushing one in to `t[i][j - 1]`, swapping to `t[i - 1][j - 1]`. An empty label needs as many moves as the other has letters.

# Coach
## Counting the positions with different letters is easy. Why is it not enough?
- ( ) It is slow for long labels :: It is linear, faster than any table. The problem is the result.
- (x) One missing letter shifts everything after it :: "bridge" and "ridge" would differ at almost every position, although one move is enough.
- ( ) It ignores letters that appear twice :: Repeated letters are not the cause. The shift is.

## `t[i][j]` comes from `t[i][j - 1] + 1`. Which move is that?
- ( ) Taking out the last tile of the old label :: That would shorten i, not j.
- (x) Pushing in the last letter of the new label :: The first i old letters already form the first j − 1 new letters. One more tile completes them.
- ( ) Swapping the last tile :: A swap uses up one letter of both labels.

## The last letters are equal. Do the other two options have to be tested?
- (x) No, keeping the tile is never worse :: Neighbouring cells differ by at most 1, so neighbour + 1 is at least as large as the corner.
- ( ) Yes, a later move could need the tile :: The remaining part no longer contains this tile. Its place is settled.
- ( ) Yes, otherwise repeated letters go wrong :: The argument holds for repeated letters as well.

# Brute
time: O(3^(n + m))
space: O(n + m)
Work from the end and try all three moves whenever the last letters differ. Many orders of moves lead to the same pair of beginnings.

```python
def mislabelled(old, new):
    def moves(i, j):
        if i == 0 or j == 0:
            return i + j
        if old[i - 1] == new[j - 1]:
            return moves(i - 1, j - 1)
        return 1 + min(moves(i - 1, j), moves(i, j - 1),
                       moves(i - 1, j - 1))
    return moves(len(old), len(new))
```

# Optimal
time: O(n · m)
space: O(m)
Each cell needs the row above and its left neighbour. So two rows are enough. The first cell of row i is i: taking out all i tiles.

```python
def mislabelled(old, new):
    above = list(range(len(new) + 1))
    for i, a in enumerate(old, 1):
        row = [i]
        for j, b in enumerate(new, 1):
            if a == b:
                row.append(above[j - 1])
            else:
                row.append(1 + min(above[j], row[j - 1], above[j - 1]))
        above = row
    return above[-1]
```

# Idiomatic
time: O(n · m)
space: O(n · m)
The full table, written as the definition reads. The base cases fall out of one line, and with the table at hand you can also recover the moves.

```python
def mislabelled(old, new):
    n, m = len(old), len(new)
    t = [[i + j for j in range(m + 1)] for i in range(n + 1)]
    for i in range(1, n + 1):
        for j in range(1, m + 1):
            swap = t[i - 1][j - 1] + (old[i - 1] != new[j - 1])
            t[i][j] = min(swap, t[i - 1][j] + 1, t[i][j - 1] + 1)
    return t[n][m]
```

# Correctness
Write the two labels above each other, with a gap wherever a tile is taken out or pushed in. The number of moves is the number of columns that do not contain two equal letters.

The last column is one of three: old letter over gap, gap over new letter, or letter over letter. Removing it leaves an arrangement of two shorter beginnings, which must itself be cheapest, otherwise the whole could be improved. The recurrence looks at all three cases, so the minimum is exact. If one beginning is empty, every column contains a gap, and the cost is the length of the other.

# Wrong turns
- Counting different positions. "bridge" and "ridge" need 1 move, not 5 or 6.
- Initialising the first row and column with 0. Tiles at the front are then free.
- Working out the difference in length plus different letters. "abc" and "bca" have the same length and the same letters, and need 2 moves.

# Interview
- How do you report the moves? => Walk back through the full table from the last cell and ask in each cell which of the three neighbours explains its value.
- You only want to know whether at most k moves are enough. => Compute only the cells with |i − j| ≤ k, because every step away from the diagonal costs a move. That is O(k · n).
- What if swapping costs 2? => Then a swap is worth no more than taking out and pushing in, and the result is n + m minus twice the longest common subsequence.

# Edge cases
- Both labels are empty.
- One label is empty.
- The labels are equal: 0.
- One letter is missing at the front.

# Bug
tag: wrong-init
The first cell of each row is 0 instead of i. Taking out tiles at the beginning is therefore free, and the result is too small whenever the old label has extra letters in front.

```python
def mislabelled(old, new):
    above = list(range(len(new) + 1))
    for a in old:
        row = [0]
        for j, b in enumerate(new, 1):
            if a == b:
                row.append(above[j - 1])
            else:
                row.append(1 + min(above[j], row[j - 1], above[j - 1]))
        above = row
    return above[-1]
```

# Tests
```tests
entry = "mislabelled"
examples = [
    (("bridge", "ridge"), 1, "Take out the b"),
    (("plate", "slates"), 2, "Swap p for s, push in an s at the end"),
    (("abc", "bca"), 2, "Take out the a in front, push it in at the end"),
]
edges = [(("", ""), "empty"), (("abc", ""), "one-empty"), (("", "ab"), "other-empty"), (("same", "same"), "all-equal"), (("a", "b"), "single"), (("abc", "xyz"), "nothing-in-common")]
def gen(rng):
    return ("".join(rng.choice("abc") for _ in range(rng.randint(0, 6))), "".join(rng.choice("abc") for _ in range(rng.randint(0, 6))))
def big(rng, n):
    return ("".join(rng.choice("abcdefgh") for _ in range(n)), "".join(rng.choice("abcdefgh") for _ in range(n)))
sizes = [14, 150, 600]
```
