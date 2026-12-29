---
id: ticket-digits
title: The raffle ticket
level: 1
concepts: [loops, functions]
lookalikes: [recursion, lists, dicts-sets]
tier: core
minutes: 10
signature: def ticket_value(number: int) -> int:
tell: The answer needs every digit of a number once, and the order of the digits does not matter.
transfer: false
related: [till-change]
---
# Statement
At a village raffle every ticket has a whole number on it. The value of a ticket is the sum of its digits. A ticket with number 5072 is worth 5 + 0 + 7 + 2 = 14.

Return the value of the ticket `number`.

# Constraints
- 0 ≤ number ≤ 10¹⁸

# Hints
1. You cannot ask a number for its digits by position. Which digit can you get with arithmetic alone?
2. Dividing by 10 leaves a remainder. What is the remainder of 5072? And what is the whole-number result of that division?
3. Take the last digit, add it, cut it off, and repeat until nothing is left.

# Coach
## The number has up to 19 digits. How many rounds does a loop over the digits need?
- (x) At most 19 :: One round per digit. The size of the number itself does not matter.
- ( ) Up to 10¹⁸, one for each value :: That would be counting up to the number. We only touch its digits.
- ( ) Always 19 :: Small numbers end earlier.

## What do `number % 10` and `number // 10` give for 5072?
- ( ) 5 and 72 :: That would be the first digit and the rest. Division by 10 works from the right end.
- (x) 2 and 507 :: The remainder is the last digit. The whole-number quotient is everything before it.
- ( ) 2 and 507.2 :: `/` would give 507.2. `//` drops the part after the point.

## What is true at the start of every round?
- (x) `total` holds the digits already cut off, `number` holds the ones still to come :: Together they always make up the original digit sum. When `number` is 0, `total` is the whole answer.
- ( ) `total` is the sum of the digits still in `number` :: Those are the digits you have not added yet.
- ( ) `number` has the same number of digits as before :: It loses one digit per round. That is why the loop ends.

# Brute
time: O(d) for d digits
space: O(d)
Turn the number into text and go through the characters. Each character has to become a number again before it can be added.

```python
def ticket_value(number):
    total = 0
    for ch in str(number):
        total += int(ch)
    return total
```

# Optimal
time: O(d) for d digits
space: O(1)
Stay with numbers. `% 10` reads the last digit and `// 10` removes it. The loop ends when nothing is left. For 0 it does not run at all, and the answer 0 is right.

```python
def ticket_value(number):
    total = 0
    while number > 0:
        total += number % 10
        number //= 10
    return total
```

# Idiomatic
time: O(d) for d digits
space: O(d)
The text version in one line. For short numbers this is what most Python programmers would write.

```python
def ticket_value(number):
    return sum(int(ch) for ch in str(number))
```

# Correctness
Let S be the digit sum of the original number. **Invariant:** `total` plus the digit sum of the current `number` equals S. At the start `total` is 0, so it holds. One round moves the last digit from `number` to `total`, which leaves the sum unchanged. `number` gets smaller in every round, so the loop ends with `number` equal to 0. Its digit sum is 0, therefore `total` equals S.

# Wrong turns
- Using `/` instead of `//`: the number becomes 507.2, then 50.72, and never reaches a clean end.
- Adding the characters without `int`: Python refuses to add text to a number.
- Stopping when `number < 10`: the first digit is never added.

# Interview
- What if the number can be negative? => Decide what the value of -52 means, usually 7. Take `abs(number)` first, because in Python -52 % 10 is 8.
- How would you repeat the digit sum until one digit is left? => Call it in a loop while the value is above 9. There is also a shortcut with the remainder after dividing by 9.
- Which version is faster? => For ordinary numbers they are close. For numbers with thousands of digits every `// 10` has to process the whole number, so the text version is better.

# Edge cases
- 0: the loop never runs, and the answer is 0.
- One digit: the answer is the number itself.
- Zeros inside or at the end, as in 1000: they add nothing but still have to be cut off.

# Bug
tag: off-by-one
The loop stops as soon as one digit is left, so the first digit of the ticket is never added. For 5072 it returns 9 instead of 14.

```python
def ticket_value(number):
    total = 0
    while number >= 10:
        total += number % 10
        number //= 10
    return total
```

# Tests
```tests
entry = "ticket_value"
examples = [
    ((5072,), 14, "5 + 0 + 7 + 2"),
    ((9,), 9, "a single digit"),
    ((1000,), 1, "zeros add nothing"),
]
edges = [((0,), "zero"), ((10**18,), "largest"), ((999999999999999999,), "all-equal"), ((10,), "boundary")]
def gen(rng):
    return (rng.randint(0, 10 ** rng.randint(1, 12)),)
```
