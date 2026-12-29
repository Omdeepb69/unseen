---
id: dp-knapsack
title: Knapsack
group: Optimal substructure
when: Items are taken or left, and a total such as weight or sum is limited or must be hit exactly, with a small bound.
concepts: [dp-knapsack, dp-space]
tier: interview
time: O(items · capacity)
space: O(capacity)
---
# Signals
- Choose items with a limit on the total weight, cost or time
- "Can some of them add up to exactly ...", "split into two equal groups"
- Plus or minus in front of every number, with a target
- The capacity or the sum is at most about 100,000, while n rules out 2ⁿ

# Reasoning
After deciding on some items, the rest depends only on how much capacity is left, not on which items were taken. So there are items × capacity states instead of 2ⁿ selections. The last decision is about one item: leave it, or take it and look at the smaller capacity.

# Invariant
After an item has been processed, `best[c]` is exact for capacity c, using only the items processed so far.

# Python
```python
def knapsack_once(items, capacity):
    """Each (weight, value) at most once: capacities downwards."""
    best = [0] * (capacity + 1)
    for w, v in items:
        for c in range(capacity, w - 1, -1):
            best[c] = max(best[c], best[c - w] + v)
    return best[capacity]


def knapsack_unlimited(items, capacity):
    """Any number of copies: capacities upwards."""
    best = [0] * (capacity + 1)
    for w, v in items:
        for c in range(w, capacity + 1):
            best[c] = max(best[c], best[c - w] + v)
    return best[capacity]


def reachable_sums(weights):
    """Bit s is set if some of the weights add up to s."""
    sums = 1
    for w in weights:
        sums |= sums << w
    return sums
```

# Java
```java
static int knapsackOnce(int[] w, int[] v, int capacity) {
    int[] best = new int[capacity + 1];
    for (int i = 0; i < w.length; i++)
        for (int c = capacity; c >= w[i]; c--)
            best[c] = Math.max(best[c], best[c - w[i]] + v[i]);
    return best[capacity];
}

static int knapsackUnlimited(int[] w, int[] v, int capacity) {
    int[] best = new int[capacity + 1];
    for (int i = 0; i < w.length; i++)
        for (int c = w[i]; c <= capacity; c++)
            best[c] = Math.max(best[c], best[c - w[i]] + v[i]);
    return best[capacity];
}

static boolean canReach(int[] weights, int target) {
    boolean[] reach = new boolean[target + 1];
    reach[0] = true;
    for (int w : weights)
        for (int s = target; s >= w; s--)
            reach[s] |= reach[s - w];
    return reach[target];
}
```

# C++
```cpp
int knapsackOnce(const vector<pair<int, int>>& items, int capacity) {
    vector<int> best(capacity + 1, 0);
    for (auto [w, v] : items)
        for (int c = capacity; c >= w; c--)
            best[c] = max(best[c], best[c - w] + v);
    return best[capacity];
}

int knapsackUnlimited(const vector<pair<int, int>>& items, int capacity) {
    vector<int> best(capacity + 1, 0);
    for (auto [w, v] : items)
        for (int c = w; c <= capacity; c++)
            best[c] = max(best[c], best[c - w] + v);
    return best[capacity];
}

// MAX_SUM must be a compile-time constant
template <size_t MAX_SUM>
bitset<MAX_SUM + 1> reachableSums(const vector<int>& weights) {
    bitset<MAX_SUM + 1> sums;
    sums[0] = 1;
    for (int w : weights) sums |= sums << w;
    return sums;
}
```

# Check
```python
assert knapsack_once([(6, 30), (5, 20), (5, 20)], 10) == 40
assert knapsack_once([(2, 5)], 6) == 5
assert knapsack_unlimited([(2, 5)], 6) == 15
assert knapsack_once([], 7) == 0
assert reachable_sums([3, 5]) == 0b100101001
assert not reachable_sums([3, 5]) >> 6 & 1
```

# Variations
- **Exact total**: start with 0 at capacity 0 and minus infinity (or infinity for a minimum) elsewhere.
- **Number of selections**: start with 1 at 0 and add instead of taking the maximum.
- **Combinations or orders** with unlimited supply: items outside counts combinations, amounts outside counts orders.
- **Limited copies**: split a count into bundles 1, 2, 4, ... and the remainder, then treat each bundle as one item.
- **Two limits**: a table with two capacities, both downwards.
- **Plus or minus with a target**: the plus group must add up to (total + target) / 2.
- **Huge capacity, small values**: store the least weight for each total value.

# Mistakes
- The wrong direction: upwards uses an item repeatedly, downwards uses it once.
- Bundles 1, 2, 4, 8 without a cut at the end. They allow more copies than exist.
- Forgetting the parity check when a total is halved.
- Loading by value per weight. This works only if items can be divided.

# Edge cases
- Capacity 0
- An item heavier than the capacity
- Items with weight 0: with a downward loop they count once, as intended
- An odd total when splitting into halves

# Fails when
- The capacity is around 10⁹. The table grows with the value of the capacity, not with its number of digits.
- There are at most about 40 items with huge weights. Split them into two halves and combine the sums.
- Items may be cut into pieces. Then sorting by value per weight is optimal.
