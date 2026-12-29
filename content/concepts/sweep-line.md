---
id: sweep-line
claim: Between two events nothing changes, so visit the events in order and ignore all the time in between.
minutes: 26
---
## say: Asking every minute
A museum wants to know its busiest moment. Each visitor has an arrival and a departure time. Times are in milliseconds, so one day has 86,400,000 of them.

You could count the visitors in every millisecond. For 1,000 visitors that is absurd: they cause only 2,000 changes in the whole day. Between two changes the count stays the same.

So the interesting moments are the arrivals and departures. Nothing else needs a look.

## quiz: How many moments matter?
There are n visitors, each with one arrival and one departure. At how many moments can the number of visitors change?

- (x) At most 2n :: One change per arrival and one per departure. Some may fall on the same moment.
- ( ) n :: That counts arrivals only. Departures change the number as well.
- ( ) As many as the day has milliseconds :: The length of the day does not matter. Only the events do.

## say: A line that moves from left to right
Draw each visit as a bar on a time axis. Move a vertical line across it from left to right. It carries one number: how many bars it touches right now.

- At a start, the number goes up by 1.
- At an end, it goes down by 1.

Sort all these events by time and process them. You know this idea from [[difference-arrays]]: there the array index was the time. Here only the times that occur are stored, so they may be as large as you like.

## watch: The busiest moment
`inside` is the state of the line. Watch how it changes only at events.

```python
visits = [(1, 6), (4, 9), (5, 7), (8, 10)]

events = []
for start, end in visits:
    events.append((start, +1))
    events.append((end, -1))
events.sort()

inside = most = 0
for time, change in events:
    inside += change
    most = max(most, inside)
print(most)
```

## predict: Both at the same moment
One visitor leaves at 5, and another arrives at 5. The visits are half-open: at 5 the first visitor has already gone. What does this print?

```python
events = [(1, +1), (5, -1), (5, +1), (9, -1)]
events.sort()

inside = most = 0
for time, change in events:
    inside += change
    most = max(most, inside)
print(most)
```

- ( ) 2 :: That would happen if the arrival came first. With tuples (time, change) the -1 sorts before the +1.
- ( ) 0 :: The first event already raises the number to 1.
- (x) 1 :: At equal times the tuple comparison goes on to the second part, and -1 comes before +1. The departure is processed first.

## key: Order of events, and order at ties
The state of the line is correct **after all events at one position** have been processed.

What comes first at a tie is part of the problem. If touching does not count as overlap, process ends before starts. If it does count, process starts before ends.

## quiz: Hotel guests and phone calls
Phone calls are given as (first second, last second), with both seconds in use. How do you find the largest number of calls at the same time?

- ( ) Sort (first, +1) and (last, -1) as they are :: At a tie the end comes first. A call that ends in second 5 and one that begins in second 5 would not be seen as overlapping, but they do.
- (x) Use (first, +1) and (last + 1, -1) :: The line is free again one second after the last one in use. Now ends first is right.
- ( ) Use (first, +1) and (last - 1, -1) :: That ends each call a second too early.

## order: When is it fullest?
This version prints the first moment with the highest count. Put the lines in order.

```python
visits = [(2, 5), (3, 9), (4, 6), (7, 8)]
events = [(s, 1) for s, e in visits]
events += [(e, -1) for s, e in visits]
inside = most = 0
moment = None
for time, change in sorted(events):
    inside += change
    if inside > most:
        most, moment = inside, time
print(most, moment)
```

```distract
    if inside >= most:
events += [(e, 1) for s, e in visits]
```

## say: More than a counter
The line can carry any state that is easy to update:

- **A number**, when you only count what is active.
- **A sum**, when each interval brings a weight.
- **A set or a heap**, when you need to know *which* intervals are active, for example the highest one.

Before you process an event you can also use the **gap** since the last one. The state was constant there, so its contribution is state × width. That is how covered lengths and areas are measured.

## fill: How long was the museum open?
Return the total time during which at least one visitor was inside. Overlaps count once. For `[(1, 4), (3, 6), (8, 9)]` the answer is 6.

- hint: The stretch from the last event to this one counts if the line had somebody inside during it.
- hint: That is decided by `inside` before this event is applied.
- hint: After the event, remember its time as the new last position.

```python
def covered(visits):
    events = [(s, 1) for s, e in visits] + [(e, -1) for s, e in visits]
    events.sort()
    total = inside = 0
    last = 0
    for time, change in events:
        if ___:
            total += ___
        inside += change
        last = time
    return total
```

```tests
entry = "covered"
cases = [(([(1, 4), (3, 6), (8, 9)],), 6), (([],), 0, "empty"), (([(0, 10), (2, 3)],), 10, "nested"), (([(1, 2), (2, 3)],), 2, "touching"), (([(5, 7), (5, 7)],), 2, "identical")]
```

```solution
def covered(visits):
    events = [(s, 1) for s, e in visits] + [(e, -1) for s, e in visits]
    events.sort()
    total = inside = 0
    last = 0
    for time, change in events:
        if inside > 0:
            total += time - last
        inside += change
        last = time
    return total
```

## write: The load profile
Machines run from `start` to `end` and draw `power` while they run (at `end` they are off). Return the power drawn over time as a list of pairs `(time, power)`: one pair for each moment at which the total **changes**, with the new total.

For `[(1, 5, 10), (3, 5, 20)]` the answer is `[(1, 10), (3, 30), (5, 0)]`. If one machine stops exactly when another with the same power starts, nothing changes, and there is no pair.

- hint: Add up all changes that happen at the same time in a dictionary: change[start] += power, change[end] -= power.
- hint: Go through the times in sorted order with a running total.
- hint: Times whose changes cancel out leave the total as it was. Skip them.

```python
from collections import defaultdict

def profile(machines):
    pass
```

```tests
entry = "profile"
cases = [(([(1, 5, 10), (3, 5, 20)],), [(1, 10), (3, 30), (5, 0)]), (([(1, 3, 7), (3, 6, 7)],), [(1, 7), (6, 0)], "nothing changes at 3"), (([],), [], "empty"), (([(0, 9, 1), (2, 4, 5)],), [(0, 1), (2, 6), (4, 1), (9, 0)], "nested"), (([(1, 3, 4), (3, 5, 9)],), [(1, 4), (3, 9), (5, 0)], "handover")]
def big(rng, n):
    out = []
    for _ in range(n):
        s = rng.randint(0, 10**9)
        out.append((s, s + rng.randint(1, 10**8), rng.randint(1, 50)))
    return (out,)
sizes = [2000, 6000, 18000]
```

```solution
from collections import defaultdict

def profile(machines):
    change = defaultdict(int)
    for start, end, power in machines:
        change[start] += power
        change[end] -= power
    result, total = [], 0
    for time in sorted(change):
        if change[time]:
            total += change[time]
            result.append((time, total))
    return result
```

## say: When not to sweep
Sweeping sorts all events first, so everything must be known in advance. If intervals arrive one at a time and you must answer after each, you need a structure that supports updates.

If the positions are small, such as minutes of a day, a difference array is simpler and needs no sorting.

And if you must **choose** intervals and not only measure them, the line gives you the conflicts, but the choice needs an argument of its own, as in the greedy method.

## recall: Why is it enough to look at the starts and ends of intervals?
Between two neighbouring events nothing starts or ends, so the state is constant there. The maximum and every change occur at events.

## recall: When must ends be processed before starts at the same position?
When intervals that touch do not overlap, because the end is no longer part of the interval. Otherwise the count is too high for a moment.

## recall: Intervals include both end points and are whole numbers. How do you prepare the events?
Use (start, +1) and (end + 1, -1). The interval stops being active one step after its last point.

## recall: How do you measure the total covered length with a sweep?
At each event, if somebody was active since the last event, add the distance between the two events. Then apply the change.

## recall: What does a sweep line cost, and what dominates?
O(n log n). Sorting the 2n events dominates. The pass itself is O(n) if the state is a number, or O(n log n) with a heap.
