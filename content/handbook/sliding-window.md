---
id: sliding-window
title: Sliding window
group: Scan a sequence
when: You need the longest, shortest or count of contiguous pieces, and growing a piece pushes its condition one way only.
concepts: [sliding-window, two-pointers]
tier: core
time: O(n)
space: O(1) to O(alphabet)
---
# Signals
- "Longest / shortest / number of substrings or subarrays such that ..."
- "At most k", "at least k", "no repeats", "sum below" with non-negative numbers
- A fixed length k is given and every block of that length matters
- n up to 100,000 rules out checking all n² pieces

# Reasoning
Every contiguous piece is a pair (left, right). There are about n² pairs. If a piece that breaks the rule can never be repaired by growing it, then once a left end fails it fails for every later right end too. Each end moves forward only, so n² pairs collapse to 2n moves.

# Invariant
After the repair loop, `left` is the smallest start for which `left..right` satisfies the rule.

# Python
```python
from collections import defaultdict

def longest_with_k_distinct(items, k):
    count = defaultdict(int)
    left = best = 0
    for right, x in enumerate(items):
        count[x] += 1                    # 1. let the new item in
        while len(count) > k:            # 2. repair until legal
            y = items[left]
            count[y] -= 1
            if count[y] == 0:
                del count[y]             # keep len(count) honest
            left += 1
        best = max(best, right - left + 1)   # 3. record
    return best
```

# Java
```java
static int longestWithKDistinct(int[] items, int k) {
    Map<Integer, Integer> count = new HashMap<>();
    int left = 0, best = 0;
    for (int right = 0; right < items.length; right++) {
        count.merge(items[right], 1, Integer::sum);
        while (count.size() > k) {
            int y = items[left++];
            if (count.merge(y, -1, Integer::sum) == 0) count.remove(y);
        }
        best = Math.max(best, right - left + 1);
    }
    return best;
}
```

# C++
```cpp
int longestWithKDistinct(const vector<int>& items, int k) {
    unordered_map<int, int> count;
    int left = 0, best = 0;
    for (int right = 0; right < (int)items.size(); right++) {
        count[items[right]]++;
        while ((int)count.size() > k) {
            int y = items[left++];
            if (--count[y] == 0) count.erase(y);
        }
        best = max(best, right - left + 1);
    }
    return best;
}
```

# Check
```python
assert longest_with_k_distinct([1, 2, 1, 3, 4], 2) == 3
assert longest_with_k_distinct([], 2) == 0
assert longest_with_k_distinct([5, 5, 5], 1) == 3
assert longest_with_k_distinct([1, 2, 3], 0) == 0
```

# Variations
- **Fixed width k**: add `x[right]`, remove `x[right - k]`. No repair loop.
- **Shortest legal**: record inside the while loop, before each shrink.
- **Exactly k** = at most k − at most (k − 1). Run the window twice.
- **Count pieces**: add `right - left + 1`, the number of legal pieces ending at `right`.
- **Needs max or min of the window**: add a monotonic deque.

# Mistakes
- Using `if` instead of `while` for the repair. One removal may not be enough.
- Letting `left` jump backwards when using a last-seen dictionary.
- Leaving zero counts in the dictionary, so `len(count)` lies.
- Recording before repairing, for "longest".

# Edge cases
- Empty input
- k = 0
- The whole input is one legal window
- The window shrinks to nothing (`left == right + 1`)

# Fails when
- Values can be negative and the rule is about a sum. Use prefix sums with a dictionary.
- The rule is not one-directional, such as "average equals k" or "as many a's as b's".
- The piece need not be contiguous. That is a subsequence: think DP or greedy.
