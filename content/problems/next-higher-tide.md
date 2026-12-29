---
id: next-higher-tide
title: The next higher tide
level: 2
concepts: [monotonic-stack]
lookalikes: [sliding-window, prefix-sums, two-pointers]
tier: core
minutes: 20
signature: def next_higher(levels: list[int]) -> list[int]:
tell: Every item asks how far away its first larger neighbour on one side is.
transfer: false
related: [fence-poster, convoy-speed]
---
# Statement
A harbour writes down the water level at every high tide. A boat stranded at one tide can float again at the first later tide that is **strictly higher**.

For each tide, return how many tides the boat must wait. If no later tide is higher, the answer for that tide is `0`.

# Constraints
- 0 ≤ len(levels) ≤ 100,000
- 0 ≤ levels[i] ≤ 10,000

# Hints
1. Write out the direct method for falling levels such as 9, 8, 7, 6. Which numbers do you read more than once?
2. When a new level arrives, which earlier boats does it free? Try to say something about the boats that are still stranded.
3. The stranded levels, oldest first, can never go up. So the boats a new level frees are all at the newest end.
4. Keep a stack of indexes of stranded boats. While the top is lower than the new level, pop it and write the distance.

# Coach
## The direct method is O(n²). On which input does it do the most work?
- ( ) Rising levels :: Every boat is freed by the next tide, so each scan stops after one step.
- (x) Falling levels :: No scan ever stops early. With 100,000 tides that is about 5,000,000,000 comparisons.
- ( ) Random levels :: Most boats are freed within a few tides, so this is close to the best case.

## Boats at levels 8, 5, 5, 3 are stranded, oldest first. A tide of 5 arrives. Who is freed?
- (x) Only the 3 :: 5 is higher than 3. The next one is 5, which is not strictly lower, and everything older is at least as high.
- ( ) The 3 and both 5s :: The tide must be strictly higher. An equal level does not free a boat.
- ( ) Nobody, because 8 is still stranded :: The 8 stays, but it does not hold back newer boats at lower levels.

## What should the stack store?
- ( ) Levels :: Then you can compare, but you no longer know how many tides have passed.
- (x) Indexes :: An index gives the level by lookup, the distance by subtraction, and the slot in the answer.
- ( ) Waiting times that grow by one each day :: Updating every waiting boat at every tide brings the O(n²) back.

# Brute
time: O(n²)
space: O(1)
From each tide, walk forward to the first higher one. Falling stretches are read again by every boat inside them.

```python
def next_higher(levels):
    n = len(levels)
    waits = [0] * n
    for i in range(n):
        for j in range(i + 1, n):
            if levels[j] > levels[i]:
                waits[i] = j - i
                break
    return waits
```

# Optimal
time: O(n)
space: O(n)
Keep the indexes of stranded boats on a stack. Their levels never increase from bottom to top, because a higher later level would already have freed the boat below it. Each new tide pops the boats it frees, then joins the stack itself. Every index is pushed once and popped at most once.

```python
def next_higher(levels):
    waits = [0] * len(levels)
    stranded = []                 # indexes, levels never rise
    for now, level in enumerate(levels):
        while stranded and levels[stranded[-1]] < level:
            boat = stranded.pop()
            waits[boat] = now - boat
        stranded.append(now)
    return waits
```

# Idiomatic
time: O(n)
space: O(1)
Work from the right and let finished answers act as signposts. If tide `j` is not high enough, nothing between `j` and its own next higher tide is either, so jump there directly. The output list replaces the stack.

```python
def next_higher(levels):
    n = len(levels)
    waits = [0] * n
    for i in range(n - 2, -1, -1):
        j = i + 1
        while levels[j] <= levels[i]:
            if waits[j] == 0:     # nothing higher after j
                break
            j += waits[j]
        else:
            waits[i] = j - i
    return waits
```

# Correctness
**Invariant.** Before each tide, the stack holds exactly the boats that have seen no higher level so far, oldest at the bottom, with levels never rising towards the top.

When `level` arrives, any freed boat is lower than `level`. If the top is not lower, everything below it is at least as high as the top, so nobody below is freed either, and stopping is safe. If the top is lower, `level` is its first higher tide, because the boat would have left the stack at any earlier one. Pushing the new index keeps the order, since every remaining level is at least `level`.

Boats left at the end never saw a higher tide and keep the default 0.

# Wrong turns
- Popping on "lower or equal". For `[5, 5]` this answers 1 for the first tide, but an equal tide does not free the boat.
- Sorting the levels to find larger ones. The first later one matters, and sorting throws away the order.
- Looking only for the maximum of the remaining days. For `[1, 2, 9]` the first boat is freed by 2, not by 9.

# Interview
- What if the record is a circle, so the last tide is followed by the first? => Go through the indexes twice with `i % n` and push only during the first round. Still O(n).
- What if levels arrive one at a time and you must report answers as soon as they are known? => The loop already does that. A boat's answer is final at the moment it is popped.
- How much memory in the worst case? => O(n), for levels that never rise. Then every boat waits until the end.

# Edge cases
- No tides, or a single one
- Levels that never rise: every answer is 0
- Equal neighbours: they do not free each other
- The highest level at the end, which frees everyone at once

# Bug
tag: boundary-condition
The loop pops on `<=`, so an equal tide counts as higher. The question says strictly higher. Whenever equal values can occur, decide what they mean before choosing the comparison.

```python
def next_higher(levels):
    waits = [0] * len(levels)
    stranded = []
    for now, level in enumerate(levels):
        while stranded and levels[stranded[-1]] <= level:
            boat = stranded.pop()
            waits[boat] = now - boat
        stranded.append(now)
    return waits
```

# Tests
```tests
entry = "next_higher"
examples = [
    (([3, 5, 4, 2, 4, 6],), [1, 4, 3, 1, 1, 0], "The boat at 5 waits for the 6, four tides later."),
    (([6, 4, 1],), [0, 0, 0], "Nothing later is ever higher."),
]
edges = [(([],), "empty"), (([7],), "single"), (([5, 5, 5],), "all-equal"), (([1, 2, 3, 4],), "rising"), (([5, 4, 3, 2, 9],), "freed-at-once"), (([5, 5, 6],), "duplicates")]
def gen(rng):
    return ([rng.randint(0, 6) for _ in range(rng.randint(0, 9))],)
def big(rng, n):
    return (sorted((rng.randint(0, 10000) for _ in range(n)), reverse=True),)
sizes = [2000, 6000, 18000]
```
