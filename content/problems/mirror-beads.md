---
id: mirror-beads
title: Mirror beads
level: 3
concepts: [dp-strings, dp-interval]
lookalikes: [two-pointers, greedy, frequency]
tier: interview
minutes: 30
signature: def mirror_beads(beads: str) -> int:
tell: Items may be removed, and what remains must read the same from both ends. Both ends decide, so the state is a range.
transfer: false
related: [uncrossed-cables, mislabelled]
---
# Statement
Beads hang on a string, and each letter in `beads` is a colour. You may pull off beads anywhere. The rest slides together and keeps its order.

In the end the string must be **symmetric**: read from the left or from the right, the colours are the same. Return the largest number of beads that can stay.

# Constraints
- 1 ≤ len(beads) ≤ 700
- `beads` consists of lowercase letters

# Hints
1. Look at the first and the last bead. If they have the same colour, can both stay?
2. If their colours differ, they cannot both be the outer beads. What are the two options?
3. In both cases a contiguous piece of the original string remains. Describe it with two numbers.
4. `keep(i, j)` is 2 + `keep(i + 1, j - 1)` for equal ends, otherwise the larger of `keep(i + 1, j)` and `keep(i, j - 1)`. Fill short pieces first.

# Coach
## Why is "the first i beads" not a good state here?
- (x) A bead at the end needs a partner in front :: Symmetry pairs both ends. The best result for a beginning does not tell which beads are still free as partners.
- ( ) There would be too many states :: There would be only n. The problem is that they do not contain enough.
- ( ) Because the beads keep their order :: The order is kept in every version of the task.

## First and last bead have the same colour. May you keep both without testing other options?
- ( ) No, one of them might be needed for a bead inside :: If the first bead is paired with one further inside, you can pair it with the last one instead and lose nothing.
- ( ) Only if all beads between them are symmetric :: Beads in between may still be pulled off.
- (x) Yes, a best solution exists that keeps both :: At most the partner changes. The outer pair leaves the largest piece for the inside.

## In which order are the pieces computed?
- ( ) By their starting point, from left to right :: `keep(i, j)` needs `keep(i + 1, ...)`, which would come later.
- (x) By starting point, from the last to the first :: Then row i + 1 is complete, and the piece shorter by one on the right is ready as well.
- ( ) In any order, as long as each piece is visited once :: A cell that is read before it is computed still holds 0.

# Brute
time: O(2ⁿ)
space: O(n)
Compare the ends of a piece. Keep both if they match, otherwise try pulling off either one. The same inner pieces are reached by many different orders.

```python
def mirror_beads(beads):
    def keep(i, j):
        if i > j:
            return 0
        if i == j:
            return 1
        if beads[i] == beads[j]:
            return 2 + keep(i + 1, j - 1)
        return max(keep(i + 1, j), keep(i, j - 1))
    return keep(0, len(beads) - 1)
```

# Optimal
time: O(n²)
space: O(n)
The starting point i runs from right to left. `row[j]` still holds the value for the piece that starts at i + 1, and `row[j - 1]` is already the one for i. The variable `inner` saves the value of the piece (i + 1, j − 1) before it is overwritten.

```python
def mirror_beads(beads):
    n = len(beads)
    row = [0] * n
    for i in reversed(range(n)):
        inner = 0
        row[i] = 1
        for j in range(i + 1, n):
            below = row[j]
            if beads[i] == beads[j]:
                row[j] = inner + 2
            elif row[j - 1] > below:
                row[j] = row[j - 1]
            inner = below
    return row[-1]
```

# Idiomatic
time: O(n²)
space: O(n)
A symmetric selection reads the same in the reversed string. So the answer is the longest common subsequence of the string and its reverse. If you know that pattern, there is nothing new to derive.

```python
def mirror_beads(beads):
    mirrored = beads[::-1]
    above = [0] * (len(beads) + 1)
    for a in beads:
        row = [0]
        for j, b in enumerate(mirrored):
            row.append(above[j] + 1 if a == b
                       else max(above[j + 1], row[j]))
        above = row
    return above[-1]
```

# Correctness
Induction over the length of the piece. Pieces with 0 or 1 bead are symmetric.

**Equal ends.** Take a best solution for the piece. If it uses neither end, adding both improves it. If it uses one end as its outer bead, the partner can be replaced by the other end. So some best solution keeps both ends, and between them it is a best solution for the inner piece.

**Different ends.** They cannot be the outer pair, so at least one is not used. Without it, the piece (i + 1, j) or (i, j − 1) remains, and the better one counts.

# Wrong turns
- Counting colours that occur twice. In "abcabc" every colour occurs twice, but the order allows only 3 beads.
- Pulling off the end whose colour is rarer. This rule has no proof, and the choice depends on the order inside.
- Looking for the longest symmetric block. "abca" has none with more than 1 bead, although 3 can stay.

# Interview
- How many beads must be *added* to make the string symmetric? => n minus the answer. Every bead without a partner gets a copy on the other side.
- How do you return the remaining beads? => Keep the full table and walk from (0, n − 1) inwards: equal ends go to both sides, otherwise move to the neighbour with the same value.
- How would you check whether pulling off at most k beads is enough? => Compare the answer with n − k.

# Edge cases
- A single bead.
- Already symmetric.
- All beads different: 1.
- All beads equal: all of them.

# Bug
tag: stale-state
The saved value `inner` is not reset for a new starting point. For neighbouring equal beads it should be 0, because nothing lies between them, but it still holds a value from the previous row.

```python
def mirror_beads(beads):
    n = len(beads)
    row = [0] * n
    inner = 0
    for i in reversed(range(n)):
        row[i] = 1
        for j in range(i + 1, n):
            below = row[j]
            if beads[i] == beads[j]:
                row[j] = inner + 2
            else:
                row[j] = max(row[j - 1], below)
            inner = below
    return row[-1]
```

# Tests
```tests
entry = "mirror_beads"
examples = [
    (("abca",), 3, "aba or aca"),
    (("agbdba",), 5, "abdba, without the g"),
    (("abcabc",), 3, "For example aba"),
]
edges = [(("x",), "single"), (("aa",), "two-equal"), (("ab",), "two-different"), (("abcde",), "all-different"), (("aaaaa",), "all-equal"), (("level",), "already-symmetric")]
def gen(rng):
    return ("".join(rng.choice("abc") for _ in range(rng.randint(1, 9))),)
def big(rng, n):
    return ("".join(rng.choice("abcdefghijklmnop") for _ in range(n)),)
sizes = [22, 200, 700]
```
