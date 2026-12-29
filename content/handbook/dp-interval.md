---
id: dp-interval
title: Interval DP
group: Optimal substructure
when: Neighbours are merged, split or removed, and the total depends on the order in which that happens.
concepts: [dp-interval, dp-strings]
tier: interview
time: O(n³) with a split, O(n²) at the ends
space: O(n²)
---
# Signals
- "Merge neighbouring ...", "cut at these marks", "remove one, the rest closes up"
- Brackets, polygons cut into triangles, order of matrix products
- Two players take from the ends of a row
- n is at most a few hundred

# Reasoning
Every intermediate state covers a contiguous range. Pick one decision that splits the range into two parts that no longer influence each other. For cuts and merges it is the outermost one. If a removal makes neighbours touch, choose the item that is removed **last**: until then it separates both sides, and at that moment its neighbours are the borders of the range.

# Invariant
When a range is computed, all shorter ranges inside it are already final.

# Python
```python
from itertools import accumulate


def merge_cost(piles):
    """Merge neighbours into one; each merge costs its total."""
    n = len(piles)
    total = list(accumulate(piles, initial=0))
    best = [[0] * (n + 1) for _ in range(n + 1)]   # half-open [i, j)
    for size in range(2, n + 1):                   # short before long
        for i in range(n - size + 1):
            j = i + size
            best[i][j] = total[j] - total[i] + min(
                best[i][cut] + best[cut][j]
                for cut in range(i + 1, j))
    return best[0][n]


def removal_gain(values):
    """Removing x earns left * x * right; the gap closes."""
    f = [1, *values, 1]
    n = len(f)
    best = [[0] * n for _ in range(n)]             # borders l, r stay
    for l in reversed(range(n - 2)):
        for r in range(l + 2, n):
            best[l][r] = max(
                best[l][last] + f[l] * f[last] * f[r] + best[last][r]
                for last in range(l + 1, r))
    return best[0][n - 1]
```

# Java
```java
static long mergeCost(int[] piles) {
    int n = piles.length;
    long[] total = new long[n + 1];
    for (int i = 0; i < n; i++) total[i + 1] = total[i] + piles[i];
    long[][] best = new long[n + 1][n + 1];
    for (int size = 2; size <= n; size++)
        for (int i = 0; i + size <= n; i++) {
            int j = i + size;
            long cheapest = Long.MAX_VALUE;
            for (int cut = i + 1; cut < j; cut++)
                cheapest = Math.min(cheapest,
                        best[i][cut] + best[cut][j]);
            best[i][j] = cheapest + total[j] - total[i];
        }
    return best[0][n];
}

static long removalGain(int[] values) {
    int n = values.length + 2;
    long[] f = new long[n];
    f[0] = f[n - 1] = 1;
    for (int i = 0; i < values.length; i++) f[i + 1] = values[i];
    long[][] best = new long[n][n];
    for (int l = n - 3; l >= 0; l--)
        for (int r = l + 2; r < n; r++)
            for (int last = l + 1; last < r; last++)
                best[l][r] = Math.max(best[l][r],
                        f[l] * f[last] * f[r]
                        + best[l][last] + best[last][r]);
    return best[0][n - 1];
}
```

# C++
```cpp
long long mergeCost(const vector<int>& piles) {
    int n = piles.size();
    vector<long long> total(n + 1, 0);
    for (int i = 0; i < n; i++) total[i + 1] = total[i] + piles[i];
    vector<vector<long long>> best(n + 1, vector<long long>(n + 1, 0));
    for (int size = 2; size <= n; size++)
        for (int i = 0; i + size <= n; i++) {
            int j = i + size;
            long long cheapest = LLONG_MAX;
            for (int cut = i + 1; cut < j; cut++)
                cheapest = min(cheapest, best[i][cut] + best[cut][j]);
            best[i][j] = cheapest + total[j] - total[i];
        }
    return best[0][n];
}

long long removalGain(const vector<int>& values) {
    vector<long long> f{1};
    f.insert(f.end(), values.begin(), values.end());
    f.push_back(1);
    int n = f.size();
    vector<vector<long long>> best(n, vector<long long>(n, 0));
    for (int l = n - 3; l >= 0; l--)
        for (int r = l + 2; r < n; r++)
            for (int last = l + 1; last < r; last++)
                best[l][r] = max(best[l][r],
                    f[l] * f[last] * f[r]
                    + best[l][last] + best[last][r]);
    return best[0][n - 1];
}
```

# Check
```python
assert merge_cost([6, 4, 4, 6]) == 40
assert merge_cost([1, 2, 3]) == 9
assert merge_cost([5]) == 0
assert merge_cost([]) == 0
assert removal_gain([2, 1, 2]) == 10
assert removal_gain([1, 5]) == 10
assert removal_gain([]) == 0
```

# Variations
- **Cuts at given marks**: the marks including both ends are the borders, and each cut costs the length of the range.
- **Polygon into triangles, matrix products**: same shape, with the product of three border values as the cost.
- **Take from the ends**: `lead(i, j) = max(a[i] − lead(i+1, j), a[j] − lead(i, j−1))`, O(n²).
- **Palindromes by removal**: equal ends give 2 + inside, otherwise drop one end.
- **Circle**: double the row and look at all ranges of length n.
- **Faster splits**: for sums of non-negative weights, the best cut lies between the cuts of the two ranges shorter by one. That gives O(n²).

# Mistakes
- Fixing the first removal although the parts touch afterwards.
- Allowing a split at the border, so that a range depends on itself.
- Looping over the left end upwards, so that longer ranges read empty cells.
- Mixing closed and half-open ranges in one recurrence.

# Edge cases
- No items, one item, two items
- All values equal
- Zeros in products
- Ranges with nothing between the borders

# Fails when
- n is in the thousands. O(n³) is then too slow.
- Any two items may be merged, not only neighbours. A heap solves that.
- The parts still influence each other after the split. Look for another decision or a larger state.
