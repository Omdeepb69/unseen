---
id: prefix-sums
title: Prefix sums
group: Range queries
when: Many sums over ranges of data that does not change, or stretches with an exact sum and possibly negative numbers.
concepts: [prefix-sums, frequency]
tier: core
time: O(n) to build, O(1) per range
space: O(n)
---
# Signals
- "Sum / count / XOR of items l to r", asked many times
- "Number of subarrays with sum k", "longest subarray with sum k"
- "Divisible by k", "as many a's as b's"
- Sums over rectangles in a fixed grid

# Reasoning
Every stretch is a long beginning with a shorter beginning removed. There are about n² stretches but only n + 1 beginnings. Compute those once, and a range is one subtraction. Looking for a stretch with a given sum becomes looking for an earlier beginning with a given value, which is a dictionary lookup.

# Invariant
`total[i]` is the sum of the first i items, with `total[0] = 0`. So `sum(nums[lo:hi]) == total[hi] - total[lo]`.

# Python
```python
from collections import defaultdict
from itertools import accumulate

def build(nums):
    return list(accumulate(nums, initial=0))

def range_sum(total, lo, hi):        # items lo .. hi-1
    return total[hi] - total[lo]

def count_with_sum(nums, k):
    seen = defaultdict(int)
    seen[0] = 1                      # the empty beginning
    total = count = 0
    for x in nums:
        total += x
        count += seen[total - k]     # starts that fit
        seen[total] += 1
    return count

def build2d(grid):
    S = [[0] * (len(grid[0]) + 1)]
    for row in grid:
        runs = accumulate(row, initial=0)
        S.append([a + b for a, b in zip(S[-1], runs)])
    return S

def block(S, r1, c1, r2, c2):        # r2, c2 exclusive
    return S[r2][c2] - S[r1][c2] - S[r2][c1] + S[r1][c1]
```

# Java
```java
static long[] build(int[] nums) {
    long[] total = new long[nums.length + 1];
    for (int i = 0; i < nums.length; i++)
        total[i + 1] = total[i] + nums[i];
    return total;
}

static long rangeSum(long[] total, int lo, int hi) {
    return total[hi] - total[lo];
}

static long countWithSum(int[] nums, long k) {
    Map<Long, Integer> seen = new HashMap<>();
    seen.put(0L, 1);
    long total = 0, count = 0;
    for (int x : nums) {
        total += x;
        count += seen.getOrDefault(total - k, 0);
        seen.merge(total, 1, Integer::sum);
    }
    return count;
}

static long[][] build2d(int[][] g) {
    int h = g.length, w = g[0].length;
    long[][] S = new long[h + 1][w + 1];
    for (int r = 0; r < h; r++)
        for (int c = 0; c < w; c++)
            S[r + 1][c + 1] = g[r][c]
                + S[r][c + 1] + S[r + 1][c] - S[r][c];
    return S;
}

static long block(long[][] S, int r1, int c1, int r2, int c2) {
    return S[r2][c2] - S[r1][c2] - S[r2][c1] + S[r1][c1];
}
```

# C++
```cpp
vector<long long> build(const vector<int>& nums) {
    vector<long long> total(nums.size() + 1, 0);
    for (size_t i = 0; i < nums.size(); i++)
        total[i + 1] = total[i] + nums[i];
    return total;
}

long long countWithSum(const vector<int>& nums, long long k) {
    unordered_map<long long, int> seen{{0, 1}};
    long long total = 0, count = 0;
    for (int x : nums) {
        total += x;
        auto it = seen.find(total - k);
        if (it != seen.end()) count += it->second;
        seen[total]++;
    }
    return count;
}

vector<vector<long long>> build2d(const vector<vector<int>>& g) {
    int h = g.size(), w = g[0].size();
    vector<vector<long long>> S(h + 1, vector<long long>(w + 1, 0));
    for (int r = 0; r < h; r++)
        for (int c = 0; c < w; c++)
            S[r + 1][c + 1] = g[r][c]
                + S[r][c + 1] + S[r + 1][c] - S[r][c];
    return S;
}

long long block(const vector<vector<long long>>& S,
                int r1, int c1, int r2, int c2) {
    return S[r2][c2] - S[r1][c2] - S[r2][c1] + S[r1][c1];
}
```

# Check
```python
t = build([4, 0, 7, 2, 5, 1])
assert range_sum(t, 1, 5) == 14
assert range_sum(t, 0, 6) == 19
assert range_sum(t, 2, 2) == 0
assert count_with_sum([1, -1, 1, 1], 1) == 5
assert count_with_sum([0, 0], 0) == 3
assert count_with_sum([], 0) == 0
S = build2d([[1, 2, 3], [4, 5, 6]])
assert block(S, 0, 1, 2, 3) == 16
```

# Variations
- **Longest with sum k**: store the first index of each total. Do not overwrite it.
- **Shortest with sum k**: store the latest index.
- **Divisible by k**: count totals by their remainder.
- **Equal numbers of two kinds**: count them as +1 and −1, and look for sum 0.
- **XOR**: `total[hi] ^ total[lo]`.
- **All except me**: a pass from the left and one from the right, also for products.

# Mistakes
- Leaving out the leading 0, or `seen[0] = 1`. Stretches from the first item go missing.
- Adding the current total to the dictionary before looking up.
- Mixing inclusive and exclusive ends. Keep to half-open ranges.
- Using 32-bit integers in Java or C++.

# Edge cases
- Empty input, empty range
- k = 0
- Negative numbers and zeros
- The whole input is the answer

# Fails when
- Items change between questions. Use a Fenwick or segment tree.
- The operation cannot be undone, such as max or min. Use a sparse table or segment tree.
- The sum should lie in a range, not equal a value. Order is needed: sorted structure or divide and conquer.
