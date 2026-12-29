---
id: difference-array
title: Difference array
group: Range queries
when: Many updates each add a constant to a whole range, and values are read only after the last update.
concepts: [difference-arrays, prefix-sums]
tier: interview
time: O(1) per update, O(n) to read everything
space: O(n)
---
# Signals
- "Add v to all positions from l to r", many times, then "print the array"
- Bookings, shifts, passengers between stops, layers of paint
- "How many ranges cover each point", "the most at one moment"
- Wide ranges make the direct update O(n · q)

# Reasoning
Adding a constant to a range does not change the differences between neighbours inside it. Only two differences change: the step into the range and the step out of it. Record these two, and rebuild all values with one running sum at the end.

# Invariant
`diff[i]` is the value at i minus the value at i − 1. The running sum of `diff` up to i is the value at i.

# Python
```python
from itertools import accumulate

def apply_updates(n, updates):       # (lo, hi, v): lo .. hi-1
    diff = [0] * (n + 1)
    for lo, hi, v in updates:
        diff[lo] += v                # step up
        diff[hi] -= v                # first index not covered
    diff.pop()
    return list(accumulate(diff))

def add_blocks(h, w, updates):       # (r1, c1, r2, c2, v)
    d = [[0] * (w + 1) for _ in range(h + 1)]
    for r1, c1, r2, c2, v in updates:
        d[r1][c1] += v
        d[r1][c2] -= v
        d[r2][c1] -= v
        d[r2][c2] += v
    out, above = [], [0] * w
    for r in range(h):
        row = accumulate(d[r][:w])
        above = [a + b for a, b in zip(above, row)]
        out.append(above)
    return out
```

# Java
```java
static long[] applyUpdates(int n, int[][] updates) {
    long[] diff = new long[n + 1];
    for (int[] u : updates) {         // lo, hi (exclusive), v
        diff[u[0]] += u[2];
        diff[u[1]] -= u[2];
    }
    long[] out = new long[n];
    long level = 0;
    for (int i = 0; i < n; i++) {
        level += diff[i];
        out[i] = level;
    }
    return out;
}
```

# C++
```cpp
vector<long long> applyUpdates(
        int n, const vector<array<int, 3>>& updates) {
    vector<long long> diff(n + 1, 0);
    for (auto& u : updates) {         // lo, hi (exclusive), v
        diff[u[0]] += u[2];
        diff[u[1]] -= u[2];
    }
    diff.pop_back();
    partial_sum(diff.begin(), diff.end(), diff.begin());
    return diff;
}
```

# Check
```python
assert apply_updates(6, [(1, 4, 2), (2, 6, 1)]) == [0, 2, 3, 3, 1, 1]
assert apply_updates(3, []) == [0, 0, 0]
assert apply_updates(2, [(0, 2, 5)]) == [5, 5]
blocks = [(0, 0, 2, 2, 1), (1, 1, 2, 3, 4)]
assert add_blocks(2, 3, blocks) == [[1, 1, 0], [1, 5, 4]]
```

# Variations
- **Inclusive ends**: subtract at `hi + 1`.
- **Largest overlap**: the maximum of the running sum.
- **Huge coordinates**: keep the changes in a dictionary, visit the keys in sorted order.
- **Grid**: four corner changes per rectangle, then running sums in both directions.
- **Starting values given**: add them to the running sum at the end.

# Mistakes
- Subtracting at the last covered index instead of the one after it.
- Forgetting the extra entry for ranges that reach the end.
- Reading `diff` as if it were the values.
- Mixing positions that count from 1 with a list that counts from 0.

# Edge cases
- No updates
- An update for one position
- An update for everything
- Negative amounts

# Fails when
- Values are read between updates. Use a Fenwick tree over the differences.
- Updates overwrite instead of add. Use a segment tree with lazy updates.
- You need the maximum of a range after each update.
