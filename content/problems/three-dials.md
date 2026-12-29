---
id: three-dials
title: When all dials align
level: 4
concepts: [advanced-number-theory, modular]
lookalikes: [search-answer, sieve, cycles]
tier: contest
minutes: 35
signature: def first_alignment(dials: list[tuple[int, int]]) -> int:
tell: Several conditions of the form "leaves remainder r when divided by m" for one unknown number.
transfer: true
related: [badge-shares, pulse-messages]
---
# Statement
An old vault has several dials. Each second, every dial moves on by one position. A dial with `m` positions starts again at 0 after position m − 1. At second 0 all dials stand at 0.

The vault opens at the first second at which **every** dial shows its secret position. Each entry `(r, m)` in `dials` describes one dial: `m` positions, secret position `r`.

Return this second, or −1 if the dials never show their secret positions together.

# Constraints
- 1 ≤ len(dials) ≤ 12
- 0 ≤ r < m ≤ 1,000,000
- The sizes m may have common factors.
- The answer can have more than 60 digits.

# Hints
1. A dial shows r at the seconds r, r + m, r + 2m, ... Which seconds remain if you look at two dials?
2. Suppose x is the first second that suits the first two dials. After how many seconds do both stand like this again?
3. Search x + step · t for the next dial. Trying t = 0, 1, 2, ... takes up to m tries. You want the t with step · t ≡ r − x (mod m) directly.
4. This is a division modulo m. If step and m have the common factor g, then r − x must be divisible by g. Divide everything by g, and use the inverse of step/g modulo m/g.

# Coach
## Two dials with 6 and 10 positions both stand right at second 7. When does this happen next?
- ( ) At second 67 :: 60 seconds later both stand right again, but this is not the first time.
- (x) At second 37 :: The distance must be a multiple of 6 and of 10. The smallest is 30, the least common multiple.
- ( ) At second 17 :: After 10 seconds the first dial has moved on by 4.

## Why not test second after second?
- (x) The answer can be near the product of all sizes :: With 12 dials of up to 1,000,000 positions this has more than 60 digits.
- ( ) The numbers become too large for Python :: Python's integers have no upper limit.
- ( ) Each test is expensive :: A test takes at most 12 divisions.

## One dial has 4 positions and should show 1. Another has 6 and should show 2. What follows?
- ( ) They align at second 14 :: 14 mod 4 is 2, not 1.
- ( ) They align somewhere below 24 :: That would hold if 4 and 6 had no common factor.
- (x) They never align :: The first requires an odd second, the second an even one. The remainders disagree modulo gcd(4, 6) = 2.

# Brute
time: O(m · number of dials)
space: O(1)
Add one dial after another. `x` is the first second that suits all dials so far, and `step` the time after which they repeat. For the next dial, try x, x + step, x + 2 · step, ... After m tries without success all positions have been seen, and it never works.

```python
from math import lcm

def first_alignment(dials):
    x, step = 0, 1
    for r, m in dials:
        for _ in range(m):
            if x % m == r:
                break
            x += step
        else:
            return -1
        step = lcm(step, m)
    return x
```

# Optimal
time: O(number of dials · log m)
space: O(1)
Compute the number of tries instead of making them. We want t with step · t ≡ r − x (mod m). Let g = gcd(step, m). If g does not divide r − x, there is no solution. Otherwise divide all three numbers by g. Now step/g and m/g have no common factor, so the inverse exists.

```python
from math import gcd

def first_alignment(dials):
    x, step = 0, 1
    for r, m in dials:
        g = gcd(step, m)
        if (r - x) % g:
            return -1
        size = m // g
        t = (r - x) // g * pow(step // g, -1, size) % size
        x += step * t
        step *= size                 # least common multiple
    return x
```

# Idiomatic
time: O(number of dials · log m)
space: O(1)
Merging two conditions is an operation on pairs, so `functools.reduce` can fold the whole list. The extended Euclidean algorithm is written out here, for when no built-in inverse is available.

```python
from functools import reduce

def ext_gcd(a, b):
    x0, x1 = 1, 0
    while b:
        q, (a, b) = a // b, (b, a % b)
        x0, x1 = x1, x0 - q * x1
    return a, x0                     # gcd, factor of a

def merge(first, second):
    if first is None:
        return None
    (r1, m1), (r2, m2) = first, second
    g, p = ext_gcd(m1, m2)
    if (r2 - r1) % g:
        return None
    total = m1 // g * m2
    return (r1 + m1 * ((r2 - r1) // g * p)) % total, total

def first_alignment(dials):
    merged = reduce(merge, dials, (0, 1))
    return -1 if merged is None else merged[0]
```

# Correctness
**Invariant.** After some dials, the seconds that suit all of them are exactly x, x + step, x + 2 · step, ..., with 0 ≤ x < step.

At the start every second suits: x = 0, step = 1. For a new dial (r, m), the second x + step · t must leave r. This means step · t ≡ r − x (mod m). The left side and m are multiples of g, so g must divide r − x, or there is no solution. After division by g the inverse gives exactly one t from 0 to m/g − 1. All other solutions differ from it by multiples of m/g, so the new distance is step · m/g, the least common multiple.

Since t ≤ m/g − 1 and x < step, the new x is below the new step. So x stays the smallest solution.

# Wrong turns
- Multiplying the sizes even when they share factors. For 6 and 10 the pattern repeats after 30 seconds, not after 60. Later results can then miss the first alignment.
- Reducing r − x with `//` before testing divisibility. Contradictions then go unnoticed.
- Reporting "never" because no solution was found within the largest dial size.

# Interview
- Why can Python handle the size of the answer? => Its integers grow as needed. In C++ or Java the product of two 10¹² numbers already needs 128 bits.
- What if a dial starts at position s instead of 0? => Then it shows r at second t with s + t ≡ r, so use the remainder (r − s) mod m.
- When may you leave out the test for contradictions? => If all sizes have no common factors in pairs. Then there is always exactly one solution below their product.

# Edge cases
- One dial: the answer is r.
- All secret positions are 0: the answer is 0.
- A dial with a single position: it always stands right.
- Two dials of the same size with different secrets: −1.

# Bug
tag: overcounting
The sizes are multiplied although they may share factors. The distance between two solutions becomes too long, and the first alignment with a later dial is skipped.

```python
from math import gcd

def first_alignment(dials):
    x, step = 0, 1
    for r, m in dials:
        g = gcd(step, m)
        if (r - x) % g:
            return -1
        size = m // g
        t = (r - x) // g * pow(step // g, -1, size) % size
        x += step * t
        step *= m
    return x
```

# Tests
```tests
entry = "first_alignment"
examples = [
    (([(2, 5), (3, 7)],), 17, "17 leaves 2 by 5 and 3 by 7"),
    (([(1, 4), (2, 6)],), -1, "one needs an odd second, the other an even one"),
    (([(1, 6), (7, 10), (3, 4)],), 7, "sizes with common factors"),
]
edges = [(([(3, 8)],), "single"), (([(0, 4), (0, 6)],), "zeros"), (([(0, 1), (4, 9)],), "one position"), (([(1, 5), (2, 5)],), "contradiction"), (([(3, 6), (9, 10), (9, 15), (29, 60)],), "nested sizes")]
def gen(rng):
    second = rng.randint(0, 300)
    dials = []
    for _ in range(rng.randint(1, 4)):
        m = rng.randint(1, 15)
        r = second % m if rng.random() < 0.85 else rng.randrange(m)
        dials.append((r, m))
    return (dials,)
def big(rng, n):
    sizes = []
    m = 1000000
    while len(sizes) < 12:
        m -= 1
        if all(math.gcd(m, s) == 1 for s in sizes):
            sizes.append(m)
    return ([(m - 1 - i, m) for i, m in enumerate(sizes)],)
sizes = [12, 12, 12]
```
