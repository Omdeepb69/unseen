---
id: stocked-pantry
title: A limited pantry
level: 4
concepts: [dp-knapsack, dp-optimisation]
lookalikes: [greedy, search-answer, combinatorics]
tier: contest
minutes: 40
signature: def stocked_pantry(items: list[tuple[int, int, int]], capacity: int) -> int:
tell: A knapsack where each kind exists in a given number of copies, neither one nor unlimited.
transfer: false
related: [even-loads, ways-to-pay]
---
# Statement
An expedition packs food. There are several kinds: `items[i] = (weight, energy, count)` means that `count` identical packets are available, each with this weight and energy.

The sledge carries at most `capacity`. Return the highest total energy that can be loaded.

# Constraints
- 1 ≤ len(items) ≤ 15
- 1 ≤ weight ≤ 1,000
- 0 ≤ energy ≤ 1,000,000
- 0 ≤ count ≤ 10,000
- 0 ≤ capacity ≤ 2,000

# Hints
1. If you list every packet separately, you already know how to solve it. What does that cost with 10,000 packets per kind?
2. Packets of one kind are identical. It does not matter *which* ones you take, only how many.
3. With bundles of 1, 2 and 4 packets you can form every number from 0 to 7. How many bundles do you need for 1,000 packets?
4. Split each count into bundles 1, 2, 4, ... and a last bundle with what is left. Treat every bundle as a single item that is taken or left.

# Coach
## What is wasteful about treating 1,000 identical packets as 1,000 items?
- ( ) The table gets more columns :: The number of columns depends only on the capacity.
- (x) Many selections are the same :: Taking packets 1 and 2 or packets 5 and 9 is the same load. There are only 1,001 different decisions per kind.
- ( ) The packets must be sorted first :: No order is needed.

## Which bundles represent every number from 0 to 10, and nothing above?
- ( ) 1, 2, 4, 8 :: They also make 11 to 15, more packets than exist.
- ( ) 5, 5 :: These make only 0, 5 and 10.
- (x) 1, 2, 4, 3 :: 1, 2, 4 give 0 to 7. With the 3 you also get 3 to 10. The last bundle is what is left, not the next power of two.

## Within one bundle, in which direction do you go through the capacities?
- (x) Downwards, because each bundle exists once :: After splitting, this is an ordinary knapsack where every item is taken at most once.
- ( ) Upwards, because there are several packets :: Then a bundle could be used repeatedly, and the count would no longer be a limit.
- ( ) It does not matter :: The direction decides whether the bundle can be used again.

# Brute
time: O(capacity · sum of counts)
space: O(capacity)
Every packet is its own item: one pass over all capacities per packet. Packets that could never fit on top of each other are skipped, but light packets still cause up to `capacity / weight` passes.

```python
def stocked_pantry(items, capacity):
    best = [0] * (capacity + 1)
    for weight, energy, count in items:
        for _ in range(min(count, capacity // weight)):
            for room in range(capacity, weight - 1, -1):
                take = best[room - weight] + energy
                if take > best[room]:
                    best[room] = take
    return best[capacity]
```

# Optimal
time: O(capacity · sum of log count)
space: O(capacity)
Split each count into bundles of 1, 2, 4, ... packets and a remainder. Every number from 0 to count is a sum of some of these bundles, and nothing larger is. So taking or leaving bundles covers exactly the allowed loads.

```python
def stocked_pantry(items, capacity):
    best = [0] * (capacity + 1)
    for weight, energy, count in items:
        left = min(count, capacity // weight)
        size = 1
        while left > 0:
            bundle = min(size, left)
            left -= bundle
            size *= 2
            w, e = bundle * weight, bundle * energy
            for room in range(capacity, w - 1, -1):
                take = best[room - w] + e
                if take > best[room]:
                    best[room] = take
    return best[capacity]
```

# Idiomatic
time: O(capacity · sum of log count)
space: O(capacity)
Build each new row from the old one with `zip`. Because the old row is only read, the question of direction disappears.

```python
def stocked_pantry(items, capacity):
    best = [0] * (capacity + 1)
    for weight, energy, count in items:
        size = 1
        while count > 0:
            bundle = min(size, count)
            count -= bundle
            size *= 2
            w, e = bundle * weight, bundle * energy
            if w > capacity:
                break
            best[w:] = [max(stay, take + e)
                        for stay, take in zip(best[w:], best)]
    return best[capacity]
```

# Correctness
**Bundles represent every count.** Let the bundles be 1, 2, ..., 2ᵏ⁻¹ and a remainder r with 0 < r ≤ 2ᵏ. The powers give every number from 0 to 2ᵏ − 1. Adding r gives every number from r to r + 2ᵏ − 1 = count. Since r ≤ 2ᵏ, there is no gap between the two ranges. No selection exceeds count, because all bundles together are exactly count packets.

So choosing a number of packets per kind and choosing bundles lead to the same loads. For single bundles, the downward knapsack is correct: `best[room - w]` does not contain the bundle yet.

# Wrong turns
- Using only powers of two, without a remainder. 1, 2, 4, 8 for 10 packets allows 15.
- Leaving the remainder out. 1, 2, 4 for 10 packets allows only 7.
- Loading by energy per weight. With capacity 10, one packet of (6, 60) and two of (5, 45), the ratio takes the first and gets 60 instead of 90.

# Interview
- Is there an even faster way? => Yes. For each kind, the capacities with the same remainder modulo weight form a chain. The best over the last count + 1 cells is a sliding window maximum, so a monotonic queue gives O(capacity) per kind.
- What if some kinds are unlimited? => Set count to capacity // weight, or go upwards through the capacities for that kind.
- How do you report the packets loaded? => Keep the rows per bundle, walk back, and add up the bundles of each kind.

# Edge cases
- Capacity 0.
- A kind with count 0.
- A kind heavier than the capacity.
- A count that is far larger than what fits.

# Bug
tag: overcounting
The count is replaced by powers of two until they reach it. For 5 packets the bundles 1, 2, 4 appear, and together they are 7 packets. The load can then contain packets that do not exist.

```python
def stocked_pantry(items, capacity):
    best = [0] * (capacity + 1)
    for weight, energy, count in items:
        size = 1
        while size <= count:
            w, e = size * weight, size * energy
            for room in range(capacity, w - 1, -1):
                best[room] = max(best[room], best[room - w] + e)
            size *= 2
    return best[capacity]
```

# Tests
```tests
entry = "stocked_pantry"
examples = [
    (([(6, 60, 1), (5, 45, 2)], 10), 90, "Two packets of the second kind"),
    (([(1, 10, 2)], 5), 20, "Only two packets exist"),
    (([(2, 7, 3), (3, 12, 1)], 8), 26, "12 + 7 + 7 weighs 7. A third 7 would weigh 9."),
]
edges = [(([(3, 9, 5)], 0), "empty"), (([(4, 9, 0)], 10), "zero-count"), (([(11, 9, 4)], 10), "too-heavy"), (([(1, 1, 5)], 20), "boundary"), (([(2, 5, 10000)], 9), "huge-count"), (([(2, 0, 3), (1, 4, 1)], 6), "zeros")]
def gen(rng):
    k = rng.randint(1, 4)
    return ([(rng.randint(1, 5), rng.randint(0, 12), rng.randint(0, 6)) for _ in range(k)], rng.randint(0, 18))
def big(rng, n):
    return ([(rng.randint(1, 2), rng.randint(1, 1000), 10000) for _ in range(12)], n)
sizes = [100, 600, 2000]
```
