---
id: intervals
claim: Sort intervals by start and you only ever need to compare with the one you are holding.
minutes: 24
---
## say: Too many pairs of meetings
A calendar holds bookings as pairs `[start, end]`. You want the times when at least one booking is active, as few clean blocks as possible.

`[1, 4] [9, 12] [3, 6] [6, 8]` becomes `[1, 8] [9, 12]`.

Any booking may touch any other, so the first idea compares all pairs. And after joining two bookings, the bigger block may touch a third that you already passed. So you start over. That is O(n²) or worse.

Before removing the waste, one question has to be answered exactly: when do two intervals overlap?

## quiz: When do [a, b] and [c, d] share a point?
Both ends belong to the interval. Which test is right?

- ( ) a <= c and c <= b :: That misses the case where the second one starts first: [5, 9] and [3, 6] overlap, but 5 ≤ 3 is False.
- (x) a <= d and c <= b :: Each one starts before the other ends. It is easier to see through its opposite: they miss each other when b < c or d < a.
- ( ) a <= c and d <= b :: That says the second lies completely inside the first.

## key: Sorted by start, one question is left
With bookings sorted by start, the next one cannot begin before the block you are building.

So it overlaps the block exactly when **its start ≤ the block's end**. If it does not, no later booking can overlap that block either, because they start even later. The block is finished.

## watch: Merging
`out[-1]` is the block being built. Note the `max`: a short booking may end before the block does.

```python
def merge(bookings):
    out = []
    for start, end in sorted(bookings):
        if out and start <= out[-1][1]:
            out[-1][1] = max(out[-1][1], end)
        else:
            out.append([start, end])
    return out

print(merge([[1, 4], [9, 12], [3, 6], [6, 8]]))
```

## predict: Without the max
Someone writes `out[-1][1] = end`. What happens with a booking inside another one?

```python
def merge(bookings):
    out = []
    for start, end in sorted(bookings):
        if out and start <= out[-1][1]:
            out[-1][1] = end
        else:
            out.append([start, end])
    return out

print(merge([[1, 10], [2, 3], [5, 6]]))
```

- ( ) [[1, 10]] :: That is the right answer to the question. The code shrinks the block instead.
- ( ) [[1, 6]] :: After [2, 3] the block is [1, 3]. Then 5 ≤ 3 is False, so [5, 6] starts a new block.
- (x) [[1, 3], [5, 6]] :: The block's end was pulled back from 10 to 3. Six of the nine booked hours disappeared.

## quiz: Does touching count?
One booking is [1, 4], the next is [4, 6]. Should they be merged?

- ( ) Always, they share the point 4 :: For "when is the room in use", yes. For "can one person attend both", no: leaving at 4 and starting at 4 is fine.
- ( ) Never, one ends before the other starts :: Neither ends before the other: both contain 4. Whether that matters is up to the problem.
- (x) It depends, so find out before coding :: The whole difference is `<=` or `<`. Read the statement, or ask. It is the most common wrong answer in interval problems.

## order: Can one person attend all?
Meetings are half-open: one that ends at 4 and one that starts at 4 do not clash. Assemble the check.

```python
def can_attend_all(meetings):
    meetings = sorted(meetings)
    for i in range(1, len(meetings)):
        if meetings[i][0] < meetings[i - 1][1]:
            return False
    return True
print(can_attend_all([[4, 6], [1, 4], [8, 9]]))
print(can_attend_all([[4, 6], [1, 5]]))
```

```distract
        if meetings[i][0] <= meetings[i - 1][1]:
    for i in range(len(meetings)):
```

## say: How many at once?
A new question: how many rooms are needed? That is the largest number of meetings running at the same moment.

Blocks do not help here. But walk along time and count. At each start, one more is running. At each end, one fewer. The count can only reach a new maximum at a start.

You do not need to know **which** meeting ends, only that one does. So sort all the starts and all the ends separately, and walk both lists with two pointers ([[two-pointers]]).

## fill: Count the rooms
Meetings are half-open: a room is free again at the moment its meeting ends. Fill in the comparison and the update.

- hint: `starts[i]` and `ends[j]` are the next events of each kind. Which one comes first?
- hint: If a meeting starts at the moment another ends, the end counts first.

```python
def rooms(meetings):
    starts = sorted(s for s, e in meetings)
    ends = sorted(e for s, e in meetings)
    j = running = most = 0
    for start in starts:
        while ends[j] ___ start:
            running -= 1
            j += 1
        ___
        most = max(most, running)
    return most
```

```tests
entry = "rooms"
cases = [(([[1, 12], [2, 5], [6, 9]],), 2), (([[1, 4], [4, 6]],), 1, "back to back"), (([],), 0, "empty"), (([[1, 9], [2, 8], [3, 7]],), 3, "nested"), (([[5, 6], [5, 6]],), 2, "identical")]
```

```solution
def rooms(meetings):
    starts = sorted(s for s, e in meetings)
    ends = sorted(e for s, e in meetings)
    j = running = most = 0
    for start in starts:
        while ends[j] <= start:
            running -= 1
            j += 1
        running += 1
        most = max(most, running)
    return most
```

## quiz: Keep the most meetings
You may drop meetings so that none of the rest overlap, and want to keep as many as possible. Which one do you take first?

- ( ) The one that starts earliest :: It may last all day. [0, 100] blocks [1, 2], [3, 4] and [5, 6].
- ( ) The shortest one :: [4, 6] is shorter than [1, 5] and [5, 9], but it clashes with both. Taking it leaves 1 instead of 2.
- (x) The one that ends earliest :: Any plan can swap its first meeting for this one without creating a clash, since it ends no later. Here you sort by **end**. See [[greedy]].

## write: Common free time of two people
`a` and `b` are lists of `[start, end]` when each person is free. Each list is sorted and its intervals do not overlap or touch. Return the intervals when **both** are free. Leave out pieces of length 0.

- hint: For one interval from each list, the common part runs from the larger start to the smaller end.
- hint: After looking at a pair, one of the two can never overlap anything else. Which one?
- hint: Move on in the list whose interval ends first.

```python
def both_free(a, b):
    pass
```

```tests
entry = "both_free"
cases = [(([[1, 5], [8, 12]], [[3, 9], [11, 20]]), [[3, 5], [8, 9], [11, 12]]), (([[1, 3]], [[3, 6]]), [], "only touching"), (([], [[1, 2]]), [], "one is empty"), (([[1, 10]], [[2, 3], [4, 5]]), [[2, 3], [4, 5]], "nested")]
def big(rng, n): return ([[10 * i, 10 * i + 6] for i in range(n)], [[10 * i + 4, 10 * i + 9] for i in range(n)])
sizes = [1000, 3000, 9000]
```

```solution
def both_free(a, b):
    out = []
    i = j = 0
    while i < len(a) and j < len(b):
        lo = max(a[i][0], b[j][0])
        hi = min(a[i][1], b[j][1])
        if lo < hi:
            out.append([lo, hi])
        if a[i][1] < b[j][1]:
            i += 1
        else:
            j += 1
    return out
```

## say: Start, end, or both?
- **Merge or cover**: sort by start, hold one block.
- **Keep as many as possible**: sort by end, take the earliest end.
- **How many at once**: sort starts and ends separately, or as a list of events. That grows into [[sweep-line]].

If the times are small whole numbers, a difference array also counts what runs at once ([[difference-arrays]]).

If intervals arrive one by one and you must answer in between, a sorted list with [[binary-search]] finds the place in O(log n).

## recall: After sorting by start, why is comparing with only the last block enough?
The next interval starts no earlier than all previous ones. If it starts after the last block's end, so do all later ones, and that block is finished.

## recall: Why does merging need max(block end, new end)?
The new interval may lie inside the block. Taking its end would shrink the block and lose covered time.

## recall: When do [a, b] and [c, d] not overlap?
When one ends before the other starts: b < c or d < a. Whether touching counts decides between < and ≤.

## recall: Why can you count simultaneous meetings from separately sorted starts and ends?
The number running only depends on how many have started and how many have ended, not on which end belongs to which start.

## recall: Keeping the most non-overlapping intervals: which sort key, and why?
The end. The interval that ends first leaves the most room, and any best plan can swap its first interval for it without a clash.
