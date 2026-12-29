---
id: sweep-line
title: Sweep line
group: Order and choose
when: Intervals or shapes start and stop, and you need a maximum, a total or a profile of what is active.
concepts: [sweep-line, intervals]
tier: interview
time: O(n log n)
space: O(n)
---
# Signals
- "How many at the same time", "busiest moment", "how many rooms are needed"
- Total length or area covered by overlapping pieces
- The outline of overlapping shapes
- Positions up to a billion, but only n objects

# Reasoning
Checking every position is wasteful, because the set of active objects changes only where one starts or ends. Turn each object into two events, sort them by position, and keep the state of an imaginary line that passes over them. Between two events the state is constant, so any measure of that stretch is state times width.

# Invariant
After all events at position x, the state describes exactly the objects that cover the stretch from x to the next event.

# Python
```python
from heapq import heappush, heappop

def most_at_once(intervals):
    """Half-open (start, end): touching is no overlap."""
    events = [(s, 1) for s, _ in intervals]
    events += [(e, -1) for _, e in intervals]
    active = most = 0
    for _, change in sorted(events):      # -1 before +1 at ties
        active += change
        most = max(most, active)
    return most

def highest_profile(blocks):
    """(left, right, height) to [(x, new height), ...]."""
    events = [(l, -h, r) for l, r, h in blocks]
    events += [(r, 0, 0) for _, r, _ in blocks]
    alive = [(0, float("inf"))]           # (-height, right end)
    result = [(0, 0)]
    for x, neg, right in sorted(events):
        while alive[0][1] <= x:           # ended: lazy removal
            heappop(alive)
        if neg:
            heappush(alive, (neg, right))
        height = -alive[0][0]
        if height != result[-1][1]:
            result.append((x, height))
    return result[1:]
```

# Java
```java
static int mostAtOnce(int[][] intervals) {
    int[][] events = new int[intervals.length * 2][];
    int k = 0;
    for (int[] iv : intervals) {
        events[k++] = new int[] {iv[0], 1};
        events[k++] = new int[] {iv[1], -1};
    }
    Arrays.sort(events, (a, b) -> a[0] != b[0]
        ? Integer.compare(a[0], b[0])
        : Integer.compare(a[1], b[1]));
    int active = 0, most = 0;
    for (int[] e : events) {
        active += e[1];
        most = Math.max(most, active);
    }
    return most;
}
```

# C++
```cpp
int mostAtOnce(const vector<pair<int, int>>& intervals) {
    vector<pair<int, int>> events;
    for (auto [s, e] : intervals) {
        events.push_back({s, 1});
        events.push_back({e, -1});
    }
    sort(events.begin(), events.end());
    int active = 0, most = 0;
    for (auto [x, change] : events) {
        active += change;
        most = max(most, active);
    }
    return most;
}
```

# Check
```python
assert most_at_once([(1, 6), (4, 9), (5, 7), (8, 10)]) == 3
assert most_at_once([(1, 5), (5, 9)]) == 1
assert most_at_once([]) == 0
assert highest_profile([(1, 5, 3), (2, 4, 7)]) == [(1, 3), (2, 7), (4, 3), (5, 0)]
assert highest_profile([(1, 3, 2), (3, 6, 2)]) == [(1, 2), (6, 0)]
```

# Variations
- **Both ends included**: use (end + 1, -1) for whole numbers, or process starts before ends at ties.
- **Covered length**: before each event, add the gap since the last one if something is active.
- **Which object is on top**: keep the active objects in a heap and discard ended ones when they reach the top.
- **Answer queries on the way**: add queries as events of a third kind, in the right order at ties.
- **Area covered by rectangles**: sweep over x and keep the covered length in y with a segment tree.

# Mistakes
- Leaving the order at ties to chance. It decides whether touching counts as overlap.
- Reading the state after each event instead of after all events at the same position, when a profile is needed.
- Removing an ended object from the middle of a heap, which costs O(n).
- Forgetting to update the last position when nothing is active.

# Edge cases
- No objects
- Identical objects, or objects of length zero
- One object that covers all others
- One object ends exactly where another starts

# Fails when
- Objects arrive online and answers are needed immediately. Use a tree structure.
- You must select objects, not measure them. Use greedy or DP over sorted ends.
- Positions are few and small. A difference array is shorter and needs no sorting.
