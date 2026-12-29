---
id: late-booking
title: The late booking
level: 3
concepts: [intervals]
lookalikes: [heaps, difference-arrays, two-pointers]
tier: interview
minutes: 25
signature: def add_booking(calendar: list[list[int]], new: list[int]) -> list[list[int]]:
tell: The intervals are already sorted and separate, so a new one splits them into before, touching and after.
transfer: false
related: [road-works, fewest-studios]
---
# Statement
A ferry keeps a calendar of its busy times: `[start, end]` pairs, sorted by start, that neither overlap nor touch.

Now a late booking `new = [start, end]` comes in. It is accepted in any case. If it overlaps or touches busy times that are already there, they become **one** busy time.

Return the new calendar, again sorted and without overlapping or touching entries. Do not change the list you were given.

# Constraints
- 0 ≤ len(calendar) ≤ 100,000
- 0 ≤ start ≤ end ≤ 1,000,000,000 for all pairs
- Times that share one point, such as [1, 3] and [3, 5], count as touching

# Hints
1. Appending the booking and merging everything again would work. Which information would you ignore by doing so?
2. The existing busy times fall into three groups, seen from the new booking. Which ones?
3. When does a busy time lie completely before the booking? When completely after it?
4. The middle group becomes a single entry. How do you compute its start and its end?

# Coach
## Why is sorting everything again not the best answer?
- ( ) It gives a wrong result :: It is correct. It only does more than necessary.
- ( ) Sorting is not possible with pairs :: Python compares pairs by their first element, then the second.
- (x) All entries but one are in order :: One pass is enough. In Python, sorting a nearly sorted list is also fast, but you should be able to do it without.

## When does the busy time [a, b] lie completely before the booking [s, e], without touching?
- (x) b < s :: It ends before the booking starts. With b == s they share a point and belong together.
- ( ) a < s :: It may start earlier and still reach into the booking.
- ( ) b <= s :: That would keep touching times apart, against the statement.

## Three busy times touch the booking. What is the new entry?
- ( ) From the start of the first to the end of the last :: The booking itself may start earlier or end later than all of them.
- (x) From the smallest to the largest of all their times :: Widen the booking step by step with `min` and `max` while busy times touch it.
- ( ) The booking as it was given :: The touching times may reach further than the booking.

# Brute
time: O(n²)
space: O(n)
Search the calendar for any entry that touches the booking, remove it, widen the booking, and start searching from the beginning again. When nothing touches it any more, add it. The entries before the booking are read again after every hit.

```python
def add_booking(calendar, new):
    rest = [entry[:] for entry in calendar]
    s, e = new
    again = True
    while again:
        again = False
        for i, (a, b) in enumerate(rest):
            if a <= e and s <= b:
                s, e = min(s, a), max(e, b)
                rest.pop(i)
                again = True
                break
    return sorted(rest + [[s, e]])
```

# Optimal
time: O(n)
space: O(n) for the result
Three phases in one pass. Copy all entries that end before the booking starts. Absorb all that start no later than it ends, widening the booking. Copy the rest.

```python
def add_booking(calendar, new):
    s, e = new
    out, i, n = [], 0, len(calendar)
    while i < n and calendar[i][1] < s:          # before
        out.append(calendar[i])
        i += 1
    while i < n and calendar[i][0] <= e:         # touching
        s = min(s, calendar[i][0])
        e = max(e, calendar[i][1])
        i += 1
    out.append([s, e])
    return out + calendar[i:]                    # after
```

# Idiomatic
time: O(log n) to find the place, O(n) to copy
space: O(n)
In a calendar without overlaps, starts and ends are both sorted. Two binary searches find the borders of the touching group. Only its first and last entry are needed.

```python
from bisect import bisect_left, bisect_right

def add_booking(calendar, new):
    s, e = new
    lo = bisect_left(calendar, s, key=lambda t: t[1])
    hi = bisect_right(calendar, e, key=lambda t: t[0])
    if lo < hi:
        s = min(s, calendar[lo][0])
        e = max(e, calendar[hi - 1][1])
    return calendar[:lo] + [[s, e]] + calendar[hi:]
```

# Correctness
Entries are sorted and separate, so their ends are sorted as well. Hence the entries with end < s form a block at the front. They do not touch the booking.

After them, every entry ends at or after s. It touches the booking exactly when it starts at or before e. Widening e to the end b of such an entry does not reach further entries, because the next one starts after b. So the second loop absorbs exactly the entries that touch the original booking.

The rest starts after the widened end. The result is therefore sorted and separate, and it covers exactly the old times plus the booking.

# Wrong turns
- Forgetting to add the booking when nothing touches it, or when it lies after all entries.
- Testing "start inside the booking or end inside the booking". An entry that contains the whole booking is missed: [0, 9] and [3, 4].
- Changing `calendar[i][1]` in place. The statement asks you to leave the given list as it is, and the inner lists are part of it.

# Interview
- Bookings arrive all day. What do you use? => A sorted list with binary search is good up to many thousands, since moving the entries is fast in practice. Beyond that, a balanced search tree keyed by start.
- What if overlapping bookings had to be refused? => Find the place with binary search and check only the entry before it and the one after it.
- What if a time range is cancelled? => Same three groups. The middle group is cut: up to two pieces remain, one on each side of the cancelled range.

# Edge cases
- An empty calendar.
- The booking lies before or after everything.
- The booking lies inside an existing entry, so nothing changes.
- The booking covers everything.
- It touches at exactly one point.

# Bug
tag: lost-update
The end of the booking is replaced by the end of the entry it absorbs. If the entry ends earlier, the booking is cut off.

```python
def add_booking(calendar, new):
    s, e = new
    out, i, n = [], 0, len(calendar)
    while i < n and calendar[i][1] < s:
        out.append(calendar[i])
        i += 1
    while i < n and calendar[i][0] <= e:
        s = min(s, calendar[i][0])
        e = calendar[i][1]
        i += 1
    out.append([s, e])
    return out + calendar[i:]
```

# Tests
```tests
entry = "add_booking"
examples = [
    (([[1, 2], [4, 6], [9, 12]], [5, 9]), [[1, 2], [4, 12]], "[4, 6] overlaps and [9, 12] touches"),
    (([[1, 2], [8, 9]], [4, 5]), [[1, 2], [4, 5], [8, 9]], "nothing touches it"),
    (([[0, 9]], [3, 4]), [[0, 9]], "already busy"),
]
edges = [(([], [2, 3]), "empty"), (([[5, 6]], [1, 2]), "before-all"), (([[1, 2]], [5, 6]), "after-all"), (([[1, 2], [4, 5], [7, 8]], [0, 10]), "covers-all"), (([[1, 3]], [3, 3]), "boundary")]
def gen(rng):
    t, cal = rng.randint(0, 2), []
    for _ in range(rng.randint(0, 5)):
        e = t + rng.randint(0, 3)
        cal.append([t, e])
        t = e + rng.randint(1, 3)
    a = rng.randint(0, 18)
    return (cal, [a, a + rng.randint(0, 7)])
def big(rng, n):
    return ([[4 * i, 4 * i + 2] for i in range(n)], [n, 3 * n])
sizes = [3000, 9000, 27000]
```
