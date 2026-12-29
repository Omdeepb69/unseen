---
id: lamp-panel
title: Testing the lamp panel
level: 2
concepts: [bits, dp-1d]
lookalikes: [combinatorics, prefix-sums, binary-search]
tier: interview
minutes: 18
signature: def lamp_panel(n: int) -> list[int]:
tell: You need the number of ones for every number up to n, and each number is an older one with a single digit added.
transfer: false
related: [odd-glove]
brute_ok: true
---
# Statement
A panel shows whole numbers in binary with a row of lamps. A lamp is on where the binary form has a 1. The number 6 is 110, so it lights 2 lamps.

For a test, the panel counts from 0 up to `n`. Return a list with `n + 1` entries. Entry `i` is the number of lamps that are on while the panel shows `i`.

Aim for a constant amount of work per number.

# Constraints
- 0 ≤ n ≤ 1,000,000

# Hints
1. Write 0 to 15 in binary, one below the other. Which parts repeat?
2. Cover the last digit of 13 (1101). Which number do you see, and have you counted its lamps before?
3. Removing the last digit is `i >> 1` or `i // 2`. That number is smaller than i, so its count is in the list already.
4. The count for i is the count for i // 2, plus 1 if i is odd.

# Coach
## Counting the ones of each number digit by digit costs how much in total?
- ( ) O(n²) :: A number i has only about log₂ i digits, not i digits.
- (x) O(n log n) :: About 20 digits for each of a million numbers, so 20 million steps. Noticeable, but not hopeless.
- ( ) O(n) :: That is the goal. Digit by digit you pay up to 20 steps per number.

## Where is the repeated work?
- (x) The leading digits of i were counted before, as a smaller number :: 1101 without its last digit is 110. That is 6, and its count is known.
- ( ) Even numbers never need counting :: They have ones as well: 6 is 110.
- ( ) Neighbouring numbers differ by one lamp :: 7 is 111 and 8 is 1000. All four lamps change.

## In which order must the list be filled?
- ( ) Any order :: Entry i needs entry i // 2 to be there already.
- ( ) From n down to 0 :: Then the smaller entries would still be missing.
- (x) From 0 upwards :: i // 2 is smaller than i for every i ≥ 1, and entry 0 is 0.

# Brute
time: O(n log n)
space: O(1) beyond the output
Take each number on its own. Look at the last digit, drop it, and repeat until nothing is left. Every number starts from the beginning, although its leading digits were already counted earlier.

```python
def lamp_panel(n):
    result = []
    for i in range(n + 1):
        lamps = 0
        while i:
            lamps += i & 1
            i >>= 1
        result.append(lamps)
    return result
```

# Optimal
time: O(n)
space: O(1) beyond the output
Split i into its last digit and the rest. The rest is the number i // 2, which is smaller, so its count is already in the list. The last digit adds 1 if i is odd. One look-up and one addition per number.

```python
def lamp_panel(n):
    lamps = [0] * (n + 1)
    for i in range(1, n + 1):
        lamps[i] = lamps[i >> 1] + (i & 1)
    return lamps
```

# Idiomatic
time: O(n log n) in theory, fast in practice
space: O(1) beyond the output
Whole numbers can count their own ones. `bit_count` works on many digits at once in C, so for numbers of this size it behaves like a constant.

```python
def lamp_panel(n):
    return [i.bit_count() for i in range(n + 1)]
```

# Correctness
Induction on i. Entry 0 is 0, which is right. For i ≥ 1, the binary form of i is the form of i // 2 with the digit i mod 2 appended. So the number of ones in i equals the ones in i // 2 plus that digit. Because i // 2 < i, its entry was computed earlier and is correct by assumption.

# Wrong turns
- Using `lamps[i - 1] + 1`. From 7 to 8 the count falls from 3 to 1.
- Forgetting the brackets: `lamps[i >> 1] + i & 1` means `(lamps[i >> 1] + i) & 1` and gives only 0 or 1.
- Returning n entries instead of n + 1. The number n itself is shown too.

# Interview
- Find another recurrence. => `lamps[i] = lamps[i & (i - 1)] + 1` for i ≥ 1. It removes the lowest 1 instead of the last digit.
- What if only the total for 0 to n is wanted and n is 10¹⁵? => Count per place. The lamp at place p repeats with period 2ᵖ⁺¹ and is on for half of it, so each place needs one formula: O(log n) in total.
- Is this dynamic programming? => Yes, the smallest kind: each answer is built from one earlier answer.

# Edge cases
- n = 0: the list is [0]
- n is a power of two: the last entry is 1
- n is one less than a power of two: the last entry is the number of digits

# Bug
tag: wrong-order
In Python, `+` binds tighter than `&`. The line adds i first and then keeps only the last digit of the sum.

```python
def lamp_panel(n):
    lamps = [0] * (n + 1)
    for i in range(1, n + 1):
        lamps[i] = lamps[i >> 1] + i & 1
    return lamps
```

# Tests
```tests
entry = "lamp_panel"
examples = [
    ((5,), [0, 1, 1, 2, 1, 2], "0, 1, 10, 11, 100, 101 in binary"),
    ((2,), [0, 1, 1], "2 is 10: one lamp"),
]
edges = [((0,), "zero"), ((1,), "single"), ((8,), "power of two"), ((15,), "all lamps on")]
def gen(rng):
    return (rng.randint(0, 80),)
def big(rng, n):
    return (n,)
sizes = [20000, 80000, 300000]
```
