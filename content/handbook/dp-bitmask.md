---
id: dp-bitmask
title: DP over subsets
group: Optimal substructure
when: Items are used once in some order, n is at most about 16, and only the set of used items matters, perhaps with the last one.
concepts: [dp-bitmask, bitmasks]
tier: contest
time: O(2ⁿ · n) to O(2ⁿ · n²)
space: O(2ⁿ) to O(2ⁿ · n)
---
# Signals
- n ≤ 12 to 20 in the constraints, while other sizes are large
- Assign n people to n jobs, visit n places, order n tasks
- The first idea is to try all n! orders
- "Each exactly once" with costs that depend on the pair or the position

# Reasoning
Two pasts that used the same items in different orders face the same remaining items. Keep only the better one. There are 2ⁿ sets instead of n! orders. If the next cost depends on the current place, the last item joins the state.

# Invariant
When a mask is processed, its value is final, because every proper subset is a smaller number.

# Python
```python
def assign(cost):
    """Least total cost, one job per worker."""
    n = len(cost)
    best = [0] + [float("inf")] * ((1 << n) - 1)
    for mask in range(1 << n):
        worker = mask.bit_count()        # follows from the mask
        for job in range(n):
            if not mask >> job & 1:
                more = mask | 1 << job
                price = best[mask] + cost[worker][job]
                best[more] = min(best[more], price)
    return best[-1]


def shortest_route(dist):
    """Shortest route through all places, any start and end."""
    n = len(dist)
    inf = float("inf")
    best = [[inf] * n for _ in range(1 << n)]
    for k in range(n):
        best[1 << k][k] = 0
    for mask in range(1, 1 << n):
        for last in range(n):
            if best[mask][last] == inf:
                continue
            for k in range(n):
                if not mask >> k & 1:
                    more = mask | 1 << k
                    length = best[mask][last] + dist[last][k]
                    best[more][k] = min(best[more][k], length)
    return min(best[-1])


def subsets_of(mask):
    """All non-empty subsets, from large to small."""
    sub = mask
    while sub:
        yield sub
        sub = (sub - 1) & mask
```

# Java
```java
static int assign(int[][] cost) {
    int n = cost.length;
    int[] best = new int[1 << n];
    Arrays.fill(best, Integer.MAX_VALUE);
    best[0] = 0;
    for (int mask = 0; mask < 1 << n; mask++) {
        int worker = Integer.bitCount(mask);
        for (int job = 0; job < n; job++)
            if ((mask >> job & 1) == 0) {
                int more = mask | 1 << job;
                best[more] = Math.min(best[more],
                        best[mask] + cost[worker][job]);
            }
    }
    return best[(1 << n) - 1];
}

static int shortestRoute(int[][] dist) {
    int n = dist.length, inf = Integer.MAX_VALUE / 2;
    int[][] best = new int[1 << n][n];
    for (int[] row : best) Arrays.fill(row, inf);
    for (int k = 0; k < n; k++) best[1 << k][k] = 0;
    for (int mask = 1; mask < 1 << n; mask++)
        for (int last = 0; last < n; last++) {
            if (best[mask][last] == inf) continue;
            for (int k = 0; k < n; k++)
                if ((mask >> k & 1) == 0)
                    best[mask | 1 << k][k] = Math.min(
                            best[mask | 1 << k][k],
                            best[mask][last] + dist[last][k]);
        }
    int answer = inf;
    for (int x : best[(1 << n) - 1]) answer = Math.min(answer, x);
    return answer;
}
```

# C++
```cpp
int assign(const vector<vector<int>>& cost) {
    int n = cost.size();
    vector<int> best(1 << n, INT_MAX);
    best[0] = 0;
    for (int mask = 0; mask < 1 << n; mask++) {
        int worker = __builtin_popcount(mask);
        for (int job = 0; job < n; job++)
            if (!(mask >> job & 1)) {
                int more = mask | 1 << job;
                int price = best[mask] + cost[worker][job];
                best[more] = min(best[more], price);
            }
    }
    return best.back();
}

int shortestRoute(const vector<vector<int>>& dist) {
    int n = dist.size();
    const int inf = INT_MAX / 2;
    vector<vector<int>> best(1 << n, vector<int>(n, inf));
    for (int k = 0; k < n; k++) best[1 << k][k] = 0;
    for (int mask = 1; mask < 1 << n; mask++)
        for (int last = 0; last < n; last++) {
            if (best[mask][last] == inf) continue;
            for (int k = 0; k < n; k++)
                if (!(mask >> k & 1)) {
                    int& cell = best[mask | 1 << k][k];
                    cell = min(cell, best[mask][last] + dist[last][k]);
                }
        }
    return *min_element(best.back().begin(), best.back().end());
}
```

# Check
```python
assert assign([[4, 2, 8], [4, 3, 7], [3, 1, 6]]) == 12
assert assign([[1, 2], [1, 9]]) == 3
assert assign([]) == 0
assert shortest_route([[0, 5, 1], [5, 0, 2], [1, 2, 0]]) == 3
assert shortest_route([ [0] ]) == 0
assert list(subsets_of(0b1010)) == [10, 8, 2]
```

# Variations
- **Round trip**: fix the start and add the way home at the end.
- **Pairs or groups**: always take the lowest free item and choose only its partners.
- **Groups with a limit**: store the pair (groups used, fill of the last group) for each mask.
- **Split a set into groups**: loop over all subsets of each mask, 3ⁿ steps in total.
- **Row by row on a narrow grid**: the mask describes the occupied cells of the last row.

# Mistakes
- `mask & job` instead of `mask >> job & 1`. The job number is a position, not a mask.
- Leaving out the last item although the next cost depends on it.
- Storing the number of used items as an extra dimension. It follows from the mask.
- Missing brackets in Java and C++: `mask & 1 == 0` compares first.

# Edge cases
- n = 0 and n = 1
- Unreachable states: skip infinity before adding to it, to avoid overflow in Java and C++
- Costs of 0
- Costs that differ by direction

# Fails when
- n is above about 20. The table doubles with every item.
- The order inside the set matters beyond the last item. The state is then too small.
- The problem is a plain assignment with n in the hundreds. Use the Hungarian method or minimum cost flow.
