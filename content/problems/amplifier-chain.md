---
id: amplifier-chain
title: Amplifier chain
level: 3
concepts: [dp-1d, dp-state]
lookalikes: [sliding-window, prefix-sums, greedy]
tier: interview
minutes: 30
signature: def amplifier_chain(gains: list[int]) -> int:
tell: A best contiguous stretch where one step can turn the worst value into the best.
transfer: false
related: [night-market]
---
# Statement
A row of amplifiers stands on a workbench. Amplifier `i` multiplies its input by the whole number `gains[i]`. A negative gain also flips the signal, and a gain of 0 silences it.

You pick one block of neighbouring amplifiers, at least one, and send a signal of strength 1 through all of them. Return the largest possible output.

# Constraints
- 1 ≤ len(gains) ≤ 20,000
- −10 ≤ gains[i] ≤ 10
- The product of any block fits into a signed 64-bit number

# Hints
1. Solve it for sums first: the best block ending here is either the old block extended, or this element alone. Does the same work for products?
2. Try [2, −5, −3]. What is the best block ending at −5, and why is it useless at −3?
3. A very negative product can become the best one at the next negative gain. So which second value should you carry along?
4. For each position keep the largest **and** the smallest product of a block ending there. The new pair comes from three candidates: the gain alone, gain × old largest, gain × old smallest.

# Coach
## For sums, "best block ending here" is a sufficient state. Why not for products?
- ( ) Because products grow faster than sums :: Size is not the issue. The numbers fit, and comparison works as before.
- (x) Because a negative factor reverses the order :: The smallest product turns into the largest. Two pasts with the same maximum but different minimum have different futures.
- ( ) Because of zeros only :: A zero starts everything afresh. Without any zero, [2, −5, −3] is already a counterexample.

## Which values must be remembered at each position?
- ( ) All products of blocks ending here :: Correct and slow: n values per position. Values between the extremes stay between the extremes after a multiplication.
- ( ) The largest product and the number of negative gains :: The count does not tell how large the most negative product is.
- (x) The largest and the smallest product of a block ending here :: Whatever comes next, the new extremes arise from the old extremes, or the new element starts alone.

## Which cell holds the answer?
- (x) The largest value seen at any position :: "Ending here" forces the last element in. The best block may end anywhere.
- ( ) The maximum at the last position :: For [5, 0] that is 0, but the block [5] gives 5.
- ( ) The product of all gains that are not 0 :: The block must be contiguous, and one odd negative gain would spoil the sign.

# Brute
time: O(n²)
space: O(1)
For each start, extend the block to the right and keep the running product. All n²/2 blocks are visited.

```python
def amplifier_chain(gains):
    best = gains[0]
    for left in range(len(gains)):
        product = 1
        for right in range(left, len(gains)):
            product *= gains[right]
            best = max(best, product)
    return best
```

# Optimal
time: O(n)
space: O(1)
Carry the largest and the smallest product of a block that ends at the current amplifier. For the next gain there are three candidates: start fresh, extend the largest, extend the smallest. The new extremes are the maximum and minimum of the three.

```python
def amplifier_chain(gains):
    high = low = best = gains[0]
    for g in gains[1:]:
        options = (g, g * high, g * low)
        high, low = max(options), min(options)
        best = max(best, high)
    return best
```

# Idiomatic
time: O(n)
space: O(n)
Another view: inside a stretch without zeros, a best block touches the left or the right end of the stretch, because an even number of negative gains allows the whole stretch and an odd number means cutting off one end. So running products from both sides, restarted after a zero, contain the answer.

```python
from itertools import accumulate

def amplifier_chain(gains):
    def step(product, g):
        return (product or 1) * g
    forward = accumulate(gains, step)
    backward = accumulate(reversed(gains), step)
    return max(max(forward), max(backward))
```

# Correctness
**Invariant.** After position i, `high` and `low` are the largest and smallest product of all blocks ending at i.

Every block ending at i is either the single element g, or g times the product p of a block ending at i − 1. For a fixed g, the value g · p is monotone in p: rising if g > 0, falling if g < 0, constant if g = 0. So its extremes are reached at the extremes of p, which are the old `high` and `low`. The three candidates contain the new maximum and minimum. Every block ends somewhere, so the largest `high` is the answer.

# Wrong turns
- Keeping only the maximum. [2, −5, −3] then gives 2 instead of 30.
- Updating `high` first and using the new value for `low`. Both must be computed from the old pair.
- Starting with `best = 0`. For [−4] the answer is −4, since a block needs at least one amplifier.

# Interview
- Why is a sliding window not possible? => There is no condition that gets worse in one direction as the block grows. The product jumps between signs.
- How do you return the block itself? => Carry the start positions of `high` and `low` along and swap them together with the values.
- What if the gains are positive fractions? => Take logarithms: the product becomes a sum, and the scan for the best sum applies.

# Edge cases
- One amplifier, possibly negative.
- A zero between two good blocks.
- An odd number of negative gains.
- Only zeros and negative gains, such as [−2, 0, −1]: the answer is 0.

# Bug
tag: stale-state
`low` is computed after `high` was already changed. It therefore mixes the new maximum with the old minimum, and the smallest product is wrong as soon as the sign flips.

```python
def amplifier_chain(gains):
    high = low = best = gains[0]
    for g in gains[1:]:
        high = max(g, g * high, g * low)
        low = min(g, g * high, g * low)
        best = max(best, high)
    return best
```

# Tests
```tests
entry = "amplifier_chain"
examples = [
    (([2, -5, -3],), 30, "All three: two flips cancel out"),
    (([2, 3, -2, 4],), 6, "2 · 3. Every block that contains −2 is negative."),
    (([-2, 0, -1],), 0, "The 0 alone"),
]
edges = [(([-4],), "single"), (([0, 0],), "zeros"), (([-1, -1, -1],), "all-equal"), (([-2, -3, -4],), "negatives"), (([3, 0, 5],), "zero-between"), (([1, -2, -3, -4, 2],), "odd-negatives")]
def gen(rng):
    return ([rng.randint(-4, 4) for _ in range(rng.randint(1, 8))],)
def big(rng, n):
    return ([rng.choice([-1, 1, 1, -1, 0]) if i % 500 else 3 for i in range(n)],)
sizes = [1000, 5000, 20000]
```
