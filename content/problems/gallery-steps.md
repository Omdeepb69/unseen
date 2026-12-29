---
id: gallery-steps
title: Steps through the gallery
level: 2
concepts: [dp-1d, dp-transitions]
lookalikes: [combinatorics, subsets-permutations, greedy]
tier: core
minutes: 20
signature: def gallery_steps(length: int, strides: list[int]) -> int:
tell: It counts ordered sequences of moves with a fixed sum, and only the distance still to go matters for the rest.
transfer: false
related: [night-market, ways-to-pay]
---
# Statement
A museum guide walks through a gallery that is `length` tiles long. With each step she covers one of the distances in `strides`. She must land exactly on the last tile.

Two walks are different if their steps differ at any point, so 1 then 2 is not the same walk as 2 then 1.

Return the number of different walks, **modulo 1,000,000,007**. A gallery of length 0 has one walk: standing still.

# Constraints
- 0 ≤ length ≤ 10,000
- 1 ≤ len(strides) ≤ 20
- 1 ≤ strides[i] ≤ 10,000, all different

# Hints
1. Think of a finished walk. What are the possibilities for its last step?
2. If the last step has size s, the walk before it covers `length - s` tiles. Which question does that ask?
3. The number of walks to tile i is the sum over all strides s of the number of walks to tile i − s.
4. Walks to tile 0: exactly one. Fill the tiles from small to large.

# Coach
## Two different walks have both arrived at tile 7. What differs in how they can continue?
- ( ) The one with fewer steps so far has more options :: No rule limits the number of steps.
- (x) Nothing :: Only the remaining distance matters. All walks that reach tile 7 can be counted together.
- ( ) The one whose last step was larger may not repeat it :: Steps may be repeated freely.

## Why may the counts for the different last steps be added?
- ( ) Because the strides are sorted :: They need not be sorted, and the order of adding does not matter.
- ( ) Because each stride is used at most once :: Strides can be reused as often as you like.
- (x) Because every walk has exactly one last step :: Each walk is counted in one group and in one only.

## Length 10,000 and 20 strides. What does a table cost?
- (x) 200,000 additions :: One addition per tile and stride, well under a second.
- ( ) 20¹⁰⁰⁰⁰ additions :: That is the price of listing the walks one by one.
- ( ) 100,000,000 additions :: That would be needed if each tile looked at all earlier tiles. It looks only at 20 of them.

# Brute
time: O(sⁿ)
space: O(n)
Try every stride as the first step and count the ways to cover the rest. The number of calls grows like the number of walks itself, because the same remaining distance is solved again and again.

```python
def gallery_steps(length, strides):
    def walks(rest):
        if rest == 0:
            return 1
        return sum(walks(rest - s) for s in strides if s <= rest)
    return walks(length) % 1_000_000_007
```

# Optimal
time: O(length · s)
space: O(length)
`ways[i]` is the number of walks that end exactly on tile i. The last step came from tile i − s for one of the strides, so the counts are added. All cells to the left are final when tile i is computed. Taking the remainder in every step keeps the numbers small.

```python
def gallery_steps(length, strides):
    mod = 1_000_000_007
    ways = [1] + [0] * length
    for tile in range(1, length + 1):
        total = 0
        for s in strides:
            if s <= tile:
                total += ways[tile - s]
        ways[tile] = total % mod
    return ways[length]
```

# Idiomatic
time: O(length · s)
space: O(length)
The push version: stand on a tile and send its count forwards. A border of extra cells makes the check for the end unnecessary.

```python
def gallery_steps(length, strides):
    mod = 1_000_000_007
    ways = [1] + [0] * (length + max(strides))
    for tile in range(length):
        here = ways[tile] % mod
        if here:
            for s in strides:
                ways[tile + s] += here
    return ways[length] % mod
```

# Correctness
Induction over the tiles. For tile 0 there is one walk, the empty one. For tile i > 0 every walk has exactly one last step s. Removing it gives a walk to tile i − s, and adding s to any walk to tile i − s gives a walk to tile i. This is a one-to-one match, so the walks with last step s number `ways[i - s]`, which is correct by induction. The groups are disjoint and complete, so their sum is right. Remainders may be taken at any time because (a + b) mod m depends only on a mod m and b mod m.

# Wrong turns
- Setting `ways[0]` to 0. Then every sum is a sum of zeros and all answers are 0.
- Putting the loop over strides outside. That counts each *collection* of steps once: for length 3 and strides 1, 2 it gives 2 instead of 3.
- Dividing length by the strides. This finds possible collections and misses their orders.

# Interview
- What if some tiles are broken and may not be stepped on? => Leave their count at 0. The rest of the recurrence stays the same.
- What if no stride may be used twice in a row? => The last stride joins the state: ways[tile][last stride].
- What if length is 10¹⁵ and the largest stride is 10? => The recurrence is a fixed linear step, so matrix exponentiation computes it in about 50 matrix multiplications.

# Edge cases
- `length` is 0: one walk.
- No stride fits: 0 walks.
- A single stride: 1 if it divides the length, otherwise 0.
- A stride equal to the length is one complete walk.

# Bug
tag: wrong-order
The loops are swapped. Each stride is finished before the next one starts, so a small stride can never follow a larger one. Walks that differ only in their order are counted once.

```python
def gallery_steps(length, strides):
    mod = 1_000_000_007
    ways = [1] + [0] * length
    for s in strides:
        for tile in range(s, length + 1):
            ways[tile] = (ways[tile] + ways[tile - s]) % mod
    return ways[length]
```

# Tests
```tests
entry = "gallery_steps"
examples = [
    ((3, [1, 2]), 3, "1+1+1, 1+2 and 2+1"),
    ((5, [2, 3]), 2, "2+3 and 3+2"),
    ((4, [3, 5]), 0, "No sum of 3s and 5s gives 4"),
]
edges = [((0, [4]), "empty"), ((1, [1]), "single"), ((7, [7]), "boundary"), ((9, [3]), "one-stride")]
def gen(rng):
    return (rng.randint(0, 10), rng.sample(range(1, 7), rng.randint(1, 4)))
def big(rng, n):
    return (n, [1, 2, 3, 5, 8, 13])
sizes = [100, 1500, 10000]
```
