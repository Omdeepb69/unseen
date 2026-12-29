---
id: sort-and-scan
title: Sort and scan
group: Order and choose
when: The answer does not depend on the original order, and neighbours in sorted order carry the information.
concepts: [sort-patterns, sorting]
tier: core
time: O(n log n)
space: O(n) in Python
---
# Signals
- "Closest pair of values", "smallest difference"
- Find duplicates, count distinct values, rank items
- Match two groups by size: needs and supplies
- The answer contains values or a count, not positions
- n up to about 200,000

# Reasoning
Comparing everything with everything costs n². In sorted order, most of these comparisons are settled by position: equal values stand together, the closest value is next door, and everything smaller lies in front. One pass over neighbours then replaces the inner loop.

# Invariant
When the scan reaches an item, all smaller items are behind it. One small summary, such as the last item, a count or the open block, is all the scan needs of them.

# Python
```python
from functools import cmp_to_key

def smallest_gap(nums):
    s = sorted(nums)
    return min((b - a for a, b in zip(s, s[1:])), default=None)

def ranks(nums):                     # equal values share a rank
    place = {}
    for i, x in enumerate(sorted(nums)):
        place.setdefault(x, i)
    return [place[x] for x in nums]

def match(needs, supplies):          # one supply per need
    needs, done = sorted(needs), 0
    for s in sorted(supplies):
        if done < len(needs) and s >= needs[done]:
            done += 1
    return done

def largest_number(nums):            # order from a pair rule
    def rule(a, b):
        return (b + a > a + b) - (b + a < a + b)
    text = "".join(sorted(map(str, nums), key=cmp_to_key(rule)))
    return text.lstrip("0") or "0"
```

# Java
```java
static long smallestGap(int[] nums) {
    int[] s = nums.clone();
    Arrays.sort(s);
    long best = Long.MAX_VALUE;
    for (int i = 1; i < s.length; i++)
        best = Math.min(best, (long) s[i] - s[i - 1]);
    return best;
}

static int match(int[] needs, int[] supplies) {
    int[] a = needs.clone(), b = supplies.clone();
    Arrays.sort(a);
    Arrays.sort(b);
    int done = 0;
    for (int s : b)
        if (done < a.length && s >= a[done]) done++;
    return done;
}

static String largestNumber(int[] nums) {
    String[] parts = new String[nums.length];
    for (int i = 0; i < nums.length; i++) parts[i] = "" + nums[i];
    Arrays.sort(parts, (a, b) -> (b + a).compareTo(a + b));
    String text = String.join("", parts);
    return text.startsWith("0") ? "0" : text;
}
```

# C++
```cpp
long long smallestGap(vector<int> s) {
    sort(s.begin(), s.end());
    long long best = LLONG_MAX;
    for (size_t i = 1; i < s.size(); i++)
        best = min(best, (long long)s[i] - s[i - 1]);
    return best;
}

int matchAll(vector<int> needs, vector<int> supplies) {
    sort(needs.begin(), needs.end());
    sort(supplies.begin(), supplies.end());
    size_t done = 0;
    for (int s : supplies)
        if (done < needs.size() && s >= needs[done]) done++;
    return done;
}

string largestNumber(const vector<int>& nums) {
    vector<string> parts;
    for (int x : nums) parts.push_back(to_string(x));
    auto rule = [](const string& a, const string& b) {
        return a + b > b + a;
    };
    sort(parts.begin(), parts.end(), rule);
    string text;
    for (auto& p : parts) text += p;
    return text.empty() || text[0] == '0' ? "0" : text;
}
```

# Check
```python
assert smallest_gap([53, 48, 61, 50, 40]) == 2
assert smallest_gap([5]) is None
assert ranks([6, 2, 9, 2]) == [2, 0, 3, 0]
assert match([31, 28, 35], [30, 27, 36, 29]) == 2
assert largest_number([7, 72, 71, 8]) == "877271"
assert largest_number([0, 0]) == "0"
```

# Variations
- **Keep positions**: `sorted(range(n), key=nums.__getitem__)`.
- **Two keys, one falling**: `key=lambda p: (-p.score, p.name)`.
- **Trios with a sum**: sort, fix one, two pointers.
- **Only the top k**: a heap of size k, O(n log k), or `heapq.nlargest`.
- **Small whole numbers**: counting sort, O(n + range).

# Mistakes
- Sorting when the question is about consecutive items or positions.
- Writing `nums = nums.sort()`. `sort` returns None.
- Using `reverse=True` with a tuple key when only one part should fall.
- A rule for `cmp_to_key` that returns True or False. It must return a negative number, 0 or a positive one.

# Edge cases
- Empty list, one item
- All items equal
- Negative values
- Items that cannot be compared with each other, such as None and numbers

# Fails when
- Original order is part of the question. Use a window, prefix sums or DP.
- An exact match is all you need. A set does it in O(n).
- Data keeps arriving between questions. Use a heap or a sorted structure.
