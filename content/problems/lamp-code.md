---
id: lamp-code
title: Lamp code
level: 3
concepts: [dp-1d, dp-transitions]
lookalikes: [backtracking, greedy, two-pointers]
tier: interview
minutes: 25
signature: def lamp_code(signal: str) -> int:
tell: Count the ways to split a string into short pieces, where only the length of the last piece is a real choice.
transfer: false
related: [lost-spaces, gallery-steps]
---
# Statement
Two lighthouses exchange messages. Each letter is sent as its place in the alphabet: A is `1`, B is `2`, up to Z, which is `26`. The numbers are sent without gaps and never with a leading zero.

The signal `12` could be `AB` (1, 2) or `L` (12). Given the string of digits `signal`, return how many different messages it could stand for. Return 0 if it cannot be a message at all.

# Constraints
- 1 ≤ len(signal) ≤ 2,000
- `signal` contains only the digits 0 to 9
- The result can be very large. Python integers can hold it.

# Hints
1. The last letter of the message uses how many digits? List the possibilities.
2. If the last letter is one digit, that digit must not be 0. If it uses two digits, which numbers are allowed?
3. `ways(i)` is the number of messages for the first i digits. Add `ways(i - 1)` and `ways(i - 2)`, but only where the last piece is valid.
4. The empty signal has one message. Look closely at "10", "30" and "06".

# Coach
## The signal ends in ...3 0. How can the last letter be read?
- ( ) As 0 or as 30 :: Letters are numbered 1 to 26. Neither 0 nor 30 exists.
- ( ) As 3, ignoring the 0 :: Every digit belongs to a letter. Nothing may be ignored.
- (x) Not at all :: A 0 can only be the second digit of 10 or 20. Once this is impossible, the whole signal is.

## Why is a two-digit piece like "06" not allowed?
- (x) The letter F is sent as 6, never as 06 :: The statement excludes leading zeros. So a two-digit piece must be between 10 and 26, not between 1 and 26.
- ( ) Because the number is larger than 26 :: As a number it is 6. The limit on top is not the problem.
- ( ) It is allowed and means F :: Then "06" would have a message, although its first digit starts no letter.

## Two different readings have used the first 5 digits. What must be known about them?
- ( ) The letters found so far :: They do not limit what comes next.
- (x) Only that 5 digits are used :: All readings that end here continue in the same ways, so they are counted together.
- ( ) Whether the last piece had one or two digits :: The next piece may have either length in any case.

# Brute
time: O(2ⁿ)
space: O(n)
Read one or two digits from the front and count the rest recursively. A signal of ones makes both options possible everywhere, so the calls grow like Fibonacci numbers.

```python
def lamp_code(signal):
    def ways(i):
        if i == len(signal):
            return 1
        if signal[i] == "0":
            return 0
        total = ways(i + 1)
        if i + 1 < len(signal) and int(signal[i:i + 2]) <= 26:
            total += ways(i + 2)
        return total
    return ways(0)
```

# Optimal
time: O(n) additions
space: O(1) numbers
Only the last two counts are needed. For each digit, start with 0 and add the count one digit back if the digit is a letter on its own, and the count two digits back if the last two digits form 10 to 26.

```python
def lamp_code(signal):
    two_back, one_back = 0, 1        # before the first digit
    previous = ""
    for digit in signal:
        here = 0
        if digit != "0":
            here += one_back
        if "10" <= previous + digit <= "26" and previous:
            here += two_back
        two_back, one_back = one_back, here
        previous = digit
    return one_back
```

# Idiomatic
time: O(n) additions
space: O(n) numbers
A table with a dictionary of valid pieces. The rules sit in one place, and every piece length is treated in the same way.

```python
LETTERS = {str(n) for n in range(1, 27)}

def lamp_code(signal):
    ways = [1]
    for i in range(1, len(signal) + 1):
        ways.append(sum(ways[i - size] for size in (1, 2)
                        if size <= i and signal[i - size:i] in LETTERS))
    return ways[-1]
```

# Correctness
Induction over the number of digits. The empty signal has exactly one message, the empty one. For i > 0, every message for the first i digits has exactly one last letter, and it uses one or two digits. If it uses one, the digit is 1 to 9 and the rest is a message for i − 1 digits. If it uses two, they form a number from 10 to 26 and the rest is a message for i − 2 digits. The two groups are disjoint, and every combination of a valid rest and a valid last piece is a message. So the sum is exact.

# Wrong turns
- Testing `int(piece) <= 26` only. Then "06" counts as F, and "06" gets a message.
- Treating 0 as an invalid digit and returning 0 at once. "10" is the letter J.
- Starting with `ways[0] = 0`. All sums stay 0.

# Interview
- What if some digits were not received and appear as `*`? => Multiply: a `*` alone can be 9 digits. For pairs, count how many digits fit. The recurrence stays the same with weights.
- How would you list the messages? => Backtracking, or walk through the table. The number of messages can be exponential.
- What if the alphabet had 200 letters? => The last piece can have three digits, so each cell adds up to three earlier cells.

# Edge cases
- The signal starts with 0: no message.
- A 0 after 1 or 2 forces a two-digit letter.
- Two zeros in a row: no message.
- One digit from 1 to 9: one message.

# Bug
tag: boundary
The two-digit piece is only checked against 26. A piece like "06" becomes the number 6 and passes, so signals with zeros in the wrong places receive messages they do not have.

```python
def lamp_code(signal):
    ways = [1] + [0] * len(signal)
    for i in range(1, len(signal) + 1):
        if signal[i - 1] != "0":
            ways[i] += ways[i - 1]
        if i >= 2 and int(signal[i - 2:i]) <= 26:
            ways[i] += ways[i - 2]
    return ways[-1]
```

# Tests
```tests
entry = "lamp_code"
examples = [
    (("12",), 2, "AB or L"),
    (("2263",), 3, "2 2 6 3, 22 6 3 and 2 26 3. The pair 63 is too large."),
    (("106",), 1, "10 then 6. The piece 06 does not exist."),
]
edges = [(("0",), "zero"), (("7",), "single"), (("06",), "leading-zero"), (("30",), "impossible"), (("100",), "double-zero"), (("27",), "boundary"), (("1111111",), "all-equal")]
def gen(rng):
    return ("".join(rng.choice("0112236") for _ in range(rng.randint(1, 9))),)
def big(rng, n):
    return ("".join(rng.choice("12") for _ in range(n)),)
sizes = [36, 300, 2000]
```
