---
id: monotonic-stack
title: Monotonic stack
group: Scan a sequence
when: Each item needs its nearest larger or smaller neighbour, or the widest stretch in which it is the extreme value.
concepts: [monotonic-stack, stacks]
tier: interview
time: O(n)
space: O(n)
---
# Signals
- "Next greater", "previous smaller", "how long until something larger"
- Bars, walls, prices or heights where a taller item blocks a shorter one
- A sum or maximum over all contiguous pieces of the piece's minimum or maximum
- Build the smallest or largest sequence by deleting items without reordering
- n around 100,000, and the direct method rescans the same neighbours

# Reasoning
Scanning forward from every item repeats work. Instead, keep the items whose question is still open. If a newer item were larger than an older one, it would have answered it, so the open items are always in sorted order. A newcomer can only answer a run of items at the top. Each item is pushed once and popped at most once, so the total is linear.

# Invariant
The stack holds exactly the items not yet answered, and their values are in monotonic order from bottom to top.

# Python
```python
def nearest_smaller(nums):
    """Indexes of the nearest strictly smaller item on each side."""
    n = len(nums)
    left, right = [-1] * n, [n] * n
    stack = []                            # values non-decreasing
    for i, x in enumerate(nums):
        while stack and nums[stack[-1]] > x:
            right[stack.pop()] = i        # x answers the popped item
        if stack:                         # top is <= x
            j = stack[-1]
            left[i] = left[j] if nums[j] == x else j
        stack.append(i)
    return left, right

def largest_rectangle(heights):
    left, right = nearest_smaller(heights)
    return max((h * (r - l - 1)
                for h, l, r in zip(heights, left, right)), default=0)
```

# Java
```java
static int[][] nearestSmaller(int[] nums) {
    int n = nums.length;
    int[] left = new int[n], right = new int[n];
    Arrays.fill(left, -1);
    Arrays.fill(right, n);
    Deque<Integer> stack = new ArrayDeque<>();
    for (int i = 0; i < n; i++) {
        while (!stack.isEmpty() && nums[stack.peek()] > nums[i])
            right[stack.pop()] = i;
        if (!stack.isEmpty()) {
            int j = stack.peek();
            left[i] = nums[j] == nums[i] ? left[j] : j;
        }
        stack.push(i);
    }
    return new int[][] {left, right};
}

static long largestRectangle(int[] heights) {
    int[][] sides = nearestSmaller(heights);
    long best = 0;
    for (int i = 0; i < heights.length; i++)
        best = Math.max(best,
            (long) heights[i] * (sides[1][i] - sides[0][i] - 1));
    return best;
}
```

# C++
```cpp
pair<vector<int>, vector<int>>
nearestSmaller(const vector<int>& nums) {
    int n = nums.size();
    vector<int> left(n, -1), right(n, n), st;
    for (int i = 0; i < n; i++) {
        while (!st.empty() && nums[st.back()] > nums[i]) {
            right[st.back()] = i;
            st.pop_back();
        }
        if (!st.empty()) {
            int j = st.back();
            left[i] = nums[j] == nums[i] ? left[j] : j;
        }
        st.push_back(i);
    }
    return {left, right};
}

long long largestRectangle(const vector<int>& heights) {
    auto [left, right] = nearestSmaller(heights);
    long long best = 0;
    for (int i = 0; i < (int)heights.size(); i++)
        best = max(best, 1LL * heights[i] * (right[i] - left[i] - 1));
    return best;
}
```

# Check
```python
assert nearest_smaller([2, 1, 5, 6, 2, 3]) == ([-1, -1, 1, 2, 1, 4], [1, 6, 4, 4, 6, 6])
assert nearest_smaller([4, 4]) == ([-1, -1], [2, 2])
assert largest_rectangle([2, 1, 5, 6, 2, 3]) == 10
assert largest_rectangle([]) == 0
assert largest_rectangle([3, 3, 3]) == 9
```

# Variations
- **Nearest larger**: flip the comparison, so the stack decreases.
- **Circular array**: run the loop over `2 * n` positions with `i % n`, and push only in the first round.
- **Sum of minimums over all pieces**: an item is the minimum of `(i - left) * (right - i)` pieces. Use strict on one side and non-strict on the other so ties count once.
- **Smallest number after deleting k digits**: pop a larger digit while deletions remain. The stack itself is the answer.
- **Flush at the end**: append a sentinel smaller than everything, so nothing stays on the stack.

# Mistakes
- Using strict comparison on both sides when counting pieces. Pieces with equal minimums are counted twice.
- Forgetting the items left on the stack at the end. They need a default answer.
- Storing values when the answer is a distance or a width.
- Testing the top before checking that the stack is not empty.

# Edge cases
- Empty input
- Strictly rising or strictly falling input: the stack is one item high or n items high
- All values equal
- The largest or smallest value at either end

# Fails when
- The answer is not decided by the nearest blocker, such as "first item at least 5 larger". Keep the waiting items in a heap.
- You need the k-th larger item, not the next one. Use a sorted structure or a Fenwick tree.
- Items also expire by age. That is a monotonic queue.
