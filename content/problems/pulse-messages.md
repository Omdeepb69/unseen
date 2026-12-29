---
id: pulse-messages
title: Short and long pulses
level: 4
concepts: [matrix-power, modular, dp-1d]
lookalikes: [combinatorics, memoization, dp-knapsack]
tier: contest
minutes: 30
signature: def count_messages(seconds: int) -> int:
tell: A recurrence with constant coefficients and a tiny state, asked for a position as large as 10¹⁸.
transfer: false
related: [badge-shares]
---
# Statement
A deep-sea beacon talks with light pulses. A short pulse lasts 1 second, a long pulse lasts 2 seconds, and they follow each other without a pause. Two messages are different if their sequences of pulses differ.

Return how many different messages last **exactly** `seconds` seconds. The number can be enormous, so return it modulo 1,000,000,007. For 0 seconds there is one message: silence.

# Constraints
- 0 ≤ seconds ≤ 1,000,000,000,000,000,000

# Hints
1. Look at the last pulse of a message. What lasts the time before it?
2. This gives f(n) = f(n − 1) + f(n − 2). A loop is right, but 10¹⁸ rounds are impossible. What is the same in every round?
3. The pair (f(n − 1), f(n)) turns into (f(n), f(n − 1) + f(n)). That step is linear, so it is a 2 × 2 matrix.
4. Applying the step n times is the matrix to the power n. Powers can be computed by squaring in about log₂ n rounds.

# Coach
## Why is an ordinary loop over the seconds not enough?
- ( ) The numbers get too large :: Reducing after every addition keeps them below 1,000,000,007.
- (x) There can be 10¹⁸ rounds :: At 10,000,000 rounds a second that is over 3,000 years.
- ( ) The recurrence needs too much memory :: Two variables are enough.

## What describes the state after n seconds completely?
- (x) The two latest counts, f(n − 1) and f(n) :: The next value needs exactly these two. Earlier ones are never read again.
- ( ) The whole table f(0) to f(n) :: That would be needed for a recurrence that looks far back.
- ( ) Only f(n) :: f(n + 1) also needs f(n − 1).

## Which property allows squaring the step?
- ( ) The counts grow exponentially :: Growth does not help to skip steps.
- ( ) The modulus is prime :: No division happens, so any modulus would do.
- (x) The next state is a sum of constants times old state values :: Such steps are matrices, and chaining them is multiplication, which can be grouped freely.

# Brute
time: O(n)
space: O(1)
Every message ends in a short or in a long pulse. Without it, the rest lasts n − 1 or n − 2 seconds. So f(n) = f(n − 1) + f(n − 2), and a loop with two variables computes it.

```python
def count_messages(seconds):
    before, now = 0, 1
    for _ in range(seconds):
        before, now = now, (before + now) % 1_000_000_007
    return now
```

# Optimal
time: O(log n)
space: O(1)
One round of the loop maps (before, now) to (now, before + now). As a matrix that is `[[0, 1], [1, 1]]`. Raise it to the power n by squaring. The start is (0, 1), so the new `now` is the entry in the lower right corner.

```python
MOD = 1_000_000_007

def mul(A, B):
    (a, b), (c, d) = A
    (e, f), (g, h) = B
    return (((a * e + b * g) % MOD, (a * f + b * h) % MOD),
            ((c * e + d * g) % MOD, (c * f + d * h) % MOD))

def count_messages(seconds):
    result = ((1, 0), (0, 1))        # the step that does nothing
    step = ((0, 1), (1, 1))
    while seconds:
        if seconds & 1:
            result = mul(result, step)
        step = mul(step, step)
        seconds >>= 1
    return result[1][1]
```

# Idiomatic
time: O(log n)
space: O(log n)
Fast doubling uses two identities that follow from squaring the matrix: F(2k) = F(k)·(2F(k + 1) − F(k)) and F(2k + 1) = F(k)² + F(k + 1)². It is shorter and does fewer multiplications. The recursion is only 60 levels deep.

```python
MOD = 1_000_000_007

def count_messages(seconds):
    def pair(k):                     # F(k), F(k + 1)
        if k == 0:
            return 0, 1
        a, b = pair(k // 2)
        c = a * (2 * b - a) % MOD
        d = (a * a + b * b) % MOD
        return (d, (c + d) % MOD) if k % 2 else (c, d)
    return pair(seconds)[1]
```

# Correctness
**Recurrence.** Split all messages of n ≥ 2 seconds by their last pulse. Removing a short one gives every message of n − 1 seconds exactly once. Removing a long one gives every message of n − 2 seconds exactly once. The groups do not overlap.

**Power.** Let M be the step matrix. The loop keeps this invariant: `result · stepᵉ` equals Mⁿ, where e is the remaining value of `seconds`. If e is odd, one factor moves from the power into `result`. Squaring `step` while halving e changes nothing. At e = 0, `result` is Mⁿ. The state after n steps from (0, 1) is the second column of Mⁿ, and its lower entry is f(n).

# Wrong turns
- Counting by the number of long pulses: the sum of C(n − k, k) over all k is right, but it has up to n/2 terms.
- Using floating point with the golden ratio. From about n = 70 the rounding errors reach whole units, and a remainder needs every digit.
- Reducing `seconds` modulo 1,000,000,007. The exponent counts steps and cannot be reduced like that. For n = 1,000,000,007 you would answer 1.

# Interview
- What if there are three pulse lengths, 1, 2 and 5 seconds? => The state holds the last five counts, so the matrix is 5 × 5. The first row collects the terms, the others shift values along.
- What if two long pulses may not follow each other? => Add the kind of the last pulse to the state. The step stays linear.
- When would you keep the loop? => Up to about ten million seconds. It is clearer and fast enough.

# Edge cases
- 0 seconds: one message, the empty one.
- 1 second: one message.
- An answer that is reduced for the first time, near n = 44.
- n = 10¹⁸, which needs 60 rounds.

# Bug
tag: wrong-init
The product starts with a matrix full of ones instead of the identity. That is like starting a power of numbers with 2 instead of 1: an extra factor remains in the result.

```python
MOD = 1_000_000_007

def count_messages(seconds):
    def mul(A, B):
        return [[sum(A[i][k] * B[k][j] for k in (0, 1)) % MOD
                 for j in (0, 1)] for i in (0, 1)]
    result = [[1, 1], [1, 1]]
    step = [[0, 1], [1, 1]]
    while seconds:
        if seconds & 1:
            result = mul(result, step)
        step = mul(step, step)
        seconds >>= 1
    return result[1][1]
```

# Tests
```tests
entry = "count_messages"
examples = [
    ((3,), 3, "short-short-short, short-long, long-short"),
    ((4,), 5, "one with four short, three with one long, one with two long"),
    ((0,), 1, "only silence"),
]
edges = [((1,), "single"), ((2,), "boundary"), ((44,), "first reduction"), ((90,), "beyond the modulus")]
def gen(rng): return (rng.randint(0, 300),)
def big(rng, n): return (n - rng.randint(0, 1000),)
sizes = [10**6, 10**12, 10**18]
```
