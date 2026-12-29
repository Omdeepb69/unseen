---
id: mirror-cuts
title: Cut into mirror pieces
level: 3
concepts: [backtracking, memoization]
lookalikes: [dp-interval, two-pointers, sliding-window]
tier: interview
minutes: 35
signature: def mirror_cuts(ribbon: str) -> list[list[str]]:
tell: List every way to cut a sequence into pieces that all satisfy one rule.
transfer: false
related: [letter-tiles, exact-postage]
---
# Statement
A ribbon is printed with letters. You cut it into one or more pieces without rearranging anything, so that every piece reads the same forwards and backwards.

Return every way to do this. Each way is the list of its pieces from left to right. The order of the ways does not matter.

# Constraints
- 1 ≤ len(ribbon) ≤ 20
- `ribbon` contains lowercase letters
- There are at most 20,000 ways

# Hints
1. How many ways are there to cut a ribbon of n letters, if every piece is allowed?
2. Decide only where the **first** cut goes. What problem remains?
3. If the first piece is not a mirror piece, no choice for the rest can repair it.
4. At position i, try every end j. If `ribbon[i:j]` is a mirror piece, keep it and solve the rest from j. Reaching the end of the ribbon completes a way.

# Coach
## A ribbon of 20 letters has 19 places for a cut. How many ways of cutting are there?
- ( ) 19 :: That is the number of places. Each may be cut or not, independently of the others.
- (x) 2¹⁹ :: Two options per place, 524,288 in total.
- ( ) 20 factorial :: The pieces keep their order, so nothing is arranged.

## The first piece "ab" is not a mirror piece. What do you save by checking it now?
- (x) All ways to cut the letters after it :: None of them can be valid, since the first piece stays wrong.
- ( ) One comparison :: Every way of cutting the rest would have repeated this comparison.
- ( ) Nothing, it must be tested anyway :: It is tested once instead of once for each continuation.

## The search arrives at position 5 with the pieces "aa", "bcb" and also with "a", "a", "bcb". What do both have in common?
- ( ) Nothing, they are different ways :: The pieces so far differ, but look at what lies ahead.
- ( ) They end with the same number of pieces :: The first has two pieces, the second three.
- (x) The ways to cut the rest from position 5 on :: They depend on the position only. This is why a cache can help.

# Brute
time: O(n · 2ⁿ)
space: O(n) besides the result
Go through all patterns of cuts. Bit i says whether there is a cut after letter i. Build the pieces and test each one. A bad first piece is found again for every pattern of the rest.

```python
def mirror_cuts(ribbon):
    n = len(ribbon)
    found = []
    for mask in range(1 << (n - 1)):
        pieces, start = [], 0
        for i in range(n - 1):
            if mask >> i & 1:
                pieces.append(ribbon[start:i + 1])
                start = i + 1
        pieces.append(ribbon[start:])
        if all(p == p[::-1] for p in pieces):
            found.append(pieces)
    return found
```

# Optimal
time: O(n · 2ⁿ) at worst, when all letters are equal
space: O(n) besides the result
Choose the first piece, test it, and continue behind it. The path holds the pieces so far. Every call that starts at position i can always continue, because a single letter is a mirror piece, so no branch ends without a result.

```python
def mirror_cuts(ribbon):
    n = len(ribbon)
    found, pieces = [], []

    def go(start):
        if start == n:
            found.append(pieces[:])
            return
        for end in range(start + 1, n + 1):
            piece = ribbon[start:end]
            if piece == piece[::-1]:
                pieces.append(piece)
                go(end)
                pieces.pop()

    go(0)
    return found
```

# Idiomatic
time: O(n · 2ⁿ) at worst
space: O(size of the results for all endings)
The ways to cut `ribbon[i:]` depend on i alone. So let the function return them and cache it. The code reads like the definition, at the price of storing the ways for every ending.

```python
from functools import cache

def mirror_cuts(ribbon):
    @cache
    def ways(rest):
        if not rest:
            return [[]]
        return [[rest[:k], *tail]
                for k in range(1, len(rest) + 1)
                if rest[:k] == rest[:k][::-1]
                for tail in ways(rest[k:])]

    return ways(ribbon)
```

# Correctness
**Claim.** `go(start)` stores every valid way to cut the ribbon from `start` on, each one attached to the pieces already chosen, and each exactly once.

At the end of the ribbon there is one way, no further piece. Otherwise every valid way has a first piece that ends at some position, and that piece is a mirror piece. The loop tries all ends, so it finds this one, and by induction `go(end)` stores all ways for the rest. Two ways with different first pieces come from different steps of the loop, so nothing is stored twice.

# Wrong turns
- Cutting off the longest mirror piece first. For `"aaab"` that gives one way, and the other three are lost.
- Marking pieces as used. Pieces are places in the ribbon, and the same text may appear several times.
- Storing `pieces` without copying it. All results become the same empty list.

# Interview
- What if you only need the smallest number of pieces? => That is an optimum: `best[i]` is 1 plus the smallest `best[j]` over all mirror pieces from i to j. O(n²) with a table of mirror pieces.
- The test of a piece costs O(n). Can you avoid it? => Yes. Prepare a table: i to j is a mirror piece if the outer letters match and i + 1 to j − 1 is one. After O(n²) preparation each test is O(1). For n = 20 it hardly matters.
- Which input is the worst? => All letters equal. Then every cut is valid, and there are 2ⁿ⁻¹ ways, which any algorithm has to write down.

# Edge cases
- One letter: one way
- All letters different: one way, into single letters
- All letters equal: 2ⁿ⁻¹ ways
- The whole ribbon is a mirror piece

# Bug
tag: off-by-one
The loop ends at n - 1, so a piece can never include the last letter, and the last call never reaches the end of the ribbon. The end of a slice is exclusive, so `end` must be allowed to equal n.

```python
def mirror_cuts(ribbon):
    n = len(ribbon)
    found, pieces = [], []

    def go(start):
        if start == n:
            found.append(pieces[:])
            return
        for end in range(start + 1, n):
            piece = ribbon[start:end]
            if piece == piece[::-1]:
                pieces.append(piece)
                go(end)
                pieces.pop()

    go(0)
    return found
```

# Tests
```tests
entry = "mirror_cuts"
compare = "unordered"
examples = [
    (("aab",), [["a", "a", "b"], ["aa", "b"]], "The b always stands alone."),
    (("abba",), [["a", "b", "b", "a"], ["a", "bb", "a"], ["abba"]], "Single letters, bb in the middle, or no cut."),
]
edges = [(("x",), "single"), (("abc",), "all-different"), (("aaaa",), "all-equal"), (("racecar",), "whole-ribbon"), (("aaab",), "boundary")]
def gen(rng):
    return ("".join(rng.choice("ab") for _ in range(rng.randint(1, 8))),)
def big(rng, n):
    return (("abc" * n)[:n],)
sizes = [12, 16, 20]
```
