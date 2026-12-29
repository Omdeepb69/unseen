---
id: bouquets
title: Every possible bouquet
level: 3
concepts: [subsets-permutations, backtracking]
lookalikes: [dp-knapsack, sliding-window, greedy]
tier: interview
minutes: 30
signature: def bouquets(flowers: list[int]) -> list[list[int]]:
tell: "All different selections" from a small input that contains equal items.
transfer: false
related: [exact-postage, running-orders]
---
# Statement
A florist has a small bucket of flowers. Each number in `flowers` is a kind of flower, and flowers of the same kind look exactly alike.

A bouquet is any selection of the flowers, including none and all of them. Two bouquets are the same if they contain equally many flowers of every kind.

Return every different bouquet once. The order of the bouquets does not matter, and neither does the order inside a bouquet.

# Constraints
- 0 ≤ len(flowers) ≤ 20
- 0 ≤ flowers[i] ≤ 100
- There are at most 5,000 different bouquets

# Hints
1. If all flowers were different, how many bouquets would there be, and how would you build them?
2. With flowers 7, 7 you would build the bouquet with one 7 twice. Which decision leads to the two copies?
3. Sort the flowers, so that equal kinds stand together. Now think about which flower is added **next** to a bouquet.
4. In one loop, use each kind only once. If a flower equals the previous one in the same loop, skip it.

# Coach
## The flowers are 1, 1, 2. How many different bouquets are there?
- ( ) 8 :: That counts the two 1s as different flowers. The bouquets 1 and 1, 2 would appear twice.
- (x) 6 :: 0, 1 or 2 flowers of kind 1, times 0 or 1 of kind 2: 3 × 2.
- ( ) 4 :: That is the count for the kinds 1 and 2 with one flower each.

## Why sort the flowers first?
- (x) Equal kinds become neighbours, so one comparison finds a repeated option :: Without sorting you would need a set of the kinds already used in each loop.
- ( ) The result must be sorted :: The statement allows any order.
- ( ) Sorting makes the search shorter by itself :: The number of nodes changes only when repeated options are skipped.

## In the loop, when must flower i be skipped?
- ( ) When flowers[i] == flowers[i - 1] :: Too strict. It also forbids taking the second 1 after the first one, so the bouquet 1, 1 is lost.
- ( ) When flowers[i] is already in the bouquet :: That loses 1, 1 as well.
- (x) When flowers[i] == flowers[i - 1] and i is not the first option of this loop :: The previous option of the same loop has already built all bouquets that continue with this kind.

# Brute
time: O(n · 2ⁿ)
space: O(size of the result)
Go through all 2ⁿ selections as bit patterns, build each one, and let a set remove the copies. With 20 equal flowers this builds 1,048,576 selections to keep 21.

```python
def bouquets(flowers):
    flowers = sorted(flowers)
    n = len(flowers)
    seen = set()
    for mask in range(1 << n):
        seen.add(tuple(flowers[i] for i in range(n)
                       if mask >> i & 1))
    return [list(b) for b in seen]
```

# Optimal
time: O(n) per bouquet
space: O(n) besides the result
Backtracking with a `start` index. Every call stores the current bouquet, then tries each remaining kind as the next flower, once per kind. Every node of the search tree is a different bouquet, so no work is thrown away.

```python
def bouquets(flowers):
    flowers = sorted(flowers)
    found, path = [], []

    def go(start):
        found.append(path[:])
        for i in range(start, len(flowers)):
            if i > start and flowers[i] == flowers[i - 1]:
                continue          # same kind, same loop
            path.append(flowers[i])
            go(i + 1)
            path.pop()

    go(0)
    return found
```

# Idiomatic
time: O(n) per bouquet
space: O(size of the result)
Decide per kind how many flowers to take: 0, 1, ... up to the number in the bucket. Extend all bouquets so far with each choice. No recursion, and duplicates cannot arise, because each kind is handled once.

```python
from collections import Counter

def bouquets(flowers):
    found = [[]]
    for kind, count in Counter(flowers).items():
        found = [b + [kind] * k
                 for b in found for k in range(count + 1)]
    return found
```

# Correctness
Write every bouquet in sorted order. This makes it a unique sequence.

**Every bouquet is found.** Follow its sequence. At each step the next kind is among the flowers from `start` on, because the bouquet never takes more flowers of a kind than there are, and each step uses the first unused flower of its kind. That first one is never skipped.

**None is found twice.** In one loop each kind is tried once, so two different branches differ in the kind at that place. Their sequences are different, and so are the bouquets.

# Wrong turns
- Removing duplicates at the end. It gives the right answer, but for many equal flowers nearly all of the work is wasted.
- Skipping with `i > 0`. For `[7, 7]` the bouquet with both flowers is never found.
- Storing `path` instead of a copy. All results are then the same empty list.

# Interview
- How many bouquets are there, without building them? => Multiply (count + 1) over all kinds.
- What if only bouquets of exactly k flowers are wanted? => Store when the path has length k and stop there. Cut early if fewer than k − len(path) flowers are left.
- Why is the empty bouquet included? => The statement says so. In general, ask: many subset tasks differ in exactly this point.

# Edge cases
- No flowers: one bouquet, the empty one
- All flowers of one kind: n + 1 bouquets
- All flowers different: 2ⁿ bouquets
- Equal kinds that are not neighbours in the input

# Bug
tag: overcounting
The list is not sorted, but the skip rule compares neighbours. It works while equal kinds happen to stand together. For `[1, 2, 1]` the bouquet with one 1 appears twice.

```python
def bouquets(flowers):
    found, path = [], []

    def go(start):
        found.append(path[:])
        for i in range(start, len(flowers)):
            if i > start and flowers[i] == flowers[i - 1]:
                continue
            path.append(flowers[i])
            go(i + 1)
            path.pop()

    go(0)
    return found
```

# Tests
```tests
entry = "bouquets"
compare = "unordered-deep"
examples = [
    (([1, 1, 2],), [[], [1], [2], [1, 1], [1, 2], [1, 1, 2]], "0 to 2 flowers of kind 1, with or without the 2."),
    (([7, 7],), [[], [7], [7, 7]], "Only the number of 7s matters."),
]
edges = [(([],), "empty"), (([3],), "single"), (([5, 5, 5, 5],), "all-equal"), (([1, 2, 1],), "unsorted"), (([1, 2, 3, 4],), "all-different")]
def gen(rng):
    return ([rng.randint(0, 3) for _ in range(rng.randint(0, 6))],)
def big(rng, n):
    return ([1, 2] * (n // 2),)
sizes = [12, 16, 20]
```
