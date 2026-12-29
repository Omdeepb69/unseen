---
id: uncrossed-cables
title: Cables that never cross
level: 3
concepts: [dp-subsequence, dp-space]
lookalikes: [greedy, dp-lis, two-pointers]
tier: interview
minutes: 30
signature: def uncrossed_cables(top: list[int], bottom: list[int]) -> int:
tell: Two rows with fixed order, and links that may not cross. That is the same as choosing matching items in the same order from both.
transfer: true
related: [mislabelled, mirror-beads]
---
# Statement
A control board has two rows of sockets, one above the other. Each socket has a colour, given as a number. A cable may connect a socket in the top row with a socket in the bottom row **of the same colour**.

Each socket takes at most one cable, and no two cables may cross. Return the largest number of cables that can be plugged in.

# Constraints
- 0 ≤ len(top), len(bottom) ≤ 700
- 1 ≤ colour ≤ 2,000

# Hints
1. Draw two cables that do not cross. What can you say about the order of their ends in the top row and in the bottom row?
2. Read the colours of the plugged cables from left to right, first on top, then at the bottom. What do you notice?
3. Look at the last socket of each row. If they have the same colour, connect them. If not, at least one of them stays empty.
4. Let `t[i][j]` be the answer for the first i sockets on top and the first j at the bottom.

# Coach
## What does "no two cables cross" mean for the order?
- ( ) Every cable must run straight down :: A slanted cable is fine as long as it crosses no other.
- (x) Both rows meet the cables in the same order :: If one cable starts further left on top, it also ends further left at the bottom. So the chosen sockets appear in the same order in both rows. The colours read the same on top and at the bottom.
- ( ) The colours must be sorted :: Colours are only compared for equality. Their size plays no role.

## The last sockets have different colours. What is certain?
- ( ) Neither of them gets a cable :: One of them can still be connected to an earlier socket in the other row.
- ( ) Both get a cable, but to other sockets :: These two cables would cross each other.
- (x) At least one of them stays empty :: If both had cables, each would end left of the other one, and the cables would cross. So drop one of the two and take the better result.

## Which state describes the rest of the task?
- (x) How many sockets of each row are left :: Every decision takes away the last socket of one row or of both. Two beginnings always remain.
- ( ) The set of empty sockets :: Correct, but there are 2ⁿ sets. The order makes them unnecessary.
- ( ) The colour of the last cable :: Colours do not limit later cables. Positions do.

# Brute
time: O(2^(n + m))
space: O(n + m)
Compare the last two sockets. Connect them if they match, otherwise try leaving out either. Without storing results, the same pair of beginnings is solved along many different orders of leaving out.

```python
def uncrossed_cables(top, bottom):
    def most(i, j):
        if i == 0 or j == 0:
            return 0
        if top[i - 1] == bottom[j - 1]:
            return 1 + most(i - 1, j - 1)
        return max(most(i - 1, j), most(i, j - 1))
    return most(len(top), len(bottom))
```

# Optimal
time: O(n · m)
space: O(m)
The table for pairs of beginnings needs only the row above. A match takes the value from the corner and adds a cable. Otherwise the better of "above" and "left" is kept.

```python
def uncrossed_cables(top, bottom):
    above = [0] * (len(bottom) + 1)
    for a in top:
        row = [0]
        for j, b in enumerate(bottom):
            if a == b:
                row.append(above[j] + 1)
            else:
                row.append(max(above[j + 1], row[j]))
        above = row
    return above[-1]
```

# Idiomatic
time: O(n · m) in the worst case
space: O(n · m)
Only equal colours matter. List the matching bottom positions for each top socket, from right to left, and look for the longest strictly rising selection. When few sockets match, this is much faster than the table.

```python
from bisect import bisect_left
from collections import defaultdict

def uncrossed_cables(top, bottom):
    places = defaultdict(list)
    for j, colour in enumerate(bottom):
        places[colour].append(j)
    ends = []
    for colour in top:
        for j in reversed(places[colour]):
            k = bisect_left(ends, j)
            ends[k:k + 1] = [j]
    return len(ends)
```

# Correctness
Cables without crossings connect sockets in the same order in both rows. So a valid plan is a common subsequence of the two colour lists, and every common subsequence can be plugged in without crossings.

**Equal last colours.** Take a best plan. If neither of the last sockets is used, connecting them would improve it. If exactly one is used, move that cable to the other last socket. If both are used, they must be connected to each other, otherwise two cables would cross. So some best plan contains this cable.

**Different last colours.** They are not connected to each other, so at least one is empty. Removing it changes nothing.

By induction over i + j, all cells are right.

# Wrong turns
- Connecting each top socket with the first free match at the bottom. [3, 1, 2] and [1, 2, 3] then give 1 instead of 2.
- Counting how often each colour appears in both rows. That ignores crossings.
- Taking the maximum of all three neighbours without checking the colour. A cable is then plugged between different colours.

# Interview
- How do you list the cables? => Keep the full table and walk back from the last cell: go diagonally at a match, otherwise to the neighbour with the same value.
- Each cable has a value depending on its colour. What changes? => Add the value instead of 1, and compare all three options, unless all values are positive and depend only on the colour.
- What if every colour appears once per row? => Replace each colour by its position in the bottom row. The longest increasing subsequence then solves it in O(n log n).

# Edge cases
- One row is empty.
- No common colour.
- Identical rows: every socket gets a cable.
- One colour everywhere: the length of the shorter row.

# Bug
tag: greedy
Each top socket is connected with the first matching socket to the right of the last cable. One early cable that reaches far to the right blocks everything after it.

```python
def uncrossed_cables(top, bottom):
    start = cables = 0
    for colour in top:
        if colour in bottom[start:]:
            start = bottom.index(colour, start) + 1
            cables += 1
    return cables
```

# Tests
```tests
entry = "uncrossed_cables"
examples = [
    (([3, 1, 2], [1, 2, 3]), 2, "Colours 1 and 2. A cable for 3 would cross both."),
    (([1, 4, 2], [1, 2, 4]), 2, "Colour 1, and one of 4 and 2"),
    (([5, 5], [5, 5, 5]), 2, "Each socket takes one cable"),
]
edges = [(([], [1, 2]), "empty"), (([7], [7]), "single"), (([1, 2], [3, 4]), "nothing-in-common"), (([1, 2, 3], [1, 2, 3]), "all-equal"), (([1, 2, 3], [3, 2, 1]), "reversed")]
def gen(rng):
    return ([rng.randint(1, 4) for _ in range(rng.randint(0, 7))], [rng.randint(1, 4) for _ in range(rng.randint(0, 7))])
def big(rng, n):
    return ([rng.randint(1, 2000) for _ in range(n)], [rng.randint(1, 2000) for _ in range(n)])
sizes = [16, 200, 700]
```
