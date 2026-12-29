---
id: battery-refill
title: Shortest useful charge
level: 5
concepts: [monotonic-queue, prefix-sums]
lookalikes: [sliding-window, two-pointers, dp-1d]
tier: contest
minutes: 45
signature: def shortest_gain(flow: list[int], target: int) -> int:
tell: Shortest contiguous stretch with sum at least a target, but values may be negative, so a plain window fails.
transfer: true
related: [peak-board, calm-stretch]
---
# Statement
A battery on a roof is charged by the sun and drained by the house. `flow[i]` is the net change in minute `i`: positive when it charges, negative when it drains.

An engineer looks for the **shortest** stretch of consecutive minutes in which the battery gained at least `target` in total. Return its length in minutes, or `-1` if there is no such stretch.

# Constraints
- 1 ≤ len(flow) ≤ 100,000
- -100,000 ≤ flow[i] ≤ 100,000
- 1 ≤ target ≤ 1,000,000,000

# Hints
1. If all values were positive, a sliding window would do. Find a small example with a negative value where it misses the answer.
2. Write the total after each minute. A stretch is now a pair of totals, and its gain is a difference.
3. Fix the end of the stretch. You want the latest earlier total that is at least `target` lower. Which earlier totals can you forget?
4. If an earlier total is at least as high as a later one, the later one is a better start in every way. The remaining totals increase from old to new.
5. Compare the new total with the oldest remaining one. If the gain is large enough, record it and remove that start: any later end would only make its stretch longer.

# Coach
## Flow is 4, -3, 5 and the target is 5. A normal window shrinks from the left while the sum is at least 5. What does it report?
- ( ) 1, the correct answer :: The sums are 4, 1, 6. At 6 it records length 3, drops the 4 and holds 2. That is below 5, so it stops.
- (x) 3 :: After dropping the 4 the sum is 2, so the window stops shrinking, one step before the 5 alone would have been found.
- ( ) -1 :: The total of 6 does reach the target, so something is recorded.

## Let total[j] be the sum of the first j minutes. When is the stretch from minute j to minute i - 1 good enough?
- ( ) total[i] ≥ target :: That covers only stretches that start at minute 0.
- (x) total[i] - total[j] ≥ target :: The common beginning cancels out. The length is i - j.
- ( ) total[i] - total[j - 1] ≥ target :: With total[0] = 0 the first j minutes are already removed by total[j].

## Two possible starts have totals 7 (older) and 5 (newer). Which one can be deleted?
- (x) The older one :: For any end, the newer start gives a larger gain and a shorter stretch.
- ( ) The newer one, because its total is lower :: A lower starting total means a larger gain.
- ( ) Neither, both may be needed :: The older start loses both comparisons, whatever comes later.

## A new total satisfies the oldest start j. Why may j be deleted now?
- ( ) Because its total is too low for later ends :: Later ends may well reach the target with it.
- ( ) Because it is out of the window :: There is no fixed width here.
- (x) Because any later end gives a longer stretch :: We want the shortest one, and for start j this is the first end that works.

# Brute
time: O(n²)
space: O(1)
Fix the start and add minutes one by one until the target is reached. The first end that works is the shortest for that start. The loop must not stop early when the sum falls, because it may rise again.

```python
def shortest_gain(flow, target):
    n = len(flow)
    best = n + 1
    for start in range(n):
        gain = 0
        for end in range(start, n):
            gain += flow[end]
            if gain >= target:
                best = min(best, end - start + 1)
                break
    return best if best <= n else -1
```

# Optimal
time: O(n)
space: O(n)
Turn stretches into pairs of running totals. Keep the starts that can still win in a deque: their totals increase from front to back. For each new total, remove starts from the front as long as the gain is large enough, recording the length. Then remove starts from the back that are not lower than the new total, and add the new one.

```python
from collections import deque
from itertools import accumulate

def shortest_gain(flow, target):
    totals = [*accumulate(flow, initial=0)]
    best = len(totals)
    starts = deque()              # indexes, totals increasing
    for i, total in enumerate(totals):
        while starts and total - totals[starts[0]] >= target:
            best = min(best, i - starts.popleft())
        while starts and totals[starts[-1]] >= total:
            starts.pop()
        starts.append(i)
    return best if best < len(totals) else -1
```

# Idiomatic
time: O(n log n)
space: O(n)
A heap of (total, index) finds the lowest starts directly. Pop every start that reaches the target with the current total: it has met its first good end. The heap needs no argument about beaten starts, so it is quicker to justify in an interview.

```python
from heapq import heappush, heappop

def shortest_gain(flow, target):
    best = len(flow) + 1
    heap = [(0, 0)]               # (total, minutes so far)
    total = 0
    for i, change in enumerate(flow, 1):
        total += change
        while heap and total - heap[0][0] >= target:
            best = min(best, i - heappop(heap)[1])
        heappush(heap, (total, i))
    return best if best <= len(flow) else -1
```

# Correctness
Each stretch is a pair j < i with gain `totals[i] - totals[j]`.

**Deleting at the back is safe.** If j < j' and `totals[j]` ≥ `totals[j']`, then for every end the start j' has at least the same gain and a shorter stretch.

**Deleting at the front is safe.** When start j first reaches the target with end i, every later end gives a longer stretch for j.

**Nothing is missed.** The totals in the deque increase, so if the front does not reach the target, no other start does. Let (j, i) be a shortest good stretch. Start j has not been removed at the front before, because that would mean an earlier end works. It has not been removed at the back by some j' before i, because (j', i) would be good and shorter. So j is in the deque when i arrives, and it is removed and recorded, since everything in front of it is lower and is removed first.

# Wrong turns
- A plain sliding window. For `[4, -3, 5]` with target 5 it answers 3 instead of 1.
- Resetting the sum when it becomes negative. That helps to find the largest sum, but it says nothing about the shortest stretch.
- Binary search on the length. A stretch of 1 minute may work when no stretch of 2 does: `[-9, 5, -9]` with target 5.

# Interview
- Why is the plain window correct for positive values? => The running totals then rise all the time, so no start is ever beaten at the back, and the deque is exactly the window.
- What if you need the longest stretch with a gain of at least target? => Starts are only useful if their total is lower than all earlier ones. Keep those, then scan the ends from right to left.
- Can the stretch be empty? => No. The target is at least 1, and an empty stretch gains 0.

# Edge cases
- One single minute reaches the target: the answer is 1
- The target is never reached
- Only negative values
- The whole recording is the only solution

# Bug
tag: wrong-assumption
This is the sliding window for positive numbers. It assumes that a window whose sum is too small cannot get better by dropping its left end. With a negative value at the left end, it can.

```python
def shortest_gain(flow, target):
    left = gain = 0
    best = len(flow) + 1
    for right, change in enumerate(flow):
        gain += change
        while left <= right and gain >= target:
            best = min(best, right - left + 1)
            gain -= flow[left]
            left += 1
    return best if best <= len(flow) else -1
```

# Tests
```tests
entry = "shortest_gain"
examples = [
    (([4, -3, 5], 5), 1, "The last minute alone gains 5."),
    (([2, -1, 3, 1], 4), 2, "3 + 1 in the last two minutes."),
    (([1, -2, 1], 3), -1, "No stretch gains 3."),
]
edges = [(([5], 5), "single"), (([5], 6), "impossible"), (([-1, -2, -3], 1), "negatives"), (([1, 1, 1, 1], 4), "whole-array"), (([3, -2, 5], 6), "dip-inside"), (([7, -9, 3, 3, 1], 6), "duplicates")]
def gen(rng):
    return ([rng.randint(-5, 6) for _ in range(rng.randint(1, 9))], rng.randint(1, 10))
def big(rng, n):
    return ([rng.choice((-3, 3, 2, -2)) for _ in range(n)], 10**9)
sizes = [3000, 9000, 27000]
```
