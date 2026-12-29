---
id: binary-search
title: Binary search
group: Search an ordered space
when: A yes/no question about positions switches from no to yes exactly once, and you want the switch.
concepts: [binary-search, logarithms]
tier: core
time: O(log n)
space: O(1)
---
# Signals
- Sorted input, or sorted apart from one break
- "First", "last", "how many are at most x", "where would it be inserted"
- "In O(log n)"
- Many exact or nearest-value questions on data that does not change

# Reasoning
If the answers read no, no, ..., yes, yes, then one question in the middle settles half of the positions. A no rules out everything before it, a yes everything after it. Do not think of searching for a value. Think of searching for the border, and state the question that has it.

# Invariant
Every position before `lo` answers no. Every position from `hi` on answers yes. When `lo == hi`, that is the first yes.

# Python
```python
def first_true(lo, hi, yes):         # answer in lo .. hi
    while lo < hi:
        mid = (lo + hi) // 2
        if yes(mid):
            hi = mid                 # mid may be the answer
        else:
            lo = mid + 1             # mid is ruled out
    return lo                        # hi if nothing says yes

def lower_bound(nums, x):            # bisect_left
    return first_true(0, len(nums), lambda i: nums[i] >= x)

def upper_bound(nums, x):            # bisect_right
    return first_true(0, len(nums), lambda i: nums[i] > x)

def find(nums, x):
    i = lower_bound(nums, x)
    return i if i < len(nums) and nums[i] == x else -1

def find_rotated(nums, x):           # distinct values
    lo, hi = 0, len(nums) - 1
    while lo <= hi:
        mid = (lo + hi) // 2
        if nums[mid] == x:
            return mid
        if nums[lo] <= nums[mid]:    # left part in order
            if nums[lo] <= x < nums[mid]:
                hi = mid - 1
            else:
                lo = mid + 1
        elif nums[mid] < x <= nums[hi]:
            lo = mid + 1
        else:
            hi = mid - 1
    return -1
```

# Java
```java
static int firstTrue(int lo, int hi, IntPredicate yes) {
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;   // no overflow
        if (yes.test(mid)) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}

static int lowerBound(int[] nums, int x) {
    return firstTrue(0, nums.length, i -> nums[i] >= x);
}

static int upperBound(int[] nums, int x) {
    return firstTrue(0, nums.length, i -> nums[i] > x);
}

static int find(int[] nums, int x) {
    int i = lowerBound(nums, x);
    return i < nums.length && nums[i] == x ? i : -1;
}
```

# C++
```cpp
template <class Yes>
int firstTrue(int lo, int hi, Yes yes) {
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;   // no overflow
        if (yes(mid)) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}

int lowerBound(const vector<int>& nums, int x) {
    return lower_bound(nums.begin(), nums.end(), x) - nums.begin();
}

int upperBound(const vector<int>& nums, int x) {
    return upper_bound(nums.begin(), nums.end(), x) - nums.begin();
}

int findIndex(const vector<int>& nums, int x) {
    auto yes = [&](int k) { return nums[k] >= x; };
    int i = firstTrue(0, nums.size(), yes);
    return i < (int)nums.size() && nums[i] == x ? i : -1;
}
```

# Check
```python
a = [2, 5, 5, 5, 9]
assert (lower_bound(a, 5), upper_bound(a, 5)) == (1, 4)
assert lower_bound(a, 100) == 5
assert lower_bound([], 1) == 0
assert find(a, 9) == 4 and find(a, 6) == -1
assert find_rotated([5, 8, 1, 3], 3) == 3
assert find_rotated([3, 1], 1) == 1
```

# Variations
- **Last yes** of yes, yes, no: first no minus 1.
- **Count of x**: upper bound minus lower bound.
- **Any peak**: ask "is nums[i] > nums[i + 1]" and keep the side that goes uphill.
- **Break of a rotated list**: ask "is nums[i] <= the last item".
- **By a key**: `bisect_left(items, x, key=f)`. `x` is compared with f(item).

# Mistakes
- `lo = mid` with mid rounded down: endless loop when two positions remain.
- Mixing styles, such as `while lo <= hi` with `hi = mid`.
- Starting with `hi = len(nums) - 1` when "nothing" is a possible answer.
- Not checking whether the border is inside the list and holds x.

# Edge cases
- Empty list, one item
- x below or above everything
- All items equal
- Exactly two positions left

# Fails when
- The question switches more than once, for example on unsorted data. It still returns a number.
- Access to the middle is not cheap, as in a linked list.
- There is a single search on unsorted data. A scan is cheaper than sorting.
