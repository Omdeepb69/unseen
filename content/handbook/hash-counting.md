---
id: hash-counting
title: Hash and count
group: Hash and count
when: An inner loop searches for an exact value, a match or a count that a set or dictionary could have remembered.
concepts: [frequency, hash-tables]
tier: core
time: O(n) on average
space: O(n)
---
# Signals
- "Find a pair with sum / difference exactly ..."
- "Is there a duplicate", "the first item that occurs once"
- "Group the items that are the same up to ..."
- "Are these two rearrangements of each other"
- Your brute force contains `in` on a list, `index` or `count` inside a loop

# Reasoning
The brute force asks the same collection again and again whether it contains one exact value. Pay once to store what has passed, and each question costs one step. The work is in choosing the key: it must be equal for everything that belongs together, and different for everything else.

# Invariant
Before item i is handled, the table describes exactly the items before i. So every pair is met once, when its later member arrives, and no item is paired with itself.

# Python
```python
from collections import Counter, defaultdict

def pair_with_sum(nums, target):
    seen = {}                        # value -> index
    for j, x in enumerate(nums):
        if target - x in seen:       # 1. ask first
            return seen[target - x], j
        seen[x] = j                  # 2. then remember
    return None

def count_pairs(nums, target):
    seen, pairs = Counter(), 0
    for x in nums:
        pairs += seen[target - x]    # one per earlier copy
        seen[x] += 1
    return pairs

def group_by(items, key):
    groups = defaultdict(list)
    for item in items:
        groups[key(item)].append(item)
    return list(groups.values())
```

# Java
```java
static int[] pairWithSum(int[] nums, int target) {
    Map<Integer, Integer> seen = new HashMap<>();
    for (int j = 0; j < nums.length; j++) {
        Integer i = seen.get(target - nums[j]);
        if (i != null) return new int[] {i, j};
        seen.put(nums[j], j);
    }
    return null;
}

static long countPairs(int[] nums, int target) {
    Map<Integer, Integer> seen = new HashMap<>();
    long pairs = 0;
    for (int x : nums) {
        pairs += seen.getOrDefault(target - x, 0);
        seen.merge(x, 1, Integer::sum);
    }
    return pairs;
}

static <T, K> List<List<T>> groupBy(List<T> items, Function<T, K> key) {
    Map<K, List<T>> groups = new HashMap<>();
    for (T item : items)
        groups.computeIfAbsent(key.apply(item), k -> new ArrayList<>())
              .add(item);
    return new ArrayList<>(groups.values());
}
```

# C++
```cpp
pair<int, int> pairWithSum(const vector<int>& nums, int target) {
    unordered_map<int, int> seen;
    for (int j = 0; j < (int)nums.size(); j++) {
        auto it = seen.find(target - nums[j]);
        if (it != seen.end()) return {it->second, j};
        seen[nums[j]] = j;
    }
    return {-1, -1};
}

long long countPairs(const vector<int>& nums, int target) {
    unordered_map<int, int> seen;
    long long pairs = 0;
    for (int x : nums) {
        auto it = seen.find(target - x);
        if (it != seen.end()) pairs += it->second;
        seen[x]++;
    }
    return pairs;
}

vector<vector<string>> groupWords(const vector<string>& words) {
    unordered_map<string, vector<string>> groups;
    for (const string& w : words) {
        string key = w;
        sort(key.begin(), key.end());
        groups[key].push_back(w);
    }
    vector<vector<string>> out;
    for (auto& g : groups) out.push_back(g.second);
    return out;
}
```

# Check
```python
assert pair_with_sum([5, 7, 5], 10) == (0, 2)
assert pair_with_sum([5, 7], 10) is None
assert pair_with_sum([], 0) is None
assert count_pairs([5, 5, 5], 10) == 3
same_letters = lambda w: "".join(sorted(w))
groups = group_by(["ab", "c", "ba"], same_letters)
assert groups == [["ab", "ba"], ["c"]]
```

# Variations
- **Difference instead of sum**: look up `x - d` and `x + d`.
- **Same letters**: `Counter(a) == Counter(b)`, or 26 counts as a tuple for a key.
- **Same pattern**: the key is the index of first appearance for each letter.
- **First unique**: count in one pass, check in a second.
- **Contiguous sums**: store running totals instead of items. See prefix sums.
- **Small whole-number keys**: a plain list of counts is faster than a dictionary.

# Mistakes
- Storing before asking, so that an item pairs with itself.
- Testing `if seen.get(x)`: index 0 and count 0 are falsy.
- Using a list or a set as a key. Use a tuple or a frozenset.
- Reading `d[x]` on a `defaultdict` creates the key. Use `in` or `get` if that matters.

# Edge cases
- Empty input
- The same value needed twice
- Zero and negative values
- Every item in a group of its own

# Fails when
- The question is about order: nearest, next larger, how many below x. Sort, or use a balanced structure.
- Memory must stay O(1). On sorted input, use two pointers.
- Keys are floats that were computed. Equal values may differ in the last digit.
