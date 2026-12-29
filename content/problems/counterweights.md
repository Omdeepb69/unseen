---
id: counterweights
title: Counterweights
level: 2
concepts: [frequency]
lookalikes: [sliding-window, subsets-permutations, prefix-sums]
tier: core
minutes: 15
signature: def pick_pair(weights: list[int], target: int) -> list[int]:
tell: Two items must reach an exact total, so each item needs one exact partner.
transfer: false
related: [neutral-trios, exact-runs]
---
# Statement
A stage crane is balanced by exactly **two** counterweights. The weights stand in a row on the floor, and the crane needs a combined weight of exactly `target`.

Return the positions `[i, j]` of two different weights with `weights[i] + weights[j] == target` and `i < j`. If several pairs work, return any one of them. If none does, return `[]`.

# Constraints
- 0 ≤ len(weights) ≤ 100,000
- −1,000,000,000 ≤ weights[i] ≤ 1,000,000,000 (a negative value is a lift, not a load)
- The same weight may occur more than once

# Hints
1. Stand at one weight. How many different values could its partner have?
2. The partner of x is `target - x`. In the slow version, what do you do again and again to find it?
3. Remember every weight you have passed, together with its position, in something that answers "have I seen this value?" in one step.
4. For each weight, first look for its partner among the ones before it. Only then store the weight itself.

# Coach
## What does the plain solution repeat?
- ( ) The additions, whose results could be cached :: Each pair is added once. Remembering sums saves nothing.
- (x) The search for one exact value :: For every weight you scan for `target - x`. The list has not changed, only the question has.
- ( ) Reading the weights from memory :: Every solution must read them once. That part is O(n).

## The answer must contain positions. What does that say about sorting first?
- ( ) Sorting is impossible here :: It is possible if you sort `(weight, position)` pairs. It costs O(n log n) and needs the extra step.
- ( ) Sorting is free because the positions stay the same :: Sorting moves items. Position 0 afterwards is the smallest weight, not the first one in the row.
- (x) It loses the positions unless you carry them along :: That is why a dictionary from weight to position is the shorter road.

## The target is 10 and you stand at a 5. When may the answer use another 5?
- (x) If a different 5 was passed earlier :: Looking before storing guarantees that the partner is a different, earlier item.
- ( ) Always, because 5 + 5 is 10 :: One counterweight cannot be used twice.
- ( ) Never, equal weights are not allowed :: The statement says that the same weight may occur more than once.

# Brute
time: O(n²)
space: O(1)
Try every pair of positions. It is right and handles duplicates without special care, but with 100,000 weights it makes about 5,000,000,000 additions.

```python
def pick_pair(weights, target):
    n = len(weights)
    for i in range(n):
        for j in range(i + 1, n):
            if weights[i] + weights[j] == target:
                return [i, j]
    return []
```

# Optimal
time: O(n) on average
space: O(n)
Walk through the row once. A dictionary maps each weight seen so far to its position. At weight x, one lookup tells whether the partner `target - x` has already passed. If not, store x and go on.

```python
def pick_pair(weights, target):
    seen = {}                       # weight -> position
    for j, x in enumerate(weights):
        i = seen.get(target - x)
        if i is not None:           # 0 is a valid position
            return [i, j]
        seen[x] = j
    return []
```

# Idiomatic
time: O(n log n)
space: O(n)
With sorted positions, two pointers close in from both ends. No hashing is needed, and the idea extends to "closest pair" and to three weights.

```python
def pick_pair(weights, target):
    order = sorted(range(len(weights)), key=weights.__getitem__)
    left, right = 0, len(order) - 1
    while left < right:
        total = weights[order[left]] + weights[order[right]]
        if total == target:
            return sorted([order[left], order[right]])
        if total < target:
            left += 1
        else:
            right -= 1
    return []
```

# Correctness
**Invariant.** When the loop reaches position j, `seen` contains every value from positions 0 to j − 1, each with one position that holds it.

If a valid pair exists, take the one with the smallest later position j. At j its partner is in `seen`, so the lookup succeeds and the function returns. Whatever it returns is valid: the stored position is smaller than j and its value is `target - weights[j]`. If no pair exists, no lookup can succeed, and the result is `[]`.

# Wrong turns
- Storing before looking. `[5, 7]` with target 10 then returns `[0, 0]`.
- Writing `if seen.get(target - x):`. Position 0 counts as False, so `[4, 6]` with target 10 is missed.
- Calling `weights.index(target - x)`. That is a hidden scan, so the loop is O(n²) again, and it may find the same item twice.

# Interview
- What if you must return all pairs? => Keep a list of positions per value. The output itself can have n²/2 pairs, so no algorithm is faster than that in the worst case.
- What if the row is already sorted? => Two pointers from both ends: O(n) time and O(1) memory.
- What if the weights do not fit in memory? => Sort them on disk and run two pointers over the file, or split them into buckets by hash of x and of target − x.

# Edge cases
- No weights, or only one: `[]`.
- The pair consists of two equal weights.
- One equal to half the target, but only once.
- Negative weights and target 0.
- The answer uses position 0.

# Bug
tag: truthiness
`seen.get(...)` returns a position. Position 0 is falsy in Python, so a pair that uses the very first weight is treated as "not found". Compare with `None`, or use `in`.

```python
def pick_pair(weights, target):
    seen = {}
    for j, x in enumerate(weights):
        i = seen.get(target - x)
        if i:
            return [i, j]
        seen[x] = j
    return []
```

# Tests
```tests
entry = "pick_pair"
examples = [
    (([12, 5, 9, 20], 14), [1, 2], "5 + 9 = 14"),
    (([5, 7, 5], 10), [0, 2], "two different fives"),
    (([5, 7], 10), [], "one 5 cannot be used twice"),
]
edges = [(([], 0), "empty"), (([10], 10), "single"), (([-3, 8, 3], 0), "negatives"), (([4, 6, 1], 10), "uses position 0"), (([0, 0], 0), "zeros")]
def check(args, got, want):
    weights, target = args
    if not want:
        return list(got) == []
    i, j = got
    return 0 <= i < j < len(weights) and weights[i] + weights[j] == target
def gen(rng):
    n = rng.randint(0, 8)
    return ([rng.randint(-6, 6) for _ in range(n)], rng.randint(-8, 8))
def big(rng, n):
    return ([2 * rng.randint(0, 10**8) for _ in range(n)], 10**8 + 1)
sizes = [3000, 9000, 27000]
```
