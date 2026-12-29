---
id: two-pointers
title: Two pointers
group: Scan a sequence
when: One comparison between two positions proves that every remaining pair with one of them is useless.
concepts: [two-pointers, sort-patterns]
tier: core
time: O(n), plus O(n log n) if you must sort first
space: O(1)
---
# Signals
- Sorted input and a condition on a pair or a trio
- "In place", "O(1) extra memory", "without a second list"
- Best pair where distance and value pull against each other
- Compare a sequence from both ends, or merge two sorted sequences

# Reasoning
There are about n² pairs. In sorted order the smallest item has its best chance of reaching a large sum with the largest item. If even that is too small, the smallest item is finished with all partners at once. Each comparison removes one item, not one pair, so n comparisons are enough.

# Invariant
Every pair that uses an item outside `left..right` has been measured or is proven to be no better than what was found.

# Python
```python
def pair_in_sorted(nums, target):
    left, right = 0, len(nums) - 1
    while left < right:
        total = nums[left] + nums[right]
        if total == target:
            return left, right
        if total < target:
            left += 1          # too small with its best partner
        else:
            right -= 1         # too big with its best partner
    return None

def keep_in_place(nums, keep):
    write = 0
    for x in nums:             # the reader
        if keep(x):
            nums[write] = x    # write <= read, nothing is lost
            write += 1
    del nums[write:]

def three_way(nums, pivot):
    low, i, high = 0, 0, len(nums)
    while i < high:
        if nums[i] < pivot:
            nums[low], nums[i] = nums[i], nums[low]
            low += 1
            i += 1
        elif nums[i] > pivot:
            high -= 1
            nums[i], nums[high] = nums[high], nums[i]
        else:
            i += 1
```

# Java
```java
static int[] pairInSorted(int[] nums, int target) {
    int left = 0, right = nums.length - 1;
    while (left < right) {
        long total = (long) nums[left] + nums[right];
        if (total == target) return new int[] {left, right};
        if (total < target) left++;
        else right--;
    }
    return null;
}

static int keepInPlace(int[] nums, IntPredicate keep) {
    int write = 0;
    for (int x : nums)
        if (keep.test(x)) nums[write++] = x;
    return write;                 // new length
}

static void threeWay(int[] nums, int pivot) {
    int low = 0, i = 0, high = nums.length;
    while (i < high) {
        if (nums[i] < pivot) swap(nums, low++, i++);
        else if (nums[i] > pivot) swap(nums, i, --high);
        else i++;
    }
}

static void swap(int[] a, int i, int j) {
    int t = a[i];
    a[i] = a[j];
    a[j] = t;
}
```

# C++
```cpp
pair<int, int> pairInSorted(const vector<int>& nums, long long target) {
    int left = 0, right = (int)nums.size() - 1;
    while (left < right) {
        long long total = (long long)nums[left] + nums[right];
        if (total == target) return {left, right};
        if (total < target) left++;
        else right--;
    }
    return {-1, -1};
}

template <class Keep>
void keepInPlace(vector<int>& nums, Keep keep) {
    size_t write = 0;
    for (int x : nums)
        if (keep(x)) nums[write++] = x;
    nums.resize(write);
}

void threeWay(vector<int>& nums, int pivot) {
    int low = 0, i = 0, high = nums.size();
    while (i < high) {
        if (nums[i] < pivot) swap(nums[low++], nums[i++]);
        else if (nums[i] > pivot) swap(nums[i], nums[--high]);
        else i++;
    }
}
```

# Check
```python
assert pair_in_sorted([1, 3, 4, 6, 8, 11], 10) == (2, 3)
assert pair_in_sorted([1, 2], 9) is None
assert pair_in_sorted([], 0) is None
a = [0, 4, 0, 7]
keep_in_place(a, bool)
assert a == [4, 7]
b = [2, 0, 1, 2, 0]
three_way(b, 1)
assert b == [0, 0, 1, 2, 2]
```

# Variations
- **Trio with a sum**: sort, fix one item, run a pair search on the rest. O(n²). Skip equal neighbours to avoid repeated answers.
- **Count pairs below a limit**: if the pair fits, add `right - left` and move `left`.
- **Distance × smaller value**: move the pointer at the smaller value.
- **Merge or intersect two sorted lists**: one pointer per list, advance the smaller one.
- **Palindrome check**: compare the ends and move both inwards.

# Mistakes
- Running opposite ends on unsorted data without another argument for discarding.
- Using `left <= right`, so an item is paired with itself.
- Advancing `i` after swapping an unseen item in from the back.
- Returning positions after sorting. They refer to the sorted copy.

# Edge cases
- Empty list, one item
- All items equal
- The answer uses the first and the last item
- Several valid pairs

# Fails when
- Neither move can be proven safe. Use a dictionary for exact matches.
- The answer is a contiguous stretch and depends on everything inside. That is a sliding window.
- Original order matters and cannot be carried along.
