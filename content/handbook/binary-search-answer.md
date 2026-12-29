---
id: binary-search-answer
title: Binary search on the answer
group: Search an ordered space
when: You want the smallest or largest number that works, and it is easy to check whether a given number works.
concepts: [search-answer, binary-search]
tier: interview
time: O(cost of a check × log of the range)
space: O(1) besides the check
---
# Signals
- "Minimise the maximum", "maximise the minimum"
- "Lowest speed / capacity / time so that it can be done within ..."
- Rounding or a fixed order rules out a direct formula
- Answers up to 1,000,000,000, but n small enough for about 30 passes

# Reasoning
Finding the best number is hard, but testing one number is a simple pass. If a number that works stays good when it grows, the numbers split into "too small" and "enough". The border is the answer, and it takes only the logarithm of the range to find it.

# Invariant
Every number below `lo` fails. `hi` works. Both end at the smallest number that works.

# Python
```python
def smallest_that_works(lo, hi, works):   # hi must work
    while lo < hi:
        mid = (lo + hi) // 2
        if works(mid):
            hi = mid
        else:
            lo = mid + 1
    return lo

def largest_that_works(lo, hi, works):    # lo must work
    while lo < hi:
        mid = (lo + hi + 1) // 2          # round up
        if works(mid):
            lo = mid
        else:
            hi = mid - 1
    return lo

def min_capacity(weights, days):          # order is fixed
    def works(cap):
        used, load = 1, 0
        for w in weights:
            if load + w > cap:
                used += 1
                load = 0
            load += w
        return used <= days
    return smallest_that_works(max(weights), sum(weights), works)

def max_min_gap(spots, count):
    spots = sorted(spots)
    def works(gap):
        placed, last = 1, spots[0]
        for s in spots:
            if s - last >= gap:
                placed += 1
                last = s
        return placed >= count
    return largest_that_works(0, spots[-1] - spots[0], works)
```

# Java
```java
static long smallestThatWorks(long lo, long hi, LongPredicate works) {
    while (lo < hi) {
        long mid = lo + (hi - lo) / 2;
        if (works.test(mid)) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}

static long minCapacity(int[] weights, int days) {
    long max = 0, sum = 0;
    for (int w : weights) {
        max = Math.max(max, w);
        sum += w;
    }
    return smallestThatWorks(max, sum, cap -> {
        int used = 1;
        long load = 0;
        for (int w : weights) {
            if (load + w > cap) {
                used++;
                load = 0;
            }
            load += w;
        }
        return used <= days;
    });
}
```

# C++
```cpp
template <class Works>
long long smallestThatWorks(long long lo, long long hi, Works works) {
    while (lo < hi) {
        long long mid = lo + (hi - lo) / 2;
        if (works(mid)) hi = mid;
        else lo = mid + 1;
    }
    return lo;
}

long long minCapacity(const vector<int>& weights, int days) {
    long long top = *max_element(weights.begin(), weights.end());
    long long sum = accumulate(weights.begin(), weights.end(), 0LL);
    return smallestThatWorks(top, sum, [&](long long cap) {
        int used = 1;
        long long load = 0;
        for (int w : weights) {
            if (load + w > cap) {
                used++;
                load = 0;
            }
            load += w;
        }
        return used <= days;
    });
}
```

# Check
```python
assert min_capacity([5, 1, 3, 2, 4, 2], 3) == 6
assert min_capacity([7], 1) == 7
assert min_capacity([1, 1, 1], 3) == 1
assert max_min_gap([3, 20, 7, 12, 1], 3) == 8
assert max_min_gap([5, 1], 2) == 4
```

# Variations
- **Speed**: works if the rounded-up times add up to at most the limit.
- **Parallel machines**: works(t) if the sum of `t // time` reaches the goal.
- **k-th smallest in a sorted grid or among pair sums**: works(x) if at least k values are at most x.
- **Real numbers**: halve a fixed number of times, about 60.
- **Built in**: `bisect_left(range(lo, hi + 1), True, key=works)` is a position, so add `lo`.

# Mistakes
- An upper limit that does not work. The search returns it without checking.
- A lower limit under the largest single item, while the check assumes that every item fits.
- Requiring "exactly k parts" in the check. Use "at most k".
- Searching the largest with mid rounded down: endless loop.

# Edge cases
- The answer is the lower or the upper limit
- One item, or as many parts as items
- No number works at all: test this first
- Sums that exceed 32 bits in Java or C++

# Fails when
- Working is not one-directional. x works, x + 1 does not, x + 2 does again.
- The check is as hard as the whole problem, for example if parts may be formed in any order.
- A formula or one greedy pass gives the answer directly.
