---
id: calm-stretch
title: The calm stretch
level: 3
concepts: [sliding-window, monotonic-queue]
lookalikes: [prefix-sums, sort-patterns, dp-1d]
tier: interview
minutes: 30
signature: def calm_stretch(temps: list[int], limit: int) -> int:
tell: "Longest contiguous stretch" plus a condition that can only get worse as the stretch grows.
transfer: false
related: []
---
# Statement
A sensor records one temperature per minute. A stretch of consecutive minutes is **calm** if the difference between its highest and lowest reading is at most `limit`.

Return the length of the longest calm stretch.

# Constraints
- 1 ≤ len(temps) ≤ 100,000
- 0 ≤ temps[i] ≤ 1,000,000,000
- 0 ≤ limit ≤ 1,000,000,000

# Hints
1. If a stretch is not calm, can adding more minutes to it ever make it calm?
2. That is a sliding window. When the newest minute breaks it, move the left end. The remaining question: how do you know the window's highest and lowest reading without rescanning it?
3. A reading that is older *and* lower than a newer one can never again be the window's maximum. Throw it away.
4. Keep two deques of indexes, one with decreasing temperatures and one with increasing. Their fronts are the current maximum and minimum.

# Coach
## With up to 100,000 minutes, which running time should you aim for?
- ( ) O(n²) :: That is 10,000,000,000 steps. Python manages roughly 10,000,000 simple steps a second.
- (x) O(n log n) or better :: About 1,700,000 steps, comfortably under a second.
- ( ) O(2ⁿ) :: Only possible for n up to about 20.

## A stretch is not calm. You add the next minute. What can happen to max − min?
- (x) It stays the same or grows :: The maximum cannot fall and the minimum cannot rise when a value is added. That one-directional behaviour is what lets a window slide.
- ( ) It can shrink if the new value lies in the middle :: A middle value changes neither the maximum nor the minimum.
- ( ) Anything, it depends on the order :: The order of values does not affect a maximum or a minimum.

## What is the bottleneck in a plain sliding window here?
- ( ) Moving the right end :: That happens n times in total.
- (x) Finding the new max and min after the left end moves :: If the value that left was the maximum, a plain variable cannot tell you the next one, so you would rescan.
- ( ) Computing the window's length :: That is one subtraction.

# Brute
time: O(n²)
space: O(1)
Fix the left end, extend to the right while tracking the highest and lowest value, and stop as soon as the stretch is no longer calm. Stopping early is already the monotonic property at work, but every left end starts again from nothing.

```python
def calm_stretch(temps, limit):
    best = 0
    for left in range(len(temps)):
        high = low = temps[left]
        for right in range(left, len(temps)):
            high = max(high, temps[right])
            low = min(low, temps[right])
            if high - low > limit:
                break
            best = max(best, right - left + 1)
    return best
```

# Optimal
time: O(n)
space: O(n)
Slide a window and keep two deques of indexes. `high` holds readings in decreasing order: when a new reading arrives, every smaller one behind it is removed, because the newcomer is both larger and stays longer. `low` mirrors it. The fronts are the window's maximum and minimum. If they differ by more than `limit`, move `left` and drop fronts that have fallen out.

```python
from collections import deque

def calm_stretch(temps, limit):
    high, low = deque(), deque()   # indexes; values decreasing / increasing
    left = best = 0
    for right, t in enumerate(temps):
        while high and temps[high[-1]] <= t:
            high.pop()
        high.append(right)
        while low and temps[low[-1]] >= t:
            low.pop()
        low.append(right)
        while temps[high[0]] - temps[low[0]] > limit:
            left += 1
            if high[0] < left:
                high.popleft()
            if low[0] < left:
                low.popleft()
        best = max(best, right - left + 1)
    return best
```

# Idiomatic
time: O(n log n)
space: O(n)
Two heaps with lazy deletion are easier to write under pressure. Old entries stay in the heap until they reach the top, and are thrown away then. Slightly slower on paper, often close in practice because `heapq` is written in C.

```python
from heapq import heappush, heappop

def calm_stretch(temps, limit):
    highs, lows = [], []
    left = best = 0
    for right, t in enumerate(temps):
        heappush(highs, (-t, right))
        heappush(lows, (t, right))
        while -highs[0][0] - lows[0][0] > limit:
            left = min(highs[0][1], lows[0][1]) + 1   # jump past the older culprit
            while highs[0][1] < left:
                heappop(highs)
            while lows[0][1] < left:
                heappop(lows)
        best = max(best, right - left + 1)
    return best
```

# Correctness
**Invariant.** After the inner loop, the window `left..right` is calm, and no earlier `left` gives a calm window ending at `right`.

It holds because `left` moves only when the window is not calm. Any window that starts earlier and ends at `right` or later contains that broken window, so its spread is at least as large and it is broken too. Discarded starts are never needed again. Every calm window ending at `right` is therefore no longer than the one we measure, and we take the best over all `right`.

# Wrong turns
- Tracking max and min in two plain variables. When the maximum leaves the window, the variable is stale and the window looks broken for ever.
- Sorting the temperatures. Sorting destroys "consecutive", and the question is about consecutive minutes.
- Comparing only neighbouring readings. 1, 3, 5, 7 has neighbour gaps of 2 but a spread of 6.

# Interview
- What if you must return the stretch itself? => Store `left` and `right` whenever `best` improves, and slice at the end.
- What if readings arrive as an endless stream? => The same loop works: it never looks ahead. Memory is bounded by the length of the current window.
- Could you binary search the answer? => Yes. If a calm stretch of length L exists, one of length L − 1 does too, so feasibility is monotonic. Checking one length takes O(n) with deques, giving O(n log n).

# Edge cases
- A single reading: the answer is 1.
- `limit` is 0: the longest run of equal values.
- Every reading equal: the whole array.
- Strictly rising readings with a small limit: the window moves at every step.

# Bug
tag: stale-state
The maximum is only ever raised. When `left` passes the position of the old maximum, `high` still remembers it, so the window keeps shrinking even though what is left is calm. State that describes a window must be repaired when something leaves it, not only when something enters.

```python
def calm_stretch(temps, limit):
    high = low = temps[0]
    left = best = 0
    for right, t in enumerate(temps):
        high = max(high, t)
        low = min(low, t)
        while left < right and high - low > limit:
            left += 1
            if left == right:
                high = low = t
        best = max(best, right - left + 1)
    return best
```

# Tests
```tests
entry = "calm_stretch"
examples = [
    (([8, 2, 4, 7], 4), 2, "2, 4 is calm. So is 4, 7. Nothing longer is."),
    (([10, 1, 2, 4, 7, 2], 5), 4, "2, 4, 7, 2 spans 5"),
    (([4, 2, 2, 2, 4, 4, 2, 2], 0), 3, "limit 0 asks for equal readings"),
]
edges = [(([5], 0), "single"), (([3, 3, 3, 3], 0), "all-equal"), (([1, 2, 3, 4, 5, 6], 2), "rising"), (([9, 7, 5, 3, 1], 1), "falling"), (([1, 100, 1, 100], 1000), "whole-array")]
def gen(rng):
    n = rng.randint(1, 9)
    return ([rng.randint(0, 9) for _ in range(n)], rng.randint(0, 6))
def big(rng, n):
    return ([500 + rng.randint(-200, 200) for _ in range(n)], 400)
sizes = [2000, 6000, 18000]
```
