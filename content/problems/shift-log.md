---
id: shift-log
title: First and last entry
level: 3
concepts: [binary-search]
lookalikes: [two-pointers, prefix-sums, sliding-window]
tier: interview
minutes: 25
signature: def find_spans(log: list[int], codes: list[int]) -> list[list[int]]:
tell: The list is sorted, equal values form one block, and you need the block's two borders.
transfer: false
related: [label-drum, ridge-camp]
---
# Statement
A machine writes a log of error codes and keeps it **sorted by code**. The same code can occur many thousands of times.

For each code in `codes`, return the position of its first and of its last entry in the log as `[first, last]`. If the code does not occur, return `[-1, -1]` for it.

The log is too large to walk through for each question, and you may not build a second structure of its size.

# Constraints
- 0 ≤ len(log) ≤ 100,000, sorted from small to large
- 0 ≤ len(codes) ≤ 100,000
- 0 ≤ log[i], codes[i] ≤ 1,000,000,000

# Hints
1. Where are all entries with the same code? What do you need to know about this block?
2. Ask "is this entry at least c?" at every position. What does the row of answers look like?
3. The first yes is the beginning of the block, if the code occurs at all. How do you check that it does?
4. Where does the block end? Ask a second question of the same kind that is first true right **after** the block.

# Coach
## You found some entry with the right code by binary search. Why not walk left and right from there?
- (x) A block can be as long as the log :: If all 100,000 entries are equal, each question walks through all of them. That is O(n) again.
- ( ) Walking left is not possible in a list :: It is, `log[i - 1]` is one step. The number of steps is the problem.
- ( ) The entry found could be the wrong one :: Every entry with this code lies in the block, so any would do as a starting point.

## Which question finds the first entry of code c?
- ( ) The first position with log[i] > c :: That is the position right after the block.
- ( ) Any position with log[i] == c :: This is "no" before and after the block, so a "no" does not tell you which way to go.
- (x) The first position with log[i] >= c :: No, no, ..., yes, yes. One switch, and it is where the block begins.

## The search for the first position with log[i] >= c returns i. What must you check?
- ( ) That i is larger than 0 :: Position 0 is a perfectly good answer.
- (x) That i is inside the log and log[i] == c :: If c is missing, i is where it would be inserted. For very large c that is one past the end.
- ( ) Nothing, a result means it was found :: A border always exists, even when the code does not occur.

# Brute
time: O(n) per question
space: O(1)
Walk through the log for each code, and note the first and the latest position where it occurs. The order of the log is not used.

```python
def find_spans(log, codes):
    out = []
    for code in codes:
        first = last = -1
        for i, x in enumerate(log):
            if x == code:
                if first < 0:
                    first = i
                last = i
        out.append([first, last])
    return out
```

# Optimal
time: O(log n) per question
space: O(1) besides the output
One helper finds the first position with an entry of at least x. For whole numbers, the block of c ends right before the first entry that is at least c + 1. So the same helper is used twice.

```python
def find_spans(log, codes):
    def first_at_least(x):
        lo, hi = 0, len(log)
        while lo < hi:
            mid = (lo + hi) // 2
            if log[mid] >= x:
                hi = mid
            else:
                lo = mid + 1
        return lo

    out = []
    for code in codes:
        first = first_at_least(code)
        if first < len(log) and log[first] == code:
            out.append([first, first_at_least(code + 1) - 1])
        else:
            out.append([-1, -1])
    return out
```

# Idiomatic
time: O(log n) per question
space: O(1) besides the output
`bisect_left` is the first position with a value ≥ x, `bisect_right` the first with a value > x. If both are equal, the block is empty.

```python
from bisect import bisect_left, bisect_right

def find_spans(log, codes):
    out = []
    for code in codes:
        lo, hi = bisect_left(log, code), bisect_right(log, code)
        out.append([lo, hi - 1] if lo < hi else [-1, -1])
    return out
```

# Correctness
**Helper invariant.** Every entry before `lo` is smaller than x, and every entry from `hi` on is at least x. At the start both parts are empty. If `log[mid] >= x`, everything after mid is too, because the log is sorted, so `hi = mid` keeps the invariant. Otherwise everything up to mid is smaller, and `lo = mid + 1` keeps it. The range shrinks each time. At the end `lo == hi` is the first position with an entry of at least x.

The entries equal to c are those that are ≥ c and not ≥ c + 1. In a sorted log they lie from `first_at_least(c)` to right before `first_at_least(c + 1)`. If that range is empty, c does not occur, and the check catches it.

# Wrong turns
- Finding one match and walking outwards. For a log of equal entries that is O(n) per question.
- Changing the search for the last entry to `lo = mid` without rounding `mid` up. With two candidates left, `lo` no longer moves and the loop never ends.
- Checking only `log[first] == code`. For a code above all others, `first` is `len(log)` and the access fails.

# Interview
- How many entries with code c are there? => `last - first + 1`, or the difference of the two borders, without reading the block.
- What if the codes are not whole numbers? => Then c + 1 is not safe. Write a second helper that asks `log[mid] > x`.
- What if the questions are sorted as well? => Two pointers go through both lists in O(n + q). Better than searching when q is close to n.

# Edge cases
- An empty log.
- A code smaller or larger than all entries.
- All entries equal.
- A code that occurs exactly once: first and last are the same.

# Bug
tag: off-by-one
The upper limit begins at the last position, so the search can never return "one past the end". If a block reaches the end of the log, its last entry is lost.

```python
def find_spans(log, codes):
    def first_at_least(x):
        lo, hi = 0, len(log) - 1
        while lo < hi:
            mid = (lo + hi) // 2
            if log[mid] >= x:
                hi = mid
            else:
                lo = mid + 1
        return lo

    out = []
    for code in codes:
        first = first_at_least(code)
        if first < len(log) and log[first] == code:
            out.append([first, first_at_least(code + 1) - 1])
        else:
            out.append([-1, -1])
    return out
```

# Tests
```tests
entry = "find_spans"
examples = [
    (([3, 5, 5, 5, 8], [5, 8, 4]), [[1, 3], [4, 4], [-1, -1]], "5 fills positions 1 to 3, 4 is missing"),
    (([7, 7], [7]), [[0, 1]], "the block is the whole log"),
]
edges = [(([], [1]), "empty"), (([4], [4, 3, 5]), "single"), (([2, 2, 2, 2], [2, 1, 3]), "all-equal"), (([1, 2, 3], []), "no-questions"), (([0, 0, 9], [0, 9]), "boundary")]
def gen(rng):
    log = sorted(rng.randint(0, 6) for _ in range(rng.randint(0, 9)))
    return (log, [rng.randint(0, 7) for _ in range(rng.randint(0, 4))])
def big(rng, n):
    return (sorted(rng.randint(0, 5) for _ in range(n)), [rng.randint(0, 6) for _ in range(n)])
sizes = [1000, 3000, 9000]
```
