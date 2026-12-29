---
id: biggest-step
title: The biggest step
level: 1
concepts: [lists, functions]
lookalikes: [sort-keys, grids, dicts-sets]
tier: core
minutes: 10
signature: def biggest_step(heights: list[int]) -> int:
tell: Only values that stand next to each other are compared, so one walk over neighbouring pairs is enough.
transfer: false
related: [loom-runs]
---
# Statement
A path crosses a slope on flat stones. `heights` gives the height of each stone in walking order. Between two neighbouring stones you step up or down, and the size of the step is the difference in height without its sign.

Return the size of the biggest step on the path. If there are fewer than two stones, return 0.

# Constraints
- 0 ≤ len(heights) ≤ 100,000
- -1,000,000 ≤ heights[i] ≤ 1,000,000

# Hints
1. How many steps does a path with five stones have?
2. A step down of 8 is as big as a step up of 8. How do you get rid of the sign?
3. Walk over the pairs of neighbours and remember the biggest step so far. Take care where the last pair begins.

# Coach
## A path has n stones, with n at least 1. How many steps are there?
- ( ) n :: The last stone has no stone after it, so it starts no step.
- (x) n - 1 :: Every stone except the last starts one step. This number tells you where the loop has to end.
- ( ) n(n - 1)/2 :: That counts every pair of stones. Only neighbours make a step.

## Would sorting the heights help?
- (x) No, it destroys which stones are neighbours :: 1, 9, 2 has a biggest step of 8. Sorted it is 1, 2, 9 with a biggest difference of 7.
- ( ) Yes, the biggest step is the largest minus the smallest :: These two stones may be far apart on the path.
- ( ) Yes, then no sign has to be removed :: The sign would be gone, but so would the question.

## What is a safe starting value for the biggest step so far?
- ( ) The first height :: Heights and steps are different things. A first height of 500 would never be beaten.
- ( ) -1 :: It would work for two or more stones, but then a single stone needs a special case.
- (x) 0 :: No step is smaller than 0 once the sign is removed, and 0 is the required answer when there is no step.

# Brute
time: O(n)
space: O(n)
First write down all steps in a second list, then take the largest. Clear and correct. The second list is only needed to forget it again.

```python
def biggest_step(heights):
    steps = []
    for i in range(len(heights) - 1):
        steps.append(abs(heights[i + 1] - heights[i]))
    if not steps:
        return 0
    return max(steps)
```

# Optimal
time: O(n)
space: O(1)
Look at each stone from the second one on and compare it with the one before. Only the biggest step so far has to be remembered. With zero or one stone the loop does not run and 0 is returned.

```python
def biggest_step(heights):
    best = 0
    for i in range(1, len(heights)):
        step = abs(heights[i] - heights[i - 1])
        if step > best:
            best = step
    return best
```

# Idiomatic
time: O(n)
space: O(n)
`zip` pairs each stone with the next one, so no index can go wrong. The slice makes one copy. `itertools.pairwise(heights)` gives the same pairs without it.

```python
def biggest_step(heights):
    pairs = zip(heights, heights[1:])
    return max((abs(b - a) for a, b in pairs), default=0)
```

# Correctness
After the round for index i, `best` is the largest step between stones 0 and i. Before the loop there is no step and `best` is 0. Each round looks at the one new step, from i - 1 to i, and keeps the larger value. After the last round all n - 1 steps have been seen.

# Wrong turns
- Letting `i` run to the last index and reading `heights[i + 1]`: an IndexError on the last stone.
- Forgetting `abs`: for 9, 1, 2 the answer would be 1 instead of 8.
- Taking the maximum minus the minimum: 1, 5, 9 has a biggest step of 4, not 8.

# Interview
- How would you also return where the step is? => Store the index together with the size whenever a bigger step is found.
- What if you may remove one stone to make the biggest step small? => That is a different problem: removing a stone joins its two neighbours. Try each stone and reuse the biggest step before and after it.
- What if the heights arrive one at a time? => Remember the previous height and the best step. Nothing else is needed.

# Edge cases
- No stones or one stone: 0.
- All heights equal: 0.
- The biggest step is the very first or the very last one.
- The biggest step goes down.

# Bug
tag: wrong-condition
The sign is never removed, so steps down count as negative and are ignored. For 9, 1, 2 it returns 1, although the first step is 8.

```python
def biggest_step(heights):
    best = 0
    for i in range(1, len(heights)):
        step = heights[i] - heights[i - 1]
        if step > best:
            best = step
    return best
```

# Tests
```tests
entry = "biggest_step"
examples = [
    (([9, 1, 2],), 8, "the step down from 9 to 1"),
    (([1, 5, 9],), 4, "both steps are 4"),
    (([7],), 0, "one stone, no step"),
]
edges = [(([],), "empty"), (([3, 3, 3],), "all-equal"), (([-5, 5],), "negatives"), (([0, 1, 2, 50],), "last"), (([50, 1, 2, 3],), "first")]
def gen(rng):
    return ([rng.randint(-9, 9) for _ in range(rng.randint(0, 8))],)
```
