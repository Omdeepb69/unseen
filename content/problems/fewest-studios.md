---
id: fewest-studios
title: The fewest studios
level: 3
concepts: [intervals, heap-patterns]
lookalikes: [greedy, sliding-window, dp-1d]
tier: interview
minutes: 30
signature: def fewest_studios(sessions: list[list[int]]) -> int:
tell: You need the largest number of intervals that are open at one moment.
transfer: false
related: [road-works, late-booking, crew-roster]
---
# Statement
A music school rents studios. Each session `[start, end]` needs one studio from `start` up to `end`. At the moment `end` the studio is free again, so a session that starts then can use it.

Return the smallest number of studios with which all sessions can take place.

# Constraints
- 0 ≤ len(sessions) ≤ 100,000
- 0 ≤ start < end ≤ 1,000,000,000

# Hints
1. If five sessions run at the same moment, how many studios do you need at least? Could you ever need more than the largest such number?
2. At which moments can the number of running sessions reach a new maximum?
3. Go through the sessions by start. At each start, some earlier sessions may have ended. Which studio becomes free first?
4. Keep the end times of the occupied studios in a structure that gives you the smallest one quickly. Or: do you need to know at all which session ends?

# Coach
## Which number is the answer?
- ( ) The number of sessions that overlap some other session :: In a chain where each overlaps only the next, two studios are enough for any number of sessions.
- (x) The largest number of sessions running at one moment :: You need at least that many. And if a studio is taken over as soon as it is free, you never need more.
- ( ) The largest number of sessions that a single session overlaps :: One long session can overlap ten short ones that take place one after the other. Two studios are enough.

## Where do you have to count?
- (x) Only at the starts of sessions :: The number rises only when a session starts. A maximum is therefore reached at some start.
- ( ) At every minute of the day :: Times go up to 1,000,000,000, and nothing changes between two events.
- ( ) Only at the ends of sessions :: At an end the number falls, so the maximum was before.

## One session ends at 10 and another starts at 10. In which order do you process them?
- ( ) The order does not matter :: If the start comes first, you count one studio too many for a moment.
- ( ) The start first :: Then both would seem to run at 10. The statement says that the studio is free at the end time.
- (x) The end first :: The studio is given back and taken over at once.

# Brute
time: O(n²)
space: O(1)
A maximum is reached at some start. So for each start, count all sessions that are running at that moment, by looking at every session.

```python
def fewest_studios(sessions):
    most = 0
    for moment, _ in sessions:
        running = 0
        for start, end in sessions:
            if start <= moment < end:
                running += 1
        most = max(most, running)
    return most
```

# Optimal
time: O(n log n)
space: O(n)
Sort starts and ends separately. Go through the starts. Before each one, give back all studios whose end has been reached. Then take one. It does not matter which session belongs to an end, since only the number of occupied studios counts.

```python
def fewest_studios(sessions):
    starts = sorted(s for s, e in sessions)
    ends = sorted(e for s, e in sessions)
    done = most = 0
    for begun, start in enumerate(starts, start=1):
        while ends[done] <= start:
            done += 1
        most = max(most, begun - done)
    return most
```

# Idiomatic
time: O(n log n)
space: O(n)
Keep the end times of occupied studios in a heap. For each session in order of start, reuse the studio that becomes free first, if it is free in time. The heap never shrinks, so its size at the end is the answer. This version can also tell which session goes to which studio.

```python
from heapq import heappush, heapreplace

def fewest_studios(sessions):
    busy = []                          # end times
    for start, end in sorted(sessions):
        if busy and busy[0] <= start:
            heapreplace(busy, end)     # reuse the earliest
        else:
            heappush(busy, end)        # one more studio
    return len(busy)
```

# Correctness
**At least.** Sessions running at the same moment need different studios. So the largest number of simultaneous sessions, D, is a lower limit.

**Enough.** Hand out studios by start time, and open a new one only when all are occupied. When the k-th studio is opened, k − 1 sessions are running, plus the one that starts. So k ≤ D, and D studios are enough.

**The count is right.** When the loop reaches a start, `begun` sessions have started. `done` sessions have ended at or before this moment. Every session that has ended has also started, so `begun - done` are running. The maximum is reached at a start, and every start is checked. `ends[done]` always exists, because the largest end is later than every start.

# Wrong turns
- Counting how many sessions overlap a given one. Those need not overlap each other.
- Merging the sessions into blocks. That shows when some studio is used, not how many.
- Using `<` instead of `<=` when giving back. Then back-to-back sessions need two studios.

# Interview
- Which session gets which studio? => Store `(end, studio number)` in the heap, and pass on the number of the studio that is reused.
- What if each session needs several studios? => Treat it as changes: + k at the start, − k at the end. Sort the events with ends before starts, and take the largest running sum.
- What if there are only m studios, and as many sessions as possible should take place? => That is a different question. Sort by end, and give each session to the studio that became free most recently before its start.

# Edge cases
- No sessions: 0.
- Sessions back to back: 1.
- All at the same time: n.
- One long session with many short ones inside.

# Bug
tag: boundary
A studio is only given back if the end lies strictly before the next start. The statement says that it is free at the moment of the end, so sessions that follow directly need one studio too many.

```python
def fewest_studios(sessions):
    starts = sorted(s for s, e in sessions)
    ends = sorted(e for s, e in sessions)
    done = most = 0
    for begun, start in enumerate(starts, start=1):
        while ends[done] < start:
            done += 1
        most = max(most, begun - done)
    return most
```

# Tests
```tests
entry = "fewest_studios"
examples = [
    (([[9, 12], [10, 11], [11, 13]],), 2, "at 11 the second studio is taken over"),
    (([[1, 5], [2, 6], [3, 7]],), 3, "all three run at 3"),
    (([[1, 2], [2, 3], [3, 4]],), 1, "one after the other"),
]
edges = [(([],), "empty"), (([[4, 8]],), "single"), (([[1, 2], [1, 2], [1, 2]],), "duplicates"), (([[0, 100], [1, 2], [3, 4], [5, 6]],), "nested"), (([[5, 6], [1, 5]],), "boundary")]
def gen(rng):
    out = []
    for _ in range(rng.randint(0, 7)):
        a = rng.randint(0, 10)
        out.append([a, a + rng.randint(1, 5)])
    return (out,)
def big(rng, n):
    out = []
    for _ in range(n):
        a = rng.randint(0, 10**6)
        out.append([a, a + rng.randint(1, 10**5)])
    return (out,)
sizes = [2000, 6000, 18000]
```
