---
id: peak-board
title: The peak board
level: 4
concepts: [monotonic-queue, sliding-window]
lookalikes: [prefix-sums, monotonic-stack, dp-1d]
tier: interview
minutes: 30
signature: def peaks(loads: list[int], k: int) -> list[int]:
tell: A fixed window slides over the data and you need its maximum at every step.
transfer: false
related: [calm-stretch, next-higher-tide]
---
# Statement
A power station measures its load once a minute. A board on the wall shows the highest load among the latest `k` measurements. It stays dark until `k` measurements exist, and from then on it is updated every minute.

Return the list of all numbers the board shows, in order.

# Constraints
- 1 ≤ len(loads) ≤ 100,000
- 1 ≤ k ≤ len(loads)
- -10,000 ≤ loads[i] ≤ 10,000

# Hints
1. From one minute to the next, one value enters and one leaves. When is the new maximum easy to find, and when is it not?
2. Suppose a value is older and smaller than another one in the window. Will it ever be shown on the board?
3. Throw such values away when the larger one arrives. In what order are the remaining ones?
4. Keep a deque of indexes with decreasing loads. Remove beaten ones at the back and the expired one at the front. The front is the peak.

# Coach
## n is 100,000 and k can be 50,000. What does calling max on every window cost?
- ( ) About 100,000 steps :: That is n. Each window alone already has 50,000 values.
- ( ) About 1,700,000 steps :: That would be n log n. A plain `max` has to read the full window.
- (x) About 2,500,000,000 steps :: Around 50,000 windows of 50,000 values each. Far too slow.

## The window is 8, 3, 6 and the next load is 7. Which values can still be shown later?
- (x) 8 and 7 :: The 3 and the 6 are older and smaller than 7, so they are never the peak again. The 8 is larger than 7 and still counts until it expires.
- ( ) 8, 6 and 7 :: Every later window with this 6 in it also contains the 7.
- ( ) Only 8 :: The 8 expires first. The 7 is next in line.

## The queue holds indexes with decreasing loads. The front has index i - k. What must happen at minute i?
- ( ) Nothing, it is still the largest :: Largest, but too old. The window covers i - k + 1 to i.
- (x) Remove it from the front :: It fell out of the window in this minute. The next index in the queue is the new peak.
- ( ) Clear the queue :: The other candidates are younger and still valid.

# Brute
time: O(n · k)
space: O(1)
Take every window and ask for its maximum. Two neighbouring windows share k − 1 values, and all of them are read again.

```python
def peaks(loads, k):
    result = []
    for start in range(len(loads) - k + 1):
        top = loads[start]
        for i in range(start + 1, start + k):
            if loads[i] > top:
                top = loads[i]
        result.append(top)
    return result
```

# Optimal
time: O(n)
space: O(k)
A deque keeps the indexes that can still become the peak: those with no later load at least as large. The loads fall from front to back. The newcomer removes the ones it beats at the back, and at most one index per minute expires at the front.

```python
from collections import deque

def peaks(loads, k):
    race = deque()                # indexes, loads decreasing
    result = []
    for now, load in enumerate(loads):
        while race and loads[race[-1]] <= load:
            race.pop()
        race.append(now)
        if race[0] <= now - k:
            race.popleft()
        if now >= k - 1:
            result.append(loads[race[0]])
    return result
```

# Idiomatic
time: O(n log n)
space: O(n)
A heap with lazy deletion. Push everything, and only when the largest entry is needed check whether it is too old. This version is easy to get right, and it still works if the window grows and shrinks.

```python
from heapq import heappush, heappop

def peaks(loads, k):
    heap, result = [], []
    for now, load in enumerate(loads):
        heappush(heap, (-load, now))
        if now >= k - 1:
            while heap[0][1] <= now - k:
                heappop(heap)
            result.append(-heap[0][0])
    return result
```

# Correctness
**Invariant.** After minute `now`, the deque holds exactly the indexes in the window that have no later load at least as large.

A removed index is never needed. If it was beaten, a later index with a load at least as large stays in the window longer. If it expired, it belongs to no future window.

The maximum of the window, at its last occurrence, has no later load at least as large, so it is in the deque. Loads fall from front to back, so it is at the front.

# Wrong turns
- Keeping only the current maximum in a variable. For `[9, 2, 5]` and k = 2 the board shows 9 and then 5. When 9 expires, the variable has never heard of 5.
- Removing expired loads by value, as in "if the front equals the leaving load, drop it", while also deleting equal loads at the back. With duplicates the wrong one goes.
- Using `list.pop(0)` for the front. Every such call shifts the remaining items.

# Interview
- What if you need the peak and the lowest load? => Keep a second deque with rising loads. Both expire by the same test.
- What if k changes between questions? => For arbitrary ranges on fixed data, a sparse table answers each maximum in O(1) after O(n log n) preparation.
- Can you do it without a deque? => Yes. Cut the data into blocks of k, and store running maxima from each block's start and from its end. Every window's maximum is the larger of two stored values.

# Edge cases
- k = 1: the output is the input
- k equals the number of loads: one number
- Loads that only fall: the front expires every minute
- All loads equal, and negative loads

# Bug
tag: off-by-one
The expiry test uses `<` instead of `<=`. The window that ends at `now` begins at `now - k + 1`, so index `now - k` is already outside. The old peak stays on the board for one minute too long.

```python
from collections import deque

def peaks(loads, k):
    race = deque()
    result = []
    for now, load in enumerate(loads):
        while race and loads[race[-1]] <= load:
            race.pop()
        race.append(now)
        if race[0] < now - k:
            race.popleft()
        if now >= k - 1:
            result.append(loads[race[0]])
    return result
```

# Tests
```tests
entry = "peaks"
examples = [
    (([8, 3, 6, 7, 2, 1], 3), [8, 7, 7, 7], "8 3 6, then 3 6 7, then 6 7 2, then 7 2 1."),
    (([9, 2, 5], 2), [9, 5], "The 9 leaves and the 5 takes over."),
]
edges = [(([4], 1), "single"), (([5, 4, 3, 2], 2), "falling"), (([1, 2, 3, 4], 4), "whole-array"), (([3, 3, 3, 3], 2), "all-equal"), (([-5, -2, -9], 2), "negatives"), (([7, 1, 7, 1], 1), "width-one")]
def gen(rng):
    n = rng.randint(1, 9)
    return ([rng.randint(-4, 6) for _ in range(n)], rng.randint(1, n))
def big(rng, n):
    return ([rng.randint(-10000, 10000) for _ in range(n)], n // 2)
sizes = [3000, 9000, 27000]
```
