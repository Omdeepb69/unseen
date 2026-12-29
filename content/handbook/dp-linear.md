---
id: dp-linear
title: Linear DP
group: Optimal substructure
when: A best value, a count or a yes/no over a sequence, where what follows depends only on the position and a small mode.
concepts: [dp-1d, dp-transitions, dp-state]
tier: core
time: O(n · reach)
space: O(reach) to O(n)
---
# Signals
- "Most / fewest / number of ways / is it possible" over a row, a string or days
- Each step takes or leaves an item, or chooses the length of the last piece
- A rule that concerns only the last one or two items ("not two in a row", "rest after a sale")
- Greedy has a small counterexample

# Reasoning
Many pasts reach the same position. If they allow the same continuations, only the best one matters, or only their number. So define a value per position, ask what the last decision was, and express it through earlier positions. If two pasts at the same position allow different next actions, add a mode (holding or not, last item taken or not).

# Invariant
When position i is processed, the stored values are exact for all prefixes that end before i, one for each mode.

# Python
```python
def best_apart(values, gap):
    """Largest sum, skipping at least `gap` between two picks."""
    best = [0] * (len(values) + 1)       # best[i]: first i values
    for i, x in enumerate(values, 1):
        earlier = best[max(0, i - gap - 1)]
        best[i] = max(best[i - 1],       # leave value i
                      x + earlier)       # take it
    return best[-1]


def count_steps(n, strides):
    """Number of ordered ways to reach n."""
    ways = [1] + [0] * n                 # one way to do nothing
    for i in range(1, n + 1):
        ways[i] = sum(ways[i - s] for s in strides if s <= i)
    return ways[n]
```

# Java
```java
static long bestApart(int[] values, int gap) {
    long[] best = new long[values.length + 1];
    for (int i = 1; i <= values.length; i++) {
        long earlier = best[Math.max(0, i - gap - 1)];
        best[i] = Math.max(best[i - 1], values[i - 1] + earlier);
    }
    return best[values.length];
}

static long countSteps(int n, int[] strides) {
    long[] ways = new long[n + 1];
    ways[0] = 1;
    for (int i = 1; i <= n; i++)
        for (int s : strides)
            if (s <= i) ways[i] += ways[i - s];
    return ways[n];
}
```

# C++
```cpp
long long bestApart(const vector<int>& values, int gap) {
    int n = values.size();
    vector<long long> best(n + 1, 0);
    for (int i = 1; i <= n; i++) {
        long long earlier = best[max(0, i - gap - 1)];
        best[i] = max(best[i - 1], values[i - 1] + earlier);
    }
    return best[n];
}

long long countSteps(int n, const vector<int>& strides) {
    vector<long long> ways(n + 1, 0);
    ways[0] = 1;
    for (int i = 1; i <= n; i++)
        for (int s : strides)
            if (s <= i) ways[i] += ways[i - s];
    return ways[n];
}
```

# Check
```python
assert best_apart([9, 10, 9], 1) == 18
assert best_apart([5, 1, 1, 5], 1) == 10
assert best_apart([4, 3, 9, 1, 8], 2) == 12
assert best_apart([], 1) == 0
assert count_steps(5, [1, 2]) == 8
assert count_steps(0, [3]) == 1
assert count_steps(4, [3, 5]) == 0
```

# Variations
- **Best contiguous stretch**: `here = max(x, here + x)`, and the answer is the best `here` seen.
- **Largest product**: carry the largest and the smallest product, because a negative factor swaps them.
- **Modes**: one variable per mode, all updated together from yesterday's values.
- **Any earlier position**: loop over all j < i, O(n²). See longest increasing subsequence for a faster way.
- **On a circle**: the first and last item are neighbours. Solve once without the first and once without the last.
- **Constant reach**: replace the table by a few variables.

# Mistakes
- Mixing "best ending at i" (answer: maximum of all cells) with "best within the first i" (answer: last cell).
- Counting with `ways[0] = 0`. Every result is then 0.
- Marking impossible states with 0 or −1 inside a `min`. Use infinity.
- Updating modes one after the other, so that one reads today's value of another.

# Edge cases
- Empty input
- A single item
- All values negative, when at least one item must be taken
- The reach goes below position 0

# Fails when
- The future depends on *which* items were used, not on where you are. Use a set of items as the state.
- One choice is provably always safe. Then greedy is shorter.
- All solutions must be listed. That is backtracking.
