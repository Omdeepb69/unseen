---
id: cell-growth
title: A counter that overflows
level: 3
concepts: [number-theory, recurrences, logarithms]
lookalikes: [dp-1d, prefix-sums, combinatorics]
tier: interview
minutes: 22
signature: def cell_growth(factor: int, hours: int, limit: int) -> int:
tell: The same multiplication is repeated up to 10¹⁸ times and only a remainder is wanted.
transfer: false
related: [shelf-zeros]
---
# Statement
A culture starts with 1 cell. Every hour the number of cells is multiplied by `factor`.

The lab's counter shows values from 0 to `limit - 1`. When it would reach `limit`, it starts again at 0, as a clock does at midnight.

Return what the counter shows after `hours` hours. Do not use Python's three-argument `pow`: the point is to build it.

# Constraints
- 0 ≤ factor ≤ 1,000,000,000
- 0 ≤ hours ≤ 1,000,000,000,000,000,000
- 1 ≤ limit ≤ 1,000,000,000

# Hints
1. The counter shows a remainder. When may you reduce to a remainder during a chain of multiplications?
2. You know the value after 10 hours. How do you get the value after 20 hours with a single multiplication?
3. Squaring doubles the number of hours. What do you do when `hours` is odd?
4. Write `hours` in binary. For each 1 at place i, multiply the result by factor to the power 2ⁱ. These powers come from repeated squaring.

# Coach
## `hours` can be 10¹⁸. What does that say about the solution?
- ( ) O(hours) is enough if each step is light :: At 10 million steps per second that takes about 3,000 years.
- (x) It must be about O(log hours) :: Only 60 halvings lead from 10¹⁸ to 1. A limit this large always asks for halving or a formula.
- ( ) It must be O(√hours) :: That would be a billion steps, around 100 seconds.

## Why take the remainder after every multiplication?
- (x) The result stays the same and the numbers stay small :: (a · b) mod m depends only on a mod m and b mod m. Without it the number would have billions of digits.
- ( ) Python integers would overflow otherwise :: They do not overflow. They grow, and get slower and slower.
- ( ) It is needed only once at the end :: Correct in theory, but the full power would not fit into any memory.

## How do you get factor¹³ from repeated squares?
- ( ) factor⁸ · factor⁵ :: 5 is not a power of two, so repeated squaring never produces it.
- ( ) (factor⁶)² :: That is factor¹². One multiplication is missing.
- (x) factor⁸ · factor⁴ · factor¹ :: 13 is 1101 in binary. The ones say which squares to use.

# Brute
time: O(hours)
space: O(1)
Multiply once per hour and reduce each time. The numbers stay small, but the number of rounds is the number of hours.

```python
def cell_growth(factor, hours, limit):
    cells = 1 % limit
    for _ in range(hours):
        cells = cells * factor % limit
    return cells
```

# Optimal
time: O(log hours)
space: O(1)
Read `hours` as a binary number, from the lowest digit. `power` is factor¹, factor², factor⁴, factor⁸ and so on: each round squares it. If the current digit of `hours` is 1, this power belongs to the product. At most 60 rounds are needed.

```python
def cell_growth(factor, hours, limit):
    result = 1 % limit
    power = factor % limit
    while hours:
        if hours & 1:                    # this square is needed
            result = result * power % limit
        power = power * power % limit    # factor^1, ^2, ^4, ...
        hours >>= 1
    return result
```

# Idiomatic
time: O(log hours)
space: O(log hours)
The recursive form is close to the way you would explain it: compute half of the hours, square it, and repair an odd number. It makes one recursive call and stores its result.

```python
def cell_growth(factor, hours, limit):
    if hours == 0:
        return 1 % limit
    half = cell_growth(factor, hours // 2, limit)
    result = half * half % limit
    return result * factor % limit if hours % 2 else result
```

# Correctness
**Invariant.** Before each round, result · power^hours (mod limit) equals the wanted value, where `hours` is the part not yet processed.

At the start it is 1 · factor^hours. If `hours` is odd, one `power` moves from the power into the result, which keeps the product. The remaining even exponent 2k satisfies power^(2k) = (power²)^k, and that is the squaring and halving. When `hours` is 0, the product is `result` itself. `hours` at least halves each round, so the loop ends.

# Wrong turns
- Calling the recursion twice, `f(h // 2) * f(h // 2)`. The answer is right, but the work is O(hours) again.
- Looking for a cycle of remainders. It exists, but it can be up to `limit` long, which is a billion.
- Returning 1 for zero hours without a remainder. With `limit` 1 the counter can only show 0.

# Interview
- Where else does this trick work? => For anything with an associative multiplication: matrices (Fibonacci numbers in O(log n)), repeating a string, applying a permutation n times.
- How many multiplications does it need for hours = 10¹⁸? => At most 60 squarings and 60 multiplications, two per binary digit.
- Python has `pow(factor, hours, limit)`. Would you use it? => In real code, yes. It runs the same idea in C.

# Edge cases
- hours = 0: any number to the power 0 is 1, also for factor 0
- limit = 1: the counter always shows 0
- factor is a multiple of limit: 0 from the first hour on
- hours is a power of two: only the last round multiplies

# Bug
tag: wrong-order
The square is computed before the current digit is used. So every power in the product is one step too large: a single hour multiplies by factor² instead of factor.

```python
def cell_growth(factor, hours, limit):
    result = 1 % limit
    power = factor % limit
    while hours:
        power = power * power % limit
        if hours & 1:
            result = result * power % limit
        hours >>= 1
    return result
```

# Tests
```tests
entry = "cell_growth"
examples = [
    ((3, 4, 50), 31, "3 x 3 x 3 x 3 = 81, and 81 - 50 = 31"),
    ((2, 10, 1000), 24, "1024 passes 1000 once"),
    ((5, 0, 7), 1, "No hour has passed."),
]
edges = [((9, 0, 1), "limit one"), ((0, 0, 5), "zero to the zero"), ((0, 3, 5), "zero factor"), ((10, 1, 10), "multiple of limit"), ((7, 13, 1000000000), "odd hours"), ((2, 16, 65537), "power of two")]
def gen(rng):
    return (rng.randint(0, 12), rng.randint(0, 40), rng.randint(1, 60))
def big(rng, n):
    return (rng.randint(10**8, 10**9), n, 10**9 - 1)
sizes = [100000, 10000000, 1000000000000000]
```
