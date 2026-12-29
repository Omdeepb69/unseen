---
id: fence-poster
title: A poster on the fence
level: 4
concepts: [monotonic-stack]
lookalikes: [two-pointers, sliding-window, prefix-sums]
tier: interview
minutes: 35
signature: def largest_poster(planks: list[int]) -> int:
tell: A rectangle is limited by its shortest bar, so each bar asks how far it reaches before something shorter.
transfer: false
related: [next-higher-tide, convoy-speed, rain-terraces]
---
# Statement
A fence is made of planks standing side by side. Each plank is 1 unit wide, and `planks[i]` is its height.

You want to glue one rectangular poster to the fence. Its bottom edge lies on the ground, it covers whole planks next to each other, and no part of it may stick out above a plank.

Return the largest possible area.

# Constraints
- 0 ≤ len(planks) ≤ 100,000
- 0 ≤ planks[i] ≤ 1,000,000,000

# Hints
1. Pick any poster that cannot be made larger. What stops it from being taller?
2. So the best poster is exactly as tall as one of its planks. If you fix that plank, how wide can the poster be?
3. It reaches left and right until the first plank that is shorter. You need the nearest shorter plank on both sides, for every plank.
4. Keep a stack of planks with rising heights. When a shorter plank arrives, it is the right limit of everything it pops. The left limit is whatever is on the stack underneath.

# Coach
## There are about n² possible widths. How many posters do you really need to consider?
- ( ) All of them :: Most are not as tall as they could be, so they cannot be the best.
- (x) At most n, one for each plank acting as the shortest :: The tallest poster over a range is as tall as its shortest plank. So each candidate is named by its limiting plank.
- ( ) Two, starting from the highest plank :: The highest plank alone may lose to a long low poster: 5, 1, 1, 1, 1, 1, 1 gives 7, not 5.

## For the plank that limits the poster, where does the poster end on the right?
- (x) Before the first shorter plank :: A shorter plank would let the poster stick out. Equal or taller planks are fine.
- ( ) Before the first plank with a different height :: Taller planks do not get in the way.
- ( ) At the end of the fence :: Only if no plank to the right is shorter.

## A plank is popped from the rising stack by a shorter one at index i. The new top is index t. How wide is its poster?
- ( ) i - popped index :: That forgets planks to the left that are taller. They were popped earlier and lie between t and the plank.
- ( ) i - t :: One too many. Neither i nor t belongs to the poster.
- (x) i - t - 1 :: The poster covers everything strictly between two shorter planks.

# Brute
time: O(n²)
space: O(1)
Fix the left plank and extend to the right, remembering the lowest plank so far. Each range gives one poster. Every left end starts from nothing again, although neighbouring starts see almost the same planks.

```python
def largest_poster(planks):
    best = 0
    for left in range(len(planks)):
        low = planks[left]
        for right in range(left, len(planks)):
            low = min(low, planks[right])
            best = max(best, low * (right - left + 1))
    return best
```

# Optimal
time: O(n)
space: O(n)
Keep indexes of planks whose heights rise from bottom to top. When a shorter plank arrives, each plank it pops has found its right limit, and the index below it on the stack is its left limit. An extra plank of height 0 at the end pops everything that is left.

```python
def largest_poster(planks):
    best = 0
    stack = [-1]                      # -1 marks the left edge
    for i, height in enumerate([*planks, 0]):
        while stack[-1] != -1 and planks[stack[-1]] >= height:
            low = planks[stack.pop()]
            width = i - stack[-1] - 1
            best = max(best, low * width)
        stack.append(i)
    return best
```

# Idiomatic
time: O(n)
space: O(n)
Store pairs of (start, height), where `start` is how far left a poster of that height can begin. A shorter plank takes over the start of everything it pops. Many people find this version easier to rebuild from memory, because there is no width formula with a minus one.

```python
def largest_poster(planks):
    best = 0
    stack = []                        # (start, height), rising
    for i, height in enumerate([*planks, 0]):
        start = i
        while stack and stack[-1][1] >= height:
            start, tall = stack.pop()
            best = max(best, tall * (i - start))
        stack.append((start, height))
    return best
```

# Correctness
**Every best poster is found.** Take a largest poster and its shortest plank; if several are equally short, take the rightmost. The poster reaches as far as possible on both sides, or it could grow. So it ends right before the first plank on each side that is shorter than it.

**The stack computes exactly those limits.** A plank stays on the stack until something no taller arrives, so for the rightmost shortest plank the popping index is the first shorter plank on the right. The planks between it and its neighbour below on the stack were popped earlier, each by a plank no taller than itself. That chain of pops ends at this plank, so all of them are at least as tall. The neighbour below is shorter, or it would have been popped too.

An earlier plank with equal height may be measured too narrow, but the last of the equals gets the full width, and no computed poster is ever illegal.

# Wrong turns
- Moving two pointers inwards from both ends. For `[1, 9, 9, 1]` neither end tells you anything about the good part in the middle.
- Using `i - popped` as the width. For `[2, 1, 2]` the middle plank supports a poster of width 3, not 2.
- Forgetting the planks still on the stack. For rising heights `[1, 2, 3]` nothing is popped during the loop, and the result stays 0.

# Interview
- How would you also return where the poster goes? => Save the left limit plus one, the width and the height whenever `best` improves.
- The input is a grid of free and blocked cells. Find the largest free rectangle. => Treat each row as the ground and keep a height per column: add 1 for a free cell, reset to 0 for a blocked one. Run this function once per row, O(rows × columns).
- What about the largest square? => A small table is simpler: the side at a cell is 1 plus the smallest of its three neighbours.

# Edge cases
- No planks
- A plank of height 0, which no poster can cross
- Rising heights, where all the work happens at the end
- All planks equal

# Bug
tag: wrong-width
The width is measured from the popped plank itself. Taller planks to its left were popped before and are missing from the area. The left limit is the next index on the stack, not the plank's own position.

```python
def largest_poster(planks):
    best = 0
    stack = []
    for i, height in enumerate([*planks, 0]):
        while stack and planks[stack[-1]] >= height:
            j = stack.pop()
            best = max(best, planks[j] * (i - j))
        stack.append(i)
    return best
```

# Tests
```tests
entry = "largest_poster"
examples = [
    (([3, 1, 4, 5, 3, 2],), 9, "Height 3 over the planks 4, 5, 3."),
    (([2, 1, 2],), 3, "A low poster over all three planks beats a single plank."),
    (([6, 0, 5],), 6, "Nothing crosses a plank of height 0."),
]
edges = [(([],), "empty"), (([4],), "single"), (([0, 0],), "zeros"), (([2, 2, 2, 2],), "all-equal"), (([1, 2, 3, 4, 5],), "rising"), (([5, 4, 3, 2, 1],), "falling"), (([1, 9, 9, 1],), "middle")]
def gen(rng):
    return ([rng.randint(0, 6) for _ in range(rng.randint(0, 9))],)
def big(rng, n):
    return ([rng.randint(1, 10**9) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```
