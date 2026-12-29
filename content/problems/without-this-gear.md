---
id: without-this-gear
title: Without this gear
level: 3
concepts: [prefix-sums]
lookalikes: [difference-arrays, divide-conquer, dp-1d]
tier: interview
minutes: 25
signature: def ratios_without(gears: list[int]) -> list[int]:
tell: For every position you need a total of everything else, and that is one part to the left and one to the right.
transfer: false
related: [exact-runs]
---
# Statement
A machine is a chain of gears. Gear i multiplies the turning speed by `gears[i]`. A negative factor reverses the direction, and a factor of 0 means that the gear is stuck.

For planning repairs you want to know, for **each** gear, the total factor of the chain if this one gear is taken out. The total factor is the product of all remaining ones. If no gear remains, it is 1.

Return the list of these products. Do not use division: the control unit has no divider, and stuck gears would break it anyway.

# Constraints
- 1 ≤ len(gears) ≤ 100,000
- −10 ≤ gears[i] ≤ 10
- The factors are such that every answer fits in 64 bits

# Hints
1. Write down the products for positions 3 and 4 of a chain with six gears. Which multiplications do they share?
2. The gears that remain when you take out gear i are two blocks. Where does each one begin and end?
3. The product of all gears to the left of i is easy to get from the one for i − 1. What about the right side?
4. Make one pass from the left that writes the left products into the result, then one pass from the right that multiplies in the right products.

# Coach
## Dividing the total product by each gear would be O(n). What goes wrong?
- (x) A stuck gear makes you divide by 0 :: The answer at the stuck gear is the product of the others, which the total no longer contains.
- ( ) Division is too slow :: One division per gear is cheap. The problem is correctness.
- ( ) Negative gears give results with wrong signs :: The signs come out right when dividing.

## Which work does the plain solution repeat?
- ( ) It reads the input n times, which cannot be avoided :: It can. Each gear's value is needed in only two running products.
- (x) Neighbours multiply almost the same gears :: The left block of i + 1 is the left block of i times one gear.
- ( ) It multiplies by 1 :: That costs nothing worth saving.

## What is `left` when you arrive at position i?
- ( ) The product of gears 0 to i :: That includes gear i itself, which must be left out. Multiply it in after using `left`.
- ( ) The product of all gears except i :: That is the final answer, which also needs the right side.
- (x) The product of gears 0 to i − 1 :: Use it for position i first, then multiply gear i into it for the next position.

# Brute
time: O(n²)
space: O(1) besides the output
For each gear, multiply all the others. It is right with zeros and negative factors, but it does the same multiplications n times.

```python
def ratios_without(gears):
    out = []
    for i in range(len(gears)):
        product = 1
        for j, g in enumerate(gears):
            if j != i:
                product *= g
        out.append(product)
    return out
```

# Optimal
time: O(n)
space: O(1) besides the output
Everything except gear i is the block to its left and the block to its right. One pass from the left writes the left products, one pass from the right multiplies the right products in. Both use a single running number.

```python
def ratios_without(gears):
    n = len(gears)
    out = [1] * n
    left = 1
    for i in range(n):
        out[i] = left               # gears before i
        left *= gears[i]
    right = 1
    for i in range(n - 1, -1, -1):
        out[i] *= right             # gears after i
        right *= gears[i]
    return out
```

# Idiomatic
time: O(n)
space: O(n)
`accumulate` builds both lists of running products. This version stores them in full, so it uses more memory, but the idea is visible in one line.

```python
from itertools import accumulate
from operator import mul

def ratios_without(gears):
    left = accumulate(gears[:-1], mul, initial=1)
    right = list(accumulate(gears[:0:-1], mul, initial=1))
    return [a * b for a, b in zip(left, reversed(right))]
```

# Correctness
**Invariant of the first pass.** On arriving at i, `left` is the product of `gears[0..i-1]`. For i = 0 that is the empty product, 1. Multiplying by `gears[i]` after use makes it true for i + 1.

The second pass is the mirror image: on arriving at i, `right` is the product of `gears[i+1..n-1]`.

The gears other than i are exactly these two blocks. So `out[i]`, the product of both, is the product of all others. No division is used, so zeros need no special case.

# Wrong turns
- Dividing the total by each gear. With one 0 it fails at that gear, and with two zeros it is 0/0.
- Multiplying gear i into `left` before writing `out[i]`. Then gear i is part of its own answer.
- Returning [0] for a single gear. The product of nothing is 1, as the statement says.

# Interview
- Could you allow division and treat zeros separately? => Yes. Count the zeros. With two or more all answers are 0, with one only that gear's answer is not 0. It works, but has more cases than two passes.
- Does the idea work for maximum instead of product? => Yes. Left and right running maxima give the maximum of all others, though "maximum" cannot be undone and no division trick exists.
- What if gears change while you are asked? => A segment tree stores products of blocks and answers and updates in O(log n).

# Edge cases
- One gear: [1].
- Exactly one 0: only its own answer can be different from 0.
- Two or more zeros: all answers are 0.
- An odd number of negative factors.

# Bug
tag: wrong-order
The running product is updated before it is written down. Every answer then contains the gear that should have been left out.

```python
def ratios_without(gears):
    n = len(gears)
    out = [1] * n
    left = 1
    for i in range(n):
        left *= gears[i]
        out[i] = left
    right = 1
    for i in range(n - 1, -1, -1):
        out[i] *= right
        right *= gears[i]
    return out
```

# Tests
```tests
entry = "ratios_without"
examples = [
    (([2, 3, 4],), [12, 8, 6], "3 × 4, 2 × 4, 2 × 3"),
    (([5, 0, 2],), [0, 10, 0], "only the stuck gear leaves a turning chain"),
    (([7],), [1], "nothing remains"),
]
edges = [(([0, 0, 3],), "two-zeros"), (([-1, 2, -3],), "negatives"), (([1, 1, 1, 1],), "all-equal"), (([4, 5],), "two")]
def gen(rng):
    n = rng.randint(1, 8)
    return ([rng.randint(-4, 4) for _ in range(n)],)
def big(rng, n):
    return ([rng.choice([1, -1]) for _ in range(n)],)
sizes = [2000, 6000, 18000]
```
