---
id: crew-roster
title: The festival roster
level: 3
concepts: [difference-arrays, prefix-sums]
lookalikes: [intervals, sliding-window, segment-trees]
tier: interview
minutes: 25
signature: def crew_per_day(days: int, shifts: list[list[int]]) -> list[int]:
tell: Many updates that add to a whole range, and the values are read only once, at the end.
transfer: false
related: [fewest-studios, rain-map]
---
# Statement
A festival runs for `days` days, numbered from 1. Crews sign up in groups. An entry `[first, last, people]` means that this group works on every day from `first` to `last`, **both included**.

Return a list with the number of people working on each day, starting with day 1.

# Constraints
- 1 ≤ days ≤ 100,000
- 0 ≤ len(shifts) ≤ 100,000
- 1 ≤ first ≤ last ≤ days
- 1 ≤ people ≤ 1,000

# Hints
1. In the slow version, how many days does one long entry touch? When does anybody look at those days?
2. Go from one day to the next. On which days does a single entry change the number of people?
3. Write only two things per entry: "this many more from here" and "this many fewer from there".
4. The people of an entry are still there on day `last`. On which day are they missing for the first time?
5. When all entries are written down, add up the changes from day 1 on.

# Coach
## There can be 100,000 entries, each covering 100,000 days. What is the bottleneck?
- ( ) Reading the entries :: That is one step per entry.
- (x) Touching each day of each entry :: That is up to 10,000,000,000 additions, though nobody asks for a day before all entries are in.
- ( ) Building the result list at the end :: It has only `days` numbers.

## Which facts about one entry are enough?
- (x) Its first day and the day after its last :: Between them the number of people does not change because of this entry.
- ( ) Its length and its number of people :: Two entries of equal length on different days would look the same.
- ( ) Its middle day :: Nothing changes there.

## An entry is [2, 4, 10]. Where do you write −10?
- ( ) At day 4 :: Then day 4 has no crew, but the group still works that day.
- ( ) At day 3 :: That takes the group away one day after it has come.
- (x) At day 5 :: It is the first day without them. For an entry that ends on the last day you need room for one more position.

# Brute
time: O(q · n) for q entries and n days
space: O(1) besides the output
Do what the text says: for each entry, add its people to each of its days.

```python
def crew_per_day(days, shifts):
    crew = [0] * days
    for first, last, people in shifts:
        for day in range(first - 1, last):
            crew[day] += people
    return crew
```

# Optimal
time: O(q + n)
space: O(n)
Store changes instead of values. An entry raises the level at `first` and lowers it on the day after `last`. A running sum over the changes gives the level for each day. The list has one extra place, so that an entry ending on the last day needs no special case.

```python
def crew_per_day(days, shifts):
    change = [0] * (days + 1)
    for first, last, people in shifts:
        change[first - 1] += people
        change[last] -= people        # day after last, 0-based
    crew, level = [], 0
    for day in range(days):
        level += change[day]
        crew.append(level)
    return crew
```

# Idiomatic
time: O(q + n)
space: O(n)
`accumulate` is the running sum. Drop the extra last entry, which is always 0.

```python
from itertools import accumulate

def crew_per_day(days, shifts):
    change = [0] * (days + 1)
    for first, last, people in shifts:
        change[first - 1] += people
        change[last] -= people
    return list(accumulate(change))[:days]
```

# Correctness
Look at a single entry. The running sum of its two changes is 0 before `first`, `people` from `first` to `last`, and 0 again afterwards. That is exactly what the entry adds to each day.

Running sums are additive: the running sum of several changes added together equals the sum of the individual running sums. So after all entries have been written into the same list, one running sum gives the total for every day. The order of the entries does not matter.

# Wrong turns
- Subtracting at `last` counted from day 1 but written into a list counted from 0, or the other way round. Test with a one-day entry such as `[1, 1, 5]`.
- Forgetting the extra place. An entry that ends on the last day then raises IndexError.
- Sorting and merging the entries as intervals. Merging answers "is anybody there", not "how many".

# Interview
- What if you are asked for one day between two entries? => Then you would have to add up again each time. A Fenwick tree over the changes gives O(log n) for both operations.
- What if days run up to 1,000,000,000? => Keep the changes in a dictionary and visit its days in sorted order. That is O(q log q) and independent of the number of days.
- How would you do it for rectangles in a grid? => Write four changes at the corners, then take running sums along the rows and along the columns.

# Edge cases
- No entries: only zeros.
- An entry for a single day.
- An entry over the whole festival.
- Entries that end on the last day.

# Bug
tag: off-by-one
The people are taken away on their last working day. The entry says "both included", so the change belongs to the day after.

```python
def crew_per_day(days, shifts):
    change = [0] * (days + 1)
    for first, last, people in shifts:
        change[first - 1] += people
        change[last - 1] -= people
    crew, level = [], 0
    for day in range(days):
        level += change[day]
        crew.append(level)
    return crew
```

# Tests
```tests
entry = "crew_per_day"
examples = [
    ((5, [[1, 3, 4], [2, 5, 1]]), [4, 5, 5, 1, 1], "both groups work on days 2 and 3"),
    ((3, [[2, 2, 7]]), [0, 7, 0], "a single day"),
    ((2, []), [0, 0], "nobody signed up"),
]
edges = [((1, [[1, 1, 3]]), "single"), ((4, [[1, 4, 2], [1, 4, 2]]), "whole-range"), ((3, [[3, 3, 5]]), "last-day"), ((4, [[1, 2, 1], [3, 4, 1]]), "side-by-side")]
def gen(rng):
    days = rng.randint(1, 8)
    shifts = []
    for _ in range(rng.randint(0, 6)):
        a, b = sorted((rng.randint(1, days), rng.randint(1, days)))
        shifts.append([a, b, rng.randint(1, 9)])
    return (days, shifts)
def big(rng, n):
    return (n, [[rng.randint(1, n // 4), rng.randint(3 * n // 4, n), rng.randint(1, 1000)] for _ in range(n)])
sizes = [2000, 6000, 18000]
```
