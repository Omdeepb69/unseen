---
id: both-ends
title: From both ends of the shelf
level: 4
concepts: [sliding-window, prefix-sums]
lookalikes: [greedy, dp-interval, two-pointers]
tier: interview
minutes: 35
signature: def fewest_books(widths: list[int], space: int) -> int:
tell: You choose what to remove at the two ends, so what stays is one contiguous stretch with a known sum.
transfer: true
related: [exact-runs, same-crowd, shortest-clip]
---
# Statement
Books stand in a row on a shelf. You can only take a book from the **left end** or from the **right end** of the row, one at a time.

A picture frame needs exactly `space` centimetres. Return the smallest number of books you must take so that their widths add up to **exactly** `space`. Return −1 if that is impossible.

You may take from both ends and mix the two in any way. Afterwards you push the remaining books together, so it does not matter on which side the space appears.

# Constraints
- 1 ≤ len(widths) ≤ 100,000
- 1 ≤ widths[i] ≤ 10,000
- 1 ≤ space ≤ 1,000,000,000

# Hints
1. You could take 0 books from the left and many from the right, or 1 from the left and fewer from the right, and so on. How many combinations are there?
2. Stop looking at the books you take. What shape do the books that stay have, always?
3. If the taken books have total width `space`, what is the total width of those that stay?
4. Taking as few as possible means that as many as possible stay. You are looking for the longest contiguous stretch with a fixed sum.
5. All widths are positive. So a stretch that is too wide does not get better by growing, and a window can slide.

# Coach
## Always taking the wider of the two end books looks efficient. What is wrong with it?
- (x) A wide book can make the exact sum impossible :: For [2, 2, 9, 3] and space 4, taking the 3 first leaves 1 cm that no end book can fill. The answer is 2 + 2 from the left.
- ( ) It is too slow :: It would take O(n), which is fast. It can give a wrong answer.
- ( ) The two books at the ends may have the same width :: Then either choice could matter, which is part of the same weakness.

## What do the books that stay have in common, whichever way you take?
- ( ) They are the narrowest ones :: Position decides which books stay, not width.
- (x) They form one contiguous stretch :: Taking from the ends never makes a hole in the middle. This turns two decisions into one stretch.
- ( ) There are always at least two of them :: You may have to take every book.

## You search for the longest stretch with sum total − space. Why may a window slide here?
- ( ) Because the stretch is contiguous :: Necessary, but not enough. With negative widths it would fail in spite of that.
- ( ) Because the sum is known in advance :: That gives the goal. It does not say which end to move.
- (x) Because every width is positive :: A stretch that is too wide stays too wide when it grows, so its left end can be given up for good.

# Brute
time: O(n²)
space: O(1)
Try every number of books from the left. For each, take books from the right until the sum reaches or passes the space. Neighbouring attempts add up almost the same books again.

```python
def fewest_books(widths, space):
    n = len(widths)
    best = -1
    left_sum = 0
    for left in range(n + 1):
        total, taken = left_sum, left
        while total < space and taken < n:
            total += widths[n - 1 - (taken - left)]
            taken += 1
        if total == space and (best < 0 or taken < best):
            best = taken
        if left < n:
            left_sum += widths[left]
    return best
```

# Optimal
time: O(n)
space: O(1)
Turn the question around. The books that stay are a contiguous stretch with sum `total - space`, and it should be as long as possible. Since all widths are positive, a sliding window finds it. If the goal is negative, there are not enough books. If it is 0, everything must go.

```python
def fewest_books(widths, space):
    goal = sum(widths) - space        # width of what stays
    if goal < 0:
        return -1
    longest = -1
    left = width = 0
    for right, w in enumerate(widths):
        width += w
        while width > goal:
            width -= widths[left]
            left += 1
        if width == goal:
            longest = max(longest, right - left + 1)
    return len(widths) - longest if longest >= 0 else -1
```

# Idiomatic
time: O(n)
space: O(n)
With running sums and a dictionary, no argument about positive widths is needed. This version would also survive negative numbers.

```python
from itertools import accumulate

def fewest_books(widths, space):
    goal = sum(widths) - space
    first, longest = {}, -1
    for i, total in enumerate(accumulate(widths, initial=0)):
        first.setdefault(total, i)
        if total - goal in first:
            longest = max(longest, i - first[total - goal])
    return len(widths) - longest if longest >= 0 else -1
```

# Correctness
**The translation is exact.** Taking a books on the left and b on the right leaves the stretch from a to n − b − 1. Every stretch, the empty one included, comes from exactly one such pair. The taken books have width `space` exactly when the rest has width `total - space`. The number taken is n minus the length of the rest, so fewest taken means longest rest.

**The window finds the longest rest.** Widths are positive. So if `left..right` is wider than the goal, all longer stretches with that left end are too, and `left` can go. When the loop stops, `left..right` is the longest stretch ending at `right` that is not too wide. If any stretch ending at `right` has exactly the goal width, it is this one, since adding or removing a book changes the width.

If the goal is 0, the window becomes empty, with length 0, and all n books are taken.

# Wrong turns
- Taking greedily from the better end. The exact sum depends on later books.
- Trying all left and right choices by recursion. There are 2ᵏ orders for k books, though only k + 1 different results.
- Using `longest = 0` as the start value. Then "nothing found" looks the same as "everything must go".

# Interview
- What if "exactly" became "at least"? => Then the rest must have width at most `total - space`. The same window works, recorded whenever it is legal.
- What if widths could be negative? => Growing no longer adds width, so the window is invalid. Use running sums with a dictionary.
- How do you find out how many to take from each side? => Store the left border of the longest rest. That is the number taken on the left.

# Edge cases
- All books together are narrower than the space: −1.
- All books must be taken.
- The answer uses only one side.
- One book, fitting or not.

# Bug
tag: wrong-init
`longest` starts at 0. If no stretch has the required width, the code cannot tell this from "the empty rest is right", and returns n instead of −1.

```python
def fewest_books(widths, space):
    goal = sum(widths) - space
    if goal < 0:
        return -1
    longest = 0
    left = width = 0
    for right, w in enumerate(widths):
        width += w
        while width > goal:
            width -= widths[left]
            left += 1
        if width == goal:
            longest = max(longest, right - left + 1)
    return len(widths) - longest
```

# Tests
```tests
entry = "fewest_books"
examples = [
    (([3, 2, 4, 2, 1], 6), 3, "3 from the left, 1 and 2 from the right"),
    (([5, 1, 1, 5], 10), 2, "one from each end"),
    (([4, 4, 4], 6), -1, "only multiples of 4 are possible"),
]
edges = [(([7], 7), "single"), (([7], 3), "impossible"), (([1, 2, 3], 6), "take-all"), (([1, 1], 5), "too-few"), (([2, 2, 2, 2], 4), "all-equal")]
def gen(rng):
    n = rng.randint(1, 9)
    return ([rng.randint(1, 5) for _ in range(n)], rng.randint(1, 16))
def big(rng, n):
    w = [rng.randint(1, 9) for _ in range(n)]
    return (w, sum(w) // 2)
sizes = [2000, 6000, 18000]
```
