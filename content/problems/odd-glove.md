---
id: odd-glove
title: The odd glove
level: 1
concepts: [bits]
lookalikes: [sliding-window, binary-search, two-pointers]
tier: interview
minutes: 12
signature: def odd_glove(gloves: list[int]) -> int:
tell: Everything comes in pairs except one item, and you are asked to use almost no memory.
transfer: false
related: [lamp-panel]
---
# Statement
A box holds gloves. Each glove carries the number of its pair, so a complete pair shows the same number twice. One glove has lost its partner.

Return the number of the glove without a partner. The gloves lie in the box in no particular order.

Aim for a single pass and constant extra memory.

# Constraints
- 1 ≤ len(gloves) ≤ 200,000, and the length is odd
- 0 ≤ gloves[i] ≤ 1,000,000,000
- Exactly one number occurs once, every other number occurs exactly twice

# Hints
1. If you could remove each complete pair the moment you see it, what would be left?
2. A set can do that: add a number the first time, remove it the second time. How much memory can that take?
3. You need an operation that undoes itself when it is applied twice with the same value, in any order.
4. x ^ x is 0 and x ^ 0 is x. Combine all numbers with xor and the pairs cancel.

# Coach
## Counting each number with `gloves.count(x)` is correct. Is it fast enough for 200,000 gloves?
- (x) No, each count reads the whole list :: 200,000 × 200,000 = 40 billion comparisons. The loop hides inside `count`.
- ( ) Yes, `count` is a built-in :: Built-in means a smaller constant, not fewer comparisons.
- ( ) Yes, it stops once the glove is found :: Only if the odd glove is near the front. In the worst case it is the last one.

## Which property of the input can you exploit?
- ( ) The numbers are at most a billion :: That rules out a list with one place per number. It does not help.
- (x) Every other number occurs exactly twice :: "Exactly twice" lets pairs cancel. With "at least twice" they would not.
- ( ) The length is odd :: That follows from the pairs. It adds nothing new.

## What does the running xor contain after some of the gloves?
- ( ) The number of open pairs :: A count cannot tell you *which* glove is alone.
- ( ) The last glove seen :: Only after the first step. Later steps mix in the others.
- (x) The xor of all gloves whose partner has not been seen yet :: Complete pairs have cancelled. At the end only one glove is open, so the value is its number.

# Brute
time: O(n²)
space: O(1)
For each glove, count how often its number occurs in the box. Return the one that occurs once. Every count reads the entire list.

```python
def odd_glove(gloves):
    for g in gloves:
        if gloves.count(g) == 1:
            return g
```

# Optimal
time: O(n)
space: O(1)
Start with 0 and xor every number into it. Xor compares binary digits: equal digits give 0, different digits give 1. A number combined with itself is therefore 0, and since the order does not matter, each pair disappears wherever its two gloves lie. What remains is the single glove.

```python
def odd_glove(gloves):
    rest = 0
    for g in gloves:
        rest ^= g        # a second equal number cancels the first
    return rest
```

# Idiomatic
time: O(n)
space: O(1)
`functools.reduce` folds the list with one operator. It is short, and it moves the loop into C.

```python
from functools import reduce
from operator import xor

def odd_glove(gloves):
    return reduce(xor, gloves)
```

# Correctness
Xor is commutative and associative, so the numbers may be rearranged without changing the result. Put equal numbers next to each other. Each pair gives x ^ x = 0, and 0 changes nothing. The single number s remains: 0 ^ 0 ^ ... ^ s = s.

# Wrong turns
- Adding and subtracting alternately. It works only if partners happen to be at an even and an odd position. For [1, 2, 1] the result is 1 − 2 + 1 = 0.
- Sorting and comparing neighbours. Correct, but O(n log n), and it changes the box or copies it.
- Using `|` instead of `^`. A digit that was set never disappears: [1, 2, 1] gives 3.

# Interview
- What if all other numbers occur three times? => Xor no longer cancels them. Count the ones in each binary place modulo 3 and rebuild the number from the remainders.
- What if two gloves are single? => The xor of everything is a ^ b, which is not 0. Pick a place where it has a 1, split the numbers into two groups by that digit, and xor each group.
- Does it work with negative numbers? => Yes. Python treats them as endless leading ones, and equal values still cancel.

# Edge cases
- One glove only
- The single glove is number 0: the result 0 is then a real answer
- The single glove is first or last

# Bug
tag: wrong-init
The running value starts at the first glove, and the loop then visits that glove again. It cancels itself, so the answer is missing one number.

```python
def odd_glove(gloves):
    rest = gloves[0]
    for g in gloves:
        rest ^= g
    return rest
```

# Tests
```tests
entry = "odd_glove"
examples = [
    (([4, 9, 4],), 9, "Both 4s form a pair."),
    (([7, 3, 5, 3, 7],), 5, "3 and 7 are complete, wherever their partners lie."),
]
edges = [(([6],), "single"), (([0, 8, 8],), "zero"), (([1, 1, 2, 2, 1000000000],), "last"), (([12, 5, 5, 9, 9],), "first")]
def gen(rng):
    k = rng.randint(0, 5)
    xs = rng.sample(range(12), k + 1)
    box = xs[:k] * 2 + [xs[k]]
    rng.shuffle(box)
    return (box,)
def big(rng, n):
    xs = rng.sample(range(10**9), n // 2 + 1)
    return (xs[:-1] + xs[:-1] + [xs[-1]],)
sizes = [4000, 16000, 50000]
```
