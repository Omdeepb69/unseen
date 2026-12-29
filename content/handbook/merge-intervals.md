---
id: merge-intervals
title: Merge intervals
group: Order and choose
when: Ranges with a start and an end overlap, and you must join, insert, intersect or count them.
concepts: [intervals, sort-patterns]
tier: interview
time: O(n log n)
space: O(n)
---
# Signals
- Pairs `[start, end]`: meetings, bookings, segments, closed roads
- "Merge", "free time", "total length covered", "insert a new range"
- "How many rooms", "the most at the same time"
- "Remove as few as possible so that none overlap"

# Reasoning
In any order, each interval may touch each other one. Sorted by start, a new interval cannot begin before those already seen. So it either reaches into the last open block or begins after it, and in that case the block is finished for good. One comparison per interval is enough.

# Invariant
The output blocks are sorted, separate, and cover exactly the intervals read so far. Only the last block can still grow.

# Python
```python
def merge(intervals):
    out = []
    for a, b in sorted(intervals):
        if out and a <= out[-1][1]:            # touches: join
            out[-1][1] = max(out[-1][1], b)
        else:
            out.append([a, b])
    return out

def insert(blocks, new):                       # sorted, separate
    s, e = new
    left = [t for t in blocks if t[1] < s]
    right = [t for t in blocks if t[0] > e]
    middle = blocks[len(left):len(blocks) - len(right)]
    if middle:
        s, e = min(s, middle[0][0]), max(e, middle[-1][1])
    return left + [[s, e]] + right

def intersect(xs, ys):                         # both sorted
    out, i, j = [], 0, 0
    while i < len(xs) and j < len(ys):
        lo = max(xs[i][0], ys[j][0])
        hi = min(xs[i][1], ys[j][1])
        if lo <= hi:
            out.append([lo, hi])
        if xs[i][1] < ys[j][1]:
            i += 1
        else:
            j += 1
    return out

def most_at_once(intervals):                   # half-open
    starts = sorted(a for a, b in intervals)
    ends = sorted(b for a, b in intervals)
    done = most = 0
    for begun, a in enumerate(starts, 1):
        while ends[done] <= a:
            done += 1
        most = max(most, begun - done)
    return most

def most_separate(intervals):                  # half-open
    kept, free = 0, float("-inf")
    for a, b in sorted(intervals, key=lambda t: t[1]):
        if a >= free:
            kept, free = kept + 1, b
    return kept
```

# Java
```java
static int[][] merge(int[][] intervals) {
    int[][] s = intervals.clone();
    Arrays.sort(s, (x, y) -> Integer.compare(x[0], y[0]));
    List<int[]> out = new ArrayList<>();
    for (int[] t : s) {
        int[] last = out.isEmpty() ? null : out.get(out.size() - 1);
        if (last != null && t[0] <= last[1])
            last[1] = Math.max(last[1], t[1]);
        else
            out.add(new int[] {t[0], t[1]});
    }
    return out.toArray(new int[0][]);
}

static int mostAtOnce(int[][] intervals) {
    int n = intervals.length;
    int[] starts = new int[n], ends = new int[n];
    for (int i = 0; i < n; i++) {
        starts[i] = intervals[i][0];
        ends[i] = intervals[i][1];
    }
    Arrays.sort(starts);
    Arrays.sort(ends);
    int done = 0, most = 0;
    for (int i = 0; i < n; i++) {
        while (ends[done] <= starts[i]) done++;
        most = Math.max(most, i + 1 - done);
    }
    return most;
}
```

# C++
```cpp
vector<array<int, 2>> mergeAll(vector<array<int, 2>> s) {
    sort(s.begin(), s.end());
    vector<array<int, 2>> out;
    for (auto& t : s) {
        if (!out.empty() && t[0] <= out.back()[1])
            out.back()[1] = max(out.back()[1], t[1]);
        else
            out.push_back(t);
    }
    return out;
}

int mostAtOnce(const vector<array<int, 2>>& s) {
    vector<int> starts, ends;
    for (auto& t : s) {
        starts.push_back(t[0]);
        ends.push_back(t[1]);
    }
    sort(starts.begin(), starts.end());
    sort(ends.begin(), ends.end());
    int done = 0, most = 0;
    for (int i = 0; i < (int)starts.size(); i++) {
        while (ends[done] <= starts[i]) done++;
        most = max(most, i + 1 - done);
    }
    return most;
}
```

# Check
```python
assert merge([[8, 10], [1, 4], [3, 6]]) == [[1, 6], [8, 10]]
assert merge([[1, 10], [2, 3]]) == [[1, 10]]
assert merge([]) == []
assert insert([[1, 2], [4, 6], [9, 12]], [5, 9]) == [[1, 2], [4, 12]]
assert insert([[1, 2]], [5, 6]) == [[1, 2], [5, 6]]
assert intersect([[1, 5], [8, 12]], [[3, 9]]) == [[3, 5], [8, 9]]
assert most_at_once([[1, 5], [2, 6], [5, 7]]) == 2
assert most_separate([[1, 9], [1, 2], [3, 4]]) == 2
```

# Variations
- **Total length**: add up `b - a` over the merged blocks.
- **Gaps**: from each block's end to the next block's start.
- **Fewest removals**: n minus the most separate intervals.
- **Fewest points that hit all**: sort by end, place a point at an end when the interval is not hit yet.
- **Assign rooms**: a heap of end times. Reuse the room that is free first.

# Mistakes
- Leaving out `max` when joining. A contained interval shortens the block.
- Not deciding whether touching counts: `<` or `<=`.
- Sorting by start when the goal is to keep as many as possible. That needs the end.
- Changing the caller's inner lists.

# Edge cases
- Empty list, one interval
- Identical intervals
- One interval contains all others
- Intervals that share one point, or have length 0

# Fails when
- Intervals carry weights and you want the best total. That is DP with binary search.
- Intervals change while you answer. Use a balanced tree or a segment tree.
- Coordinates are small and you need counts at every point. A difference array is shorter.
