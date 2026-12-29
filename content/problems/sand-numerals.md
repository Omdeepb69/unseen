---
id: sand-numerals
title: Numbers in the sand
level: 2
concepts: [strings, dicts-sets]
lookalikes: [stacks, sort-keys, recursion]
tier: interview
minutes: 18
signature: def read_number(signs: str, values: dict[str, int]) -> int:
tell: Whether a sign counts plus or minus depends only on the sign directly after it.
transfer: false
related: [ticket-digits, loom-runs]
---
# Statement
Explorers find numbers scratched into a dune. Each sign has a fixed value, given in `values`. The number is the sum of its signs, with one exception: a sign that stands **directly before a sign of greater value** is subtracted and not added.

With `s` = 1, `r` = 5 and `m` = 10, the text `mms` means 21, and `msm` means 10 - 1 + 10 = 19.

Return the number written as `signs`.

# Constraints
- 0 ≤ len(signs) ≤ 500,000
- Every sign in the text occurs in `values`
- 1 ≤ values[sign] ≤ 1,000,000, all different

# Hints
1. Read `msm` aloud, sign by sign. At which moment do you know whether `s` counts plus or minus?
2. What does the last sign always count as, and why?
3. For each position, compare its value with the value of the next one, if there is a next one.

# Coach
## What do you need to know to decide the direction of one sign?
- ( ) The largest value in the whole text :: A larger sign far away changes nothing. The rule says "directly before".
- (x) Its own value and that of the sign directly after it :: Everything else is irrelevant, so a single pass with a look at one neighbour is enough.
- ( ) The sum so far :: The sum plays no part in the rule.

## What is the value of `ss` with s = 1?
- (x) 2 :: Only a strictly greater sign turns the direction around.
- ( ) 0 :: That would subtract the first s. But the next sign is equal and not greater.
- ( ) It is not a valid number :: The rule covers every sequence of signs.

## The loop looks at `signs[i + 1]`. Where does it need care?
- (x) At the last sign, which has no neighbour on its right :: It is always added, because there is no greater sign after it.
- ( ) At the first sign :: It has a neighbour on its right like all others, unless it is also the last.
- ( ) Nowhere, Python returns 0 there :: Reading past the end raises an IndexError.

# Brute
time: O(n²)
space: O(n)
Read the first sign, decide with the help of the second, then cut the first one off and start again with the shorter text. The logic is right. Each cut copies the whole rest, and for 500,000 signs that adds up to about 125,000,000,000 copied characters.

```python
def read_number(signs, values):
    total = 0
    while signs:
        value = values[signs[0]]
        rest = signs[1:]
        if rest and values[rest[0]] > value:
            total -= value
        else:
            total += value
        signs = rest
    return total
```

# Optimal
time: O(n)
space: O(1)
Go through the positions without cutting anything. The test `i + 1 < len(signs)` comes first, so the neighbour is read only if it exists.

```python
def read_number(signs, values):
    total = 0
    for i in range(len(signs)):
        value = values[signs[i]]
        if i + 1 < len(signs) and values[signs[i + 1]] > value:
            total -= value
        else:
            total += value
    return total
```

# Idiomatic
time: O(n)
space: O(1)
Read from right to left and remember the value seen before. Now the neighbour on the right is always known, and the start value 0 takes care of the last sign.

```python
def read_number(signs, values):
    total = after = 0
    for sign in reversed(signs):
        value = values[sign]
        total += -value if value < after else value
        after = value
    return total
```

# Correctness
The statement defines the number as a sum with one term per sign. The term of a sign is minus its value if a greater sign follows directly, and plus its value otherwise. The loop visits each position once and adds exactly this term. For the last sign there is no following sign, so the exception cannot apply, and the first half of the condition is false. The sum is therefore the number as defined.

# Wrong turns
- Using `>=`: equal neighbours cancel out, and `ss` becomes 0.
- Comparing with the sign before instead of the one after. Then the correction has to be made later, by taking off twice the earlier value.
- Reading `signs[i + 1]` without a check. The last sign causes an IndexError.

# Interview
- How would you write the number 1994 in such a system? => Go from the largest value down, take each as often as it fits, and treat pairs such as `sr` as extra signs with their own value, here 4.
- How do you recognise a text that no careful writer would produce, such as `ssr`? => Read it, write the result in the standard way, and compare. If the texts differ, it was not standard.
- What if signs may consist of two characters? => Split the text into signs first, then apply the same loop to the list. Keep reading and evaluating separate.

# Edge cases
- An empty text: 0.
- One sign: its value.
- Only equal signs: nothing is subtracted.
- Rising values such as `srm`: 10 - 5 - 1 = 4, because both s and r stand directly before a greater sign.

# Bug
tag: wrong-comparison
The test uses `>=`, so a sign followed by an equal one is subtracted. `mm` gives 0 instead of 20. "Greater" leaves out equality.

```python
def read_number(signs, values):
    total = 0
    for i in range(len(signs)):
        value = values[signs[i]]
        if i + 1 < len(signs) and values[signs[i + 1]] >= value:
            total -= value
        else:
            total += value
    return total
```

# Tests
```tests
entry = "read_number"
examples = [
    (("msm", {"s": 1, "r": 5, "m": 10}), 19, "10 - 1 + 10"),
    (("tmsr", {"s": 1, "r": 5, "m": 10, "t": 50}), 64, "50 + 10 - 1 + 5"),
    (("ss", {"s": 1}), 2, "equal signs are added"),
]
edges = [(("", {"s": 1}), "empty"), (("r", {"r": 5}), "single"), (("srm", {"s": 1, "r": 5, "m": 10}), "rising"), (("mrs", {"s": 1, "r": 5, "m": 10}), "falling")]
def gen(rng):
    values = {"s": 1, "r": 5, "m": 10, "t": 50}
    return ("".join(rng.choice("srmt") for _ in range(rng.randint(0, 9))), values)
def big(rng, n):
    return ("".join(rng.choice("srmt") for _ in range(n)), {"s": 1, "r": 5, "m": 10, "t": 50})
sizes = [50000, 150000, 500000]
```
