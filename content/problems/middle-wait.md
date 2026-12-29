---
id: middle-wait
title: The middle waiting time
level: 4
concepts: [heap-patterns]
lookalikes: [sliding-window, prefix-sums, monotonic-queue]
tier: interview
minutes: 35
signature: class MiddleWait:\n    def __init__(self):\n        pass\n\n    def add(self, minutes: int) -> None:\n        pass\n\n    def middle(self) -> float:\n        pass
tell: The data keeps growing and you are asked for its middle value again and again.
transfer: false
related: [loudest-errors]
---
# Statement
A clinic wants to show how long patients typically wait. An average is misleading, because one patient who waited for hours pulls it up. So the clinic uses the **median**: the value in the middle of all waiting times when they are sorted. With an even number of values, it is the average of the two in the middle.

Build a class `MiddleWait`:

- `add(minutes)` records one more waiting time.
- `middle()` returns the median of everything recorded so far.

# Constraints
- 0 ≤ minutes ≤ 100,000
- `middle()` is called only after at least one `add`
- Up to 100,000 calls in total

# Hints
1. If the list were always sorted, `middle()` would be one lookup. What would `add` cost?
2. Sorting keeps every item in order. Which items do you really need to find quickly?
3. The median sits on a border: the largest value of the lower half and the smallest value of the upper half.
4. Keep the lower half in a max-heap and the upper half in a min-heap. After each `add`, make sure that the halves are separated and that their sizes differ by at most one.

# Coach
## You keep a sorted list and use bisect.insort. What dominates the cost of add?
- ( ) Finding the place, O(n) :: Binary search finds it in O(log n).
- (x) Shifting the items behind it, O(n) :: The list is one block of memory, so everything after the new item moves. That is fast in C, but it grows with n.
- ( ) Nothing, insort is O(log n) :: That is true for the search only.

## Low half 2, 4, 5 and high half 8, 9. Now 7 arrives. What should the halves be?
- ( ) Low 2, 4, 5, 7 and high 8, 9 :: The halves are separated, but the sizes 4 and 2 are out of balance. The median would be wrong.
- ( ) Low 2, 4, 7 and high 5, 8, 9 :: 7 is larger than 5, so the halves are mixed up.
- (x) Low 2, 4, 5 and high 7, 8, 9 :: Separated and equal in size. The median is (5 + 7) / 2 = 6.

## Why push a new value through the low heap into the high heap before repairing the sizes?
- (x) The largest of the low half moves up, so the halves stay separated without any comparison :: Whatever the new value is, the item that crosses the border is the right one.
- ( ) It is faster than one push :: It is two operations instead of one. The gain is that there are no cases to get wrong.
- ( ) It keeps the sizes equal :: It does not. The high half grows by one each time, which is why the repair step follows.

# Brute
time: O(1) per add, O(n log n) per middle
space: O(n)
Collect everything and sort a copy when the median is needed. Each question sorts almost the same data again.

```python
class MiddleWait:
    def __init__(self):
        self.waits = []

    def add(self, minutes):
        self.waits.append(minutes)

    def middle(self):
        ordered = sorted(self.waits)
        n = len(ordered)
        return (ordered[(n - 1) // 2] + ordered[n // 2]) / 2
```

# Optimal
time: O(log n) per add, O(1) per middle
space: O(n)
Split the values into a lower and an upper half. `low` is a max-heap (negated numbers), `high` a min-heap, and `low` may be one item larger. A new value passes through `low`, whose largest item moves to `high`. If `high` is now the larger one, its smallest item moves back.

```python
from heapq import heappush, heappop, heappushpop

class MiddleWait:
    def __init__(self):
        self.low = []        # max-heap, numbers negated
        self.high = []       # min-heap

    def add(self, minutes):
        top = -heappushpop(self.low, -minutes)
        heappush(self.high, top)
        if len(self.high) > len(self.low):
            heappush(self.low, -heappop(self.high))

    def middle(self):
        if len(self.low) > len(self.high):
            return -self.low[0]
        return (self.high[0] - self.low[0]) / 2
```

# Idiomatic
time: O(n) per add, O(1) per middle
space: O(n)
A sorted list with `insort`. On paper each `add` is linear. In practice shifting 100,000 pointers is one fast memory copy of some microseconds, so this passes comfortably and is hard to get wrong. Say in an interview that you know the difference.

```python
from bisect import insort

class MiddleWait:
    def __init__(self):
        self.ordered = []

    def add(self, minutes):
        insort(self.ordered, minutes)

    def middle(self):
        a, n = self.ordered, len(self.ordered)
        return (a[(n - 1) // 2] + a[n // 2]) / 2
```

# Correctness
Two promises hold after every `add`.

**Separated.** Everything in `low` is at most everything in `high`. The new value joins `low`, and the largest item there moves to `high`. What stays in `low` is at most that item, and the item is at most the old top of `high`, unless it is the new value, which then belongs above `low` anyway. Moving the smallest item of `high` back keeps the order as well.

**Balanced.** `high` grows by one, and if it is then larger than `low`, one item moves back. So `low` has the same size or one item more.

With both promises, the items around the middle of the sorted order are the tops of the two heaps, so `middle()` is correct.

# Wrong turns
- Pushing to the smaller heap without comparing. After 5, 1 and 2 the lower heap holds 5 and 2 and reports 5, but the median is 2.
- Forgetting a minus sign when an item changes heaps. Then `low` holds positive and negative numbers.
- Using `//` for the average. The median of 2 and 3 is 2.5, not 2.

# Interview
- The waiting times are whole minutes from 0 to 300. Can it be simpler? => Yes. Count how often each minute occurs and walk through 301 counters. `add` is O(1) and `middle` has a fixed cost.
- Only the last 1,000 patients should count. => When an old value leaves, mark it as deleted, keep the number of live items per heap, and throw marked items away when they reach the top.
- How would you get the 95th percentile? => Same structure, other size rule: `low` holds 95 percent of the items.

# Edge cases
- One value: it is the median
- An even number of values with two different ones in the middle
- Many equal values
- Values that arrive in rising or falling order

# Bug
tag: broken-invariant
The heap is chosen by size alone. The new value is never compared with the border, so a small value can end up in the upper half. The tops are then not the two middle values.

```python
from heapq import heappush, heappop

class MiddleWait:
    def __init__(self):
        self.low = []
        self.high = []

    def add(self, minutes):
        if len(self.low) > len(self.high):
            heappush(self.high, minutes)
        else:
            heappush(self.low, -minutes)

    def middle(self):
        if len(self.low) > len(self.high):
            return -self.low[0]
        return (self.high[0] - self.low[0]) / 2
```

# Tests
```tests
entry = "MiddleWait"
kind = "class"
compare = "float"
examples = [
    ((["MiddleWait", "add", "middle", "add", "middle", "add", "middle"], [[], [8], [], [3], [], [30], []]), [None, None, 8, None, 5.5, None, 8], "Sorted: 8, then 3 8, then 3 8 30."),
    ((["MiddleWait", "add", "add", "add", "add", "middle"], [[], [4], [4], [9], [1], []]), [None, None, None, None, None, 4], "Sorted: 1 4 4 9. The two in the middle are both 4."),
]
edges = [
    ((["MiddleWait", "add", "middle"], [[], [0], []]), "single"),
    ((["MiddleWait", "add", "add", "add", "middle"], [[], [5], [1], [2], []]), "mixed-halves"),
    ((["MiddleWait", "add", "add", "add", "middle"], [[], [5], [5], [5], []]), "all-equal"),
    ((["MiddleWait", "add", "add", "add", "add", "middle"], [[], [9], [7], [5], [3], []]), "falling"),
]
def gen(rng):
    ops, params = ["MiddleWait"], [[]]
    for _ in range(rng.randint(1, 9)):
        ops += ["add", "middle"]
        params += [[rng.randint(0, 9)], []]
    return (ops, params)
def big(rng, n):
    ops, params = ["MiddleWait"], [[]]
    for _ in range(n):
        ops += ["add", "middle"]
        params += [[rng.randint(0, 100000)], []]
    return (ops, params)
sizes = [2000, 6000, 18000]
```
