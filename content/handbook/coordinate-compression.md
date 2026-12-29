---
id: coordinate-compression
title: Coordinate compression
group: Range queries
when: Values are huge but few, and an array indexed by value would solve the problem.
concepts: [compression, difference-arrays]
tier: contest
time: O(n log n)
space: O(n)
---
# Signals
- Coordinates or values up to 1,000,000,000 while n is at most 100,000
- The solution for small values would use a counting table, a difference array or a tree over values
- Only comparisons between values matter
- Rectangles on a gigantic board, with n of at most a few hundred

# Reasoning
An array over all possible values wastes memory on values that never occur. The order of the values that do occur is all that comparisons need. Sort the different values and replace each by its rank. Ranks run from 0 to at most n − 1, so arrays over them are small. For stretches between values, one rank stands for the whole stretch up to the next value.

# Invariant
For all values a and b in the data: a < b exactly when rank(a) < rank(b), and a = b exactly when the ranks are equal.

# Python
```python
from itertools import accumulate

def ranks(values):
    order = sorted(set(values))
    place = {v: i for i, v in enumerate(order)}
    return [place[v] for v in values], order

def covered_area(rects):
    """Area under (x1, y1, x2, y2), overlaps counted once."""
    xs = sorted({x for r in rects for x in (r[0], r[2])})
    ys = sorted({y for r in rects for y in (r[1], r[3])})
    px = {x: i for i, x in enumerate(xs)}
    py = {y: i for i, y in enumerate(ys)}
    change = [[0] * len(ys) for _ in xs]
    for x1, y1, x2, y2 in rects:          # four corners
        change[px[x1]][py[y1]] += 1
        change[px[x1]][py[y2]] -= 1
        change[px[x2]][py[y1]] -= 1
        change[px[x2]][py[y2]] += 1
    area = 0
    column = [0] * len(ys)
    for i in range(len(xs) - 1):
        column = [a + b for a, b in zip(column, change[i])]
        width = xs[i + 1] - xs[i]         # original distances
        for j, depth in enumerate(accumulate(column)):
            if depth > 0:
                area += width * (ys[j + 1] - ys[j])
    return area
```

# Java
```java
static int[] ranks(int[] values) {
    int[] order = Arrays.stream(values).sorted()
        .distinct().toArray();
    int[] result = new int[values.length];
    for (int i = 0; i < values.length; i++)
        result[i] = Arrays.binarySearch(order, values[i]);
    return result;
}

static long coveredLength(int[][] intervals) {
    int[] xs = Arrays.stream(intervals)
        .flatMapToInt(Arrays::stream).sorted()
        .distinct().toArray();
    int[] change = new int[xs.length];
    for (int[] iv : intervals) {
        change[Arrays.binarySearch(xs, iv[0])]++;
        change[Arrays.binarySearch(xs, iv[1])]--;
    }
    long total = 0;
    int depth = 0;
    for (int i = 0; i + 1 < xs.length; i++) {
        depth += change[i];
        if (depth > 0) total += (long) xs[i + 1] - xs[i];
    }
    return total;
}
```

# C++
```cpp
vector<int> ranks(const vector<int>& values) {
    vector<int> order = values;
    sort(order.begin(), order.end());
    order.erase(unique(order.begin(), order.end()), order.end());
    vector<int> result;
    for (int v : values)
        result.push_back(lower_bound(order.begin(), order.end(), v)
                         - order.begin());
    return result;
}

long long coveredLength(const vector<pair<int, int>>& intervals) {
    vector<int> xs;
    for (auto [s, e] : intervals) {
        xs.push_back(s);
        xs.push_back(e);
    }
    sort(xs.begin(), xs.end());
    xs.erase(unique(xs.begin(), xs.end()), xs.end());
    auto place = [&](int x) {
        return lower_bound(xs.begin(), xs.end(), x) - xs.begin();
    };
    vector<int> change(xs.size(), 0);
    for (auto [s, e] : intervals) {
        change[place(s)]++;
        change[place(e)]--;
    }
    long long total = 0;
    int depth = 0;
    for (size_t i = 0; i + 1 < xs.size(); i++) {
        depth += change[i];
        if (depth > 0) total += (long long)xs[i + 1] - xs[i];
    }
    return total;
}
```

# Check
```python
assert ranks([900, 5, 70000, 5]) == ([1, 0, 2, 0], [5, 900, 70000])
assert covered_area([(0, 0, 4, 3)]) == 12
assert covered_area([(0, 0, 4, 3), (2, 1, 6, 5)]) == 24
assert covered_area([(0, 0, 10**9, 10**9), (5, 5, 9, 9)]) == 10**18
assert covered_area([]) == 0
```

# Variations
- **Closed intervals of whole numbers**: put `s` and `e + 1` into the list.
- **Queries between the data values**: use `bisect` instead of a dictionary, or add the query values before sorting.
- **Counting inversions**: compress, then count smaller values with a Fenwick tree over ranks.
- **Two dimensions**: compress each axis separately. The grid has at most 2n × 2n cells.

# Mistakes
- Using rank differences as distances. Lengths and areas need the original values.
- Forgetting to remove copies, so that equal values get different ranks.
- Leaving out positions that matter, such as `e + 1` or query points.
- Calling `order.index(v)` for each value, which makes the step O(n²).

# Edge cases
- Empty input
- All values equal: one single rank
- Negative values
- Intervals that touch

# Fails when
- New values arrive later and cannot be known in advance. Use a structure that grows, such as a balanced tree.
- The task needs arithmetic on the values themselves, for example "difference at most d".
- n itself is so large that a 2n × 2n grid does not fit. Sweep over one axis instead.
