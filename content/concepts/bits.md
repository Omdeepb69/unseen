---
id: bits
claim: A whole number is a row of switches, and one machine step can work on all of them at once.
minutes: 24
---
## say: Eight switches in one number
A lamp controller has 8 lamps, each on or off. You could store a list of 8 booleans. Or one number.

In decimal, 205 means 2·100 + 0·10 + 5·1. In binary the places are worth 128, 64, 32, 16, 8, 4, 2, 1, and each digit is 0 or 1:

```python
#  128 64 32 16  8  4  2  1
#    1  1  0  0  1  1  0  1   = 205
```

Read as lamps, from the right: lamp 0 on, lamp 1 off, lamp 2 on, lamp 3 on. Places are counted from the right, starting at 0. Place i is worth 2ⁱ.

## run: Look at the switches
`bin` shows the binary form, and `f"{n:08b}"` fills it up to 8 places. Try a few numbers, among them 255 and 256.

```python
for n in [5, 6, 7, 8, 205]:
    print(n, bin(n), f"{n:08b}")
print(0b1101, int("1101", 2))
```

## say: Four ways to combine
Write two numbers above each other and combine the digits of each column.

- `a & b` (and): 1 where **both** have a 1
- `a | b` (or): 1 where **at least one** has a 1
- `a ^ b` (xor): 1 where they **differ**
- `~a` (not): flips every place

Two more move the whole row. `a << k` shifts left by k places, which multiplies by 2ᵏ. `a >> k` shifts right and drops the k lowest digits, which is `a // 2**k`.

There is no carrying between columns. That is the whole difference from addition.

## predict: Column by column
Write 12 and 10 in binary first: 1100 and 1010.

```python
print(12 & 10, 12 | 10, 12 ^ 10)
```

- ( ) 8 22 6 :: `|` is not addition. In the column worth 8, both have a 1, and the result has one 1, no carry.
- ( ) 10 12 2 :: `&` and `|` are not min and max. They work on columns.
- (x) 8 14 6 :: 1000 where both agree on 1, 1110 where at least one has it, 0110 where they differ.

## say: One switch at a time
`1 << i` is a number with a single 1, at place i. Such a helper is called a **mask**. With it you can handle one switch and leave the others alone.

- Is it on? `(n >> i) & 1`
- Turn on: `n | (1 << i)`
- Turn off: `n & ~(1 << i)`
- Toggle: `n ^ (1 << i)`

These four lines are most of what you need. Read them as "or with 1 sets, and with 0 clears, xor with 1 flips".

## fill: The lamp controller
`state` is a number whose place i is lamp i. Apply the presses: `("on", i)`, `("off", i)` or `("flip", i)`. Return the new state.

- hint: Build the mask first. It has a single 1 at place i.
- hint: Turning off needs a mask with 1 everywhere except at place i.

```python
def apply(state, presses):
    for action, i in presses:
        mask = ___
        if action == "on":
            state = state | mask
        elif action == "off":
            state = state & ___
        else:
            state = state ___ mask
    return state
```

```tests
entry = "apply"
cases = [((0, [("on", 0), ("on", 3)]), 9), ((9, [("off", 3)]), 1), ((1, [("off", 3)]), 1, "already off"), ((5, [("flip", 0), ("flip", 1)]), 6), ((7, []), 7, "nothing pressed"), ((0, [("on", 40)]), 1099511627776, "a far lamp")]
```

```solution
def apply(state, presses):
    for action, i in presses:
        mask = 1 << i
        if action == "on":
            state = state | mask
        elif action == "off":
            state = state & ~mask
        else:
            state = state ^ mask
    return state
```

## watch: Remove the lowest 1
Subtracting 1 turns the lowest 1 into 0 and all zeros behind it into 1: 1100 − 1 = 1011. An `&` with the original wipes all of that out. Follow `n` until it is 0.

```python
def count_ones(n):
    count = 0
    while n:
        n = n & (n - 1)     # clears the lowest 1
        count += 1
    return count

print(count_ones(44))
```

## quiz: A test for powers of two
Which test is `True` for 1, 2, 4, 8, ... and for nothing else?

- (x) `n > 0 and n & (n - 1) == 0` :: A power of two has a single 1. Removing the lowest 1 leaves nothing. The first half excludes 0.
- ( ) `n & (n - 1) == 0` :: Almost. 0 also passes, and 0 is not a power of two.
- ( ) `n % 2 == 0` :: That is only "even". 6 passes, and 1 fails.
- ( ) `n & 1 == 0` :: This looks at the lowest place, so it tests for even numbers too.

## say: What xor forgets
Xor has three properties that make it special:

- x ^ x = 0: a number cancels itself
- x ^ 0 = x: zero changes nothing
- the order does not matter

So if you xor a whole pile of numbers, everything that occurs **twice** disappears, wherever it stands. You keep one running number instead of a set of all you have seen: O(1) space.

It has a limit. Xor only remembers whether something occurred an odd or an even number of times. "Which number occurs three times?" needs another idea.

## key: Xor is a toggle
Applying the same value twice brings you back. Anything that comes in pairs cancels, and what remains is what had no partner.

## order: The missing ticket
Tickets 0 to n were printed and one is missing. Xor all numbers that should be there with all that are. Every present ticket cancels. It prints 3.

```python
def missing(tickets):
    rest = len(tickets)
    for i, t in enumerate(tickets):
        rest ^= i
        rest ^= t
    return rest
print(missing([4, 0, 2, 1]))
```

```distract
        rest |= i
    rest = 0
```

## quiz: Brackets matter
Why does `if n & 1 == 0` do what you expect in Python, while the same text in C does something else?

- (x) In Python `&` binds tighter than `==`, in C it is the other way round :: C reads `n & (1 == 0)`, which is always 0. When in doubt, write the brackets.
- ( ) C has no `&` for numbers :: It has the same operator with the same meaning.
- ( ) Python converts the comparison to a string :: No conversion takes place. Only the grouping differs.

## fix: Count the lit lamps
This counts the 1s of `n` from right to left. For some numbers it stops too early.

- hint: Try n = 5, binary 101. At which place does the loop end?
- hint: A 0 in the middle does not mean that no 1 follows. When is really nothing left?

```python
def lit(n):
    count = 0
    while n & 1:
        count += 1
        n >>= 1
    return count
```

```tests
entry = "lit"
cases = [((7,), 3), ((5,), 2, "gap in the middle"), ((8,), 1, "zeros first"), ((0,), 0, "all off"), ((1023,), 10), ((2**60,), 1, "large")]
```

```solution
def lit(n):
    count = 0
    while n:
        count += n & 1
        n >>= 1
    return count
```

## say: Negative numbers
What is `~5` in Python? It prints −6. In general `~x` equals −x − 1.

Python treats a whole number as if it had **endless** leading digits: zeros for positive numbers, ones for negative ones. This is two's complement without a fixed width. −1 is ...1111.

Two consequences:

- `-1 >> 1` is −1 again. A loop `while n: n >>= 1` never ends for a negative n.
- To imitate a 32-bit machine, cut the number off with a mask: `n & 0xFFFFFFFF`. For −1 that gives 4,294,967,295.

In C or Java, numbers have 32 or 64 places and can overflow. In Python they do not.

## write: How far apart?
The distance between two whole numbers a, b ≥ 0 is the number of places in which their binary forms differ. Return it.

- hint: Which operator produces a 1 exactly where the two differ?
- hint: Then count the 1s, with a loop or with `int.bit_count()`.

```python
def distance(a, b):
    pass
```

```tests
entry = "distance"
cases = [((1, 4), 2), ((7, 7), 0, "equal"), ((0, 15), 4), ((8, 7), 4, "neighbours, all different"), ((0, 0), 0), ((2**50, 1), 2, "large")]
```

```solution
def distance(a, b):
    return (a ^ b).bit_count()
```

## say: Where this pays off
`n.bit_count()` counts the ones, and `n.bit_length()` is the position of the highest 1 plus one. `n & -n` isolates the lowest 1. That last trick drives a whole data structure later on.

Do not replace `n * 2` by `n << 1` for speed in Python. The gain is not worth the puzzle. Use bits when the problem **is** about switches: sets of at most about 20 items, flags, parity, or things that cancel in pairs.

## recall: What are the four expressions to test, set, clear and flip bit i of n?
Test: (n >> i) & 1. Set: n | (1 << i). Clear: n & ~(1 << i). Flip: n ^ (1 << i).

## recall: Why does n & (n − 1) remove the lowest 1?
Subtracting 1 turns that 1 into 0 and all zeros to its right into ones. The higher places stay the same, so the `&` keeps only them.

## recall: Why does xor over a list find the one number without a partner?
Equal values cancel to 0 in any order, and 0 changes nothing, so only the unpaired value remains.

## recall: When does the xor trick for duplicates fail?
When values occur an odd number of times other than once, such as three times. Xor only knows odd or even.

## recall: Why does `while n: n >>= 1` never end for negative n in Python?
Negative numbers behave as if they had endless leading ones, so shifting right settles at −1 and never reaches 0.
