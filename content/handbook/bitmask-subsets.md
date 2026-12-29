---
id: bitmask-subsets
title: Subsets as bitmasks
group: Explore choices
when: Up to about 20 items, every subset may matter, and you want to store or compare subsets cheaply.
concepts: [bitmasks, subsets-permutations]
tier: interview
time: O(2ⁿ) for all subsets, O(3ⁿ) for subsets of subsets
space: O(2ⁿ) if one value per subset is stored
---
# Signals
- n is at most 20, sometimes 40 with a split into two halves
- "Choose some of the items", "divide into two groups", "which have been visited"
- A set must be a dictionary key, a list index or part of a state
- Many tests of the form "do these two groups overlap"

# Reasoning
Number the items from 0. A subset is then a row of n yes-or-no digits, which is one binary number. Counting from 0 to 2ⁿ − 1 visits every subset once. Because a subset is an index, results for smaller subsets can be stored in a list and reused: removing one bit always gives a smaller number, so it has already been computed.

# Invariant
When `mask` is processed in rising order, every proper subset of `mask` has already been processed, because it is a smaller number.

# Python
```python
def subset_sums(values):
    """total[mask] is the sum of the chosen values."""
    total = [0]
    for v in values:
        total += [t + v for t in total]   # with v: bit i is set
    return total

def closest_sum(values, target):
    """Meet in the middle, for up to about 40 values."""
    half = len(values) // 2
    a = sorted(subset_sums(values[:half]))
    b = sorted(subset_sums(values[half:]))
    best, j = a[0] + b[-1], len(b) - 1
    for x in a:                           # x rises, j falls
        while True:
            s = x + b[j]
            if abs(s - target) < abs(best - target):
                best = s
            if s <= target or j == 0:
                break
            j -= 1
    return best

def submasks(mask):
    sub = mask
    while sub:
        yield sub
        sub = (sub - 1) & mask
    yield 0
```

# Java
```java
static long[] subsetSums(long[] values) {
    long[] total = new long[1 << values.length];
    for (int mask = 1; mask < total.length; mask++) {
        int i = Integer.numberOfTrailingZeros(mask);
        total[mask] = total[mask & (mask - 1)] + values[i];
    }
    return total;
}

static List<Integer> submasks(int mask) {
    List<Integer> result = new ArrayList<>();
    for (int sub = mask; sub > 0; sub = (sub - 1) & mask)
        result.add(sub);
    result.add(0);
    return result;
}
```

# C++
```cpp
vector<long long> subsetSums(const vector<long long>& values) {
    vector<long long> total(1u << values.size(), 0);
    for (unsigned mask = 1; mask < total.size(); mask++) {
        int i = __builtin_ctz(mask);
        total[mask] = total[mask & (mask - 1)] + values[i];
    }
    return total;
}

vector<int> submasks(int mask) {
    vector<int> result;
    for (int sub = mask; sub > 0; sub = (sub - 1) & mask)
        result.push_back(sub);
    result.push_back(0);
    return result;
}
```

# Check
```python
assert subset_sums([3, 5, 9]) == [0, 3, 5, 8, 9, 12, 14, 17]
assert list(submasks(0b101)) == [5, 4, 1, 0]
assert closest_sum([5, 9, 20], 15) == 14
assert closest_sum([4, 7], 100) == 11
assert closest_sum([], 5) == 0
from itertools import product
for vs in product((-3, 1, 4, 6), repeat=4):
    want = min(abs(s - 7) for s in subset_sums(vs))
    assert abs(closest_sum(vs, 7) - 7) == want
```

# Variations
- **Read the members**: `while m: i = (m & -m).bit_length() - 1; m &= m - 1`.
- **Subsets of size k only**: `itertools.combinations(range(n), k)` is faster than filtering all masks.
- **State of a search**: (position, mask of collected keys) as one node of a graph.
- **DP over masks**: `best[mask]` from `best[mask without i]`, for assignments and round trips.
- **Meet in the middle**: list 2ⁿᐟ² sums for each half, sort them, and combine with two pointers.

# Mistakes
- Testing `mask & i` instead of `mask >> i & 1`.
- Missing brackets in Java and C++: `mask & 1 << i == 0` compares first.
- Shifting a 32-bit `1` by more than 30 places. Use `1L` or `1LL`.
- Forgetting the empty subset, or counting it when the task excludes it.
- Building the full list of members for each mask, which adds a factor n.

# Edge cases
- n = 0: there is one subset, the empty one
- Negative values, which make "stop when the sum is too large" wrong
- Equal items: different masks can describe equal groups

# Fails when
- n is above about 22 and all masks must be visited. Split into halves or look for another structure.
- The sums are small even though n is large. Use knapsack DP over sums.
- Most branches can be cut early. Backtracking visits fewer subsets.
