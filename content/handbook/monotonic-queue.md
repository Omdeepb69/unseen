---
id: monotonic-queue
title: Monotonic queue
group: Scan a sequence
when: You need the maximum or minimum of a window whose two ends only move forward.
concepts: [monotonic-queue, sliding-window]
tier: interview
time: O(n)
space: O(k)
---
# Signals
- "Maximum of every k consecutive ..."
- A sliding window whose rule depends on its largest or smallest value
- A recurrence such as `best[i] = value[i] + max(best[i-k .. i-1])`
- "Shortest stretch with sum at least k" when values may be negative
- n and k are both large, so O(n · k) is too slow

# Reasoning
A maximum cannot be undone when an item leaves. But most items never matter: if a newer item is at least as large, the older one leaves first and can never be the maximum again. Drop it on arrival of the newer one. What remains is sorted by age and by value at the same time, so the front is both the answer and the next item to expire.

# Invariant
The deque holds the indexes inside the window that have no later item at least as large. Their values decrease from front to back.

# Python
```python
from collections import deque

def window_max(nums, k):
    best = deque()                    # indexes, values decreasing
    result = []
    for i, x in enumerate(nums):
        while best and nums[best[-1]] <= x:
            best.pop()                # beaten by a newer item
        best.append(i)
        if best[0] <= i - k:
            best.popleft()            # expired
        if i >= k - 1:
            result.append(nums[best[0]])
    return result
```

# Java
```java
static int[] windowMax(int[] nums, int k) {
    if (k > nums.length) return new int[0];
    int[] result = new int[nums.length - k + 1];
    Deque<Integer> best = new ArrayDeque<>();
    for (int i = 0; i < nums.length; i++) {
        while (!best.isEmpty() && nums[best.peekLast()] <= nums[i])
            best.pollLast();
        best.addLast(i);
        if (best.peekFirst() <= i - k) best.pollFirst();
        if (i >= k - 1) result[i - k + 1] = nums[best.peekFirst()];
    }
    return result;
}
```

# C++
```cpp
vector<int> windowMax(const vector<int>& nums, int k) {
    deque<int> best;
    vector<int> result;
    for (int i = 0; i < (int)nums.size(); i++) {
        while (!best.empty() && nums[best.back()] <= nums[i])
            best.pop_back();
        best.push_back(i);
        if (best.front() <= i - k) best.pop_front();
        if (i >= k - 1) result.push_back(nums[best.front()]);
    }
    return result;
}
```

# Check
```python
assert window_max([4, 2, 6, 1, 3, 5], 3) == [6, 6, 6, 5]
assert window_max([9, 8, 7], 1) == [9, 8, 7]
assert window_max([5, 5, 5], 3) == [5]
assert window_max([1, 2], 3) == []
```

# Variations
- **Window minimum**: flip the comparison to `>=`.
- **Maximum and minimum together**: two deques that expire by the same rule, for "spread at most L".
- **DP with a sliding range**: push `best[i]` instead of the input. Expire first, read the front, then push.
- **Shortest stretch with sum at least k, negatives allowed**: a deque of prefix sums that increase. Pop from the front while the sum is large enough.
- **Maximum as a queue operation**: a queue with `push`, `pop` and `max` in O(1) amortized is the same structure.

# Mistakes
- Checking expiry with the wrong bound. The window ending at `i` starts at `i - k + 1`, so index `i - k` is out.
- Storing values only. Equal values make it impossible to tell which one expired.
- Using `list.pop(0)`, which costs O(k) each time.
- Reading the front before the newcomer was added, when the window includes the newcomer.

# Edge cases
- k = 1: the output equals the input
- k = n: a single window
- k larger than n: no window
- All values equal

# Fails when
- The window can jump or move backwards. Use a sparse table or a segment tree.
- You need the second largest or the median. Use two heaps or a sorted list.
- Items can be removed from the middle. Use a heap with lazy deletion.
