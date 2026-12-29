---
id: monotonic-queue
claim: An item that is older and no better than a newer one can never win again, so drop it at once.
minutes: 22
---
## say: The window forgets its maximum
A dashboard shows the highest load over the last 3 minutes. The readings are `4, 2, 6, 1, 3, 5`.

With a sliding window ([[sliding-window]]) a sum is easy to update: add the newcomer, subtract the one that leaves. Try it with a maximum. The window is `6, 1, 3` and its maximum is 6. Now the 6 leaves.

A single variable holding 6 cannot tell you what comes next. You would have to look at the whole window again.

## quiz: Why a sum is easier than a maximum
What is the real difference between the two?

- ( ) A maximum takes longer to compute than a sum :: Both read each item once. The first window costs the same.
- (x) Adding can be undone, taking a maximum cannot :: Subtracting reverses an addition. Nothing reverses `max`, because the losers were forgotten.
- ( ) A sum depends on the order of the items :: Neither of them does.

## predict: The cost of looking again
Falling readings, a window of 500 out of 1,000. How many readings does `max(window)` look at in total?

```python
n, k = 1000, 500
looks = 0
for start in range(n - k + 1):
    looks += k
print(looks)
```

- ( ) 1000 :: That would be one look per reading. Here every window is read in full.
- ( ) 500000 :: That is n × k. There are only n - k + 1 = 501 windows, because a window must fit inside the readings.
- (x) 250500 :: 501 windows × 500 readings. The work is O(n · k), which becomes O(n²) when k is about half of n.

## say: Who can still become the maximum?
Take the window `2, 6, 1`. Could the 2 ever be the maximum of a later window?

The 6 is larger, and it arrived later, so it will also leave later. Every window that still contains the 2 also contains the 6. The 2 has lost for good.

The 1 is different. It is smaller than 6, but it will still be there when the 6 has gone. It stays in the race.

So keep only the readings that have nothing larger **after** them.

## quiz: Who stays in the race?
The window holds `7, 3, 5, 5, 2` from oldest to newest. Which readings can still become the maximum of a later window?

- ( ) 7 only :: 7 is the maximum now. When it leaves, the next maximum has to come from somewhere.
- (x) 7, 5, 2 :: The 3 is beaten by a later 5. Of the two equal 5s, the newer one stays longer, so the older is not needed.
- ( ) 7, 5, 3, 2 :: The 3 is older than a 5 and smaller. No window will ever contain the 3 without that 5.

## key: The invariant
The candidates are in order of age **and** in decreasing order of value. So the front is the current maximum, and it is also the next one to expire.

A newcomer removes smaller candidates **at the back**. Age removes the candidate **at the front**.

## watch: Two ends, two reasons to leave
`best` holds indexes. Watch the 6 clear the queue when it arrives, and watch it leave later because it is too old.

```python
from collections import deque

def window_max(loads, k):
    best = deque()                # indexes, loads decreasing
    result = []
    for now, x in enumerate(loads):
        while best and loads[best[-1]] <= x:
            best.pop()            # beaten by a newer one
        best.append(now)
        if best[0] <= now - k:
            best.popleft()        # too old
        if now >= k - 1:
            result.append(loads[best[0]])
    return result

print(window_max([4, 2, 6, 1, 3, 5], 3))
```

## order: The lowest price of the last k days
The mirror image. Put the lines in order. Every day prints the lowest price of the last `k` days, including days before the first full window.

```python
from collections import deque
prices, k = [5, 3, 4, 6, 7], 3
low = deque()
for day, p in enumerate(prices):
    while low and prices[low[-1]] >= p:
        low.pop()
    low.append(day)
    if low[0] <= day - k:
        low.popleft()
    print(prices[low[0]])
```

```distract
    if low[0] < day - k:
    while low and prices[low[-1]] <= p:
```

## quiz: Counting the work
What does the whole pass cost for n readings and a window of k?

- (x) O(n), whatever k is :: Each index is appended once and removed at most once, at one end or the other. That is at most 2n queue operations.
- ( ) O(n · k), because of the inner while loop :: One step may remove up to k candidates, but each of them had to be added first. The total is bounded by n.
- ( ) O(n log k), because the queue is sorted :: It is sorted without sorting. The order appears because losers are removed on arrival.

## fix: The maximum that refuses to leave
This version returns `[6, 6, 5, 5, 5]` for `[6, 1, 3, 5, 2, 4, 4]` and k = 3, but the right answer is `[6, 5, 5, 5, 4]`. Find the moment when the 6 should have gone.

- hint: At index 3 the window covers indexes 1, 2 and 3. Which index is at the front?
- hint: Which indexes are outside a window of width k that ends at `now`?
- hint: The oldest index that is still inside is now - k + 1.

```python
from collections import deque

def window_max(loads, k):
    best = deque()
    result = []
    for now, x in enumerate(loads):
        while best and loads[best[-1]] <= x:
            best.pop()
        best.append(now)
        if now - best[0] > k:
            best.popleft()
        if now >= k - 1:
            result.append(loads[best[0]])
    return result
```

```tests
entry = "window_max"
cases = [(([6, 1, 3, 5, 2, 4, 4], 3), [6, 5, 5, 5, 4]), (([9, 8, 7, 6], 2), [9, 8, 7], "falling"), (([1, 2, 3], 1), [1, 2, 3], "width one"), (([5, 5, 5], 3), [5], "all equal"), (([4, 2, 6, 1, 3, 5], 3), [6, 6, 6, 5])]
```

```solution
from collections import deque

def window_max(loads, k):
    best = deque()
    result = []
    for now, x in enumerate(loads):
        while best and loads[best[-1]] <= x:
            best.pop()
        best.append(now)
        if now - best[0] >= k:
            best.popleft()
        if now >= k - 1:
            result.append(loads[best[0]])
    return result
```

## write: Smallest swing over k minutes
The **swing** of a window is its highest reading minus its lowest. Return the smallest swing over all windows of exactly `k` consecutive readings. You can assume 1 ≤ k ≤ len(loads).

One queue will not do. Decide what each of your two queues promises before you write code.

- hint: Keep one queue with decreasing values and one with increasing values. Both hold indexes.
- hint: Both queues expire by the same rule: the front leaves when its index is at most now - k.
- hint: From index k - 1 on, compare the difference of the two fronts with the best so far.

```python
from collections import deque

def smallest_swing(loads, k):
    pass
```

```tests
entry = "smallest_swing"
cases = [(([4, 2, 6, 5, 7, 1], 3), 2), (([5], 1), 0, "single"), (([3, 9, 1], 3), 8, "whole array"), (([4, 4, 4, 4], 2), 0, "all equal"), (([1, 4, 8, 13], 2), 3, "rising")]
def big(rng, n): return ([rng.randint(0, 10**6) for _ in range(n)], n // 2)
sizes = [6000, 18000, 54000]
```

```solution
from collections import deque

def smallest_swing(loads, k):
    high, low = deque(), deque()
    best = None
    for now, x in enumerate(loads):
        while high and loads[high[-1]] <= x:
            high.pop()
        while low and loads[low[-1]] >= x:
            low.pop()
        high.append(now)
        low.append(now)
        if high[0] <= now - k:
            high.popleft()
        if low[0] <= now - k:
            low.popleft()
        if now >= k - 1:
            swing = loads[high[0]] - loads[low[0]]
            if best is None or swing < best:
                best = swing
    return best
```

## say: Stack or queue, and when neither
A monotonic stack ([[monotonic-stack]]) only loses items at one end, because nothing expires. As soon as items also grow too old, you need the other end as well.

In Python use `collections.deque`. `list.pop(0)` moves every remaining item, so it brings the factor k back.

The queue needs a window whose two ends only move forward. If the queries jump around, such as "maximum of days 3 to 90, then of days 10 to 20", the discarded items may be needed again. Then you need a structure for range queries, or the queries sorted in a helpful order.

## recall: Why may an older, smaller item be deleted as soon as a larger one arrives?
The newer item leaves the window later. Every future window that contains the old one contains the larger one too, so the old one can never be the maximum.

## recall: Items leave a monotonic queue at both ends. What is the reason at each end?
At the back they are beaten by a newcomer. At the front they are too old for the window.

## recall: Why can a running sum be repaired with one variable, but a running maximum cannot?
Subtraction undoes addition. `max` throws the losers away, so when the maximum leaves, one variable does not know who is next.

## recall: Why must the queue hold indexes and not only values?
You need to know when the front has expired. The index tells you its age, and the value is one lookup away.

## recall: When does a monotonic queue stop working?
When a window's ends can move backwards or jump. A discarded item may then be needed again.
