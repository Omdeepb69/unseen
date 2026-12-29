---
id: steady-dial
title: Steady readings
level: 5
concepts: [dp-digit, dp-state]
lookalikes: [sieve, combinatorics, binary-search]
tier: contest
minutes: 50
signature: def steady_dial(lo: int, hi: int, m: int) -> int:
tell: Count numbers up to 10¹² by a rule about their digits. The range is too large to visit, the number of digits is tiny.
transfer: true
related: [lamp-code]
---
# Statement
A meter shows a positive whole number without leading zeros. A reading is **steady** if any two neighbouring digits differ by at most 1, such as 5, 3344 or 10.

Return how many steady readings from `lo` to `hi`, both included, are divisible by `m`.

# Constraints
- 1 ≤ lo ≤ hi ≤ 1,000,000,000,000
- 1 ≤ m ≤ 50

# Hints
1. Up to 10¹² numbers cannot be tested one by one. But each has at most 13 digits. What if you build the numbers from left to right?
2. Count from 1 to n first. The range follows from two such counts.
3. Two beginnings of equal length: when can they be completed in the same ways? Think of the last digit, of divisibility, and of the limit.
4. Remember four things: the position, whether the digits so far equal the start of the limit, the last digit (or "not started yet"), and the remainder modulo m.

# Coach
## What must be known about the digits so far to check divisibility by m at the end?
- ( ) The whole number so far :: Far too many states. Most of them behave in the same way.
- (x) Its remainder modulo m :: Appending a digit d turns remainder r into (10 · r + d) mod m. Beginnings with equal remainders stay equal for ever.
- ( ) Its digit sum modulo m :: That works for 3 and 9. But 16 has the digit sum 7 and is not divisible by 7.

## The limit has 4 digits, and you write 57 as 0057. What is the problem?
- (x) The step from the last leading zero to 5 looks like a jump of 5 :: Leading zeros are not part of the reading. As long as no real digit has appeared, any digit may follow.
- ( ) 0057 is larger than 57 :: Both have the same value. The comparison with the limit works.
- ( ) None, the zeros can be treated like all other digits :: Then 57 would be rejected, and so would every short number that does not start with 1.

## About how many states are there for 10¹² and m = 50?
- ( ) 10¹² :: Then nothing would have been gained.
- ( ) 13 · 50 = 650 :: The last digit and the comparison with the limit are missing.
- (x) About 13 · 2 · 11 · 50 = 14,300 :: Positions, on the limit or below, 10 digits plus "not started", remainders. Each state tries at most 10 digits.

# Brute
time: O((hi − lo) · digits)
space: O(1)
Go through the multiples of m and test the neighbouring digits of each. Fine up to a few million, hopeless for 10¹².

```python
def steady_dial(lo, hi, m):
    count = 0
    for x in range((lo + m - 1) // m * m, hi + 1, m):
        s = str(x)
        if all(abs(int(a) - int(b)) <= 1 for a, b in zip(s, s[1:])):
            count += 1
    return count
```

# Optimal
time: O(digits · m · 100)
space: O(digits · m · 10)
`up_to(n)` counts the suitable numbers from 1 to n by writing digits from left to right. The state holds everything the future needs: position, `tight`, last digit (−1 before the start) and remainder. The answer is `up_to(hi) - up_to(lo - 1)`.

```python
from functools import cache

def steady_dial(lo, hi, m):
    def up_to(n):
        limit = str(n)

        @cache
        def count(pos, tight, last, rest):
            if pos == len(limit):
                return int(last != -1 and rest == 0)
            top = int(limit[pos]) if tight else 9
            total = 0
            for d in range(top + 1):
                if last == -1:
                    now = d if d else -1      # still leading zeros
                elif abs(d - last) <= 1:
                    now = d
                else:
                    continue
                total += count(pos + 1, tight and d == top,
                               now, (rest * 10 + d) % m)
            return total

        return count(0, True, -1, 0)

    return up_to(hi) - up_to(lo - 1)
```

# Idiomatic
time: O(digits · m · 30)
space: O(m · 10)
Forwards with a counter: how many beginnings are in which state? After each digit, the old counter is replaced. Only the allowed next digits are generated, and there is no recursion.

```python
from collections import Counter

def steady_dial(lo, hi, m):
    def up_to(n):
        states = Counter({(True, -1, 0): 1})
        for ch in str(n):
            bound, following = int(ch), Counter()
            for (tight, last, rest), ways in states.items():
                digits = range(10)
                if last != -1:
                    digits = range(max(0, last - 1), min(10, last + 2))
                for d in digits:
                    if tight and d > bound:
                        break
                    now = -1 if last == -1 and d == 0 else d
                    key = tight and d == bound, now, (rest * 10 + d) % m
                    following[key] += ways
            states = following
        return sum(ways for (_, last, rest), ways in states.items()
                   if last != -1 and rest == 0)

    return up_to(hi) - up_to(lo - 1)
```

# Correctness
Every number from 0 to n has exactly one form with as many digits as n, padded with zeros. The recursion builds each of these forms exactly once. `tight` is true exactly if the digits so far equal the start of the limit. Only then is the next digit bounded, so exactly the numbers up to n appear.

**The state is sufficient.** The rule about neighbours needs only the last real digit. Divisibility needs only the remainder, because (10 · x + d) mod m depends only on x mod m. The comparison with n needs only `tight`. So two beginnings with the same state have the same number of valid completions, and one stored value serves both.

The number 0 is never started and does not count. The difference of the two counts leaves exactly the numbers from lo to hi.

# Wrong turns
- Treating leading zeros as digits. Numbers that are shorter than the limit are then rejected.
- Computing `up_to(hi) - up_to(lo)`. If `lo` itself is suitable, it is missing.
- Leaving `tight` out of the memo key. Counts for bounded beginnings are then reused for free ones.

# Interview
- Why is there no simple formula? => The conditions on neighbours and on divisibility interact. The table handles any rule that a small state can follow.
- How do you find the k-th such number? => Binary search over n with `up_to(n)`, or build it digit by digit and skip whole groups by their counts.
- What changes for limits with 1,000 digits? => The number of states grows only linearly with the digits. The recursion becomes too deep, so use the counter version, and usually a modulus for the result.

# Edge cases
- lo equals hi.
- lo is 1, so the second count is `up_to(0)`.
- m is 1: only the digits matter.
- One-digit numbers are always steady.
- hi is a power of ten.

# Bug
tag: leading-zeros
There is no "not started yet". The padding zeros count as digits, so after a 0 only 0 or 1 may follow, and most numbers that are shorter than the limit are lost.

```python
from functools import cache

def steady_dial(lo, hi, m):
    def up_to(n):
        limit = str(n)

        @cache
        def count(pos, tight, last, rest):
            if pos == len(limit):
                return int(rest == 0)
            top = int(limit[pos]) if tight else 9
            return sum(count(pos + 1, tight and d == top, d,
                             (rest * 10 + d) % m)
                       for d in range(top + 1)
                       if pos == 0 or abs(d - last) <= 1)

        return count(0, True, 0, 0)

    return up_to(hi) - up_to(lo - 1)
```

# Tests
```tests
entry = "steady_dial"
examples = [
    ((1, 30, 1), 15, "1 to 9, then 10, 11, 12, 21, 22 and 23"),
    ((10, 40, 11), 3, "11, 22, 33"),
    ((95, 105, 5), 1, "100. The jump in 95 is too large, and 105 jumps from 0 to 5."),
]
edges = [((7, 7, 7), "single"), ((8, 8, 3), "single-no"), ((1, 9, 1), "one-digit"), ((100, 100, 10), "boundary"), ((1, 1000, 50), "power-of-ten")]
def gen(rng):
    lo = rng.randint(1, 3000)
    return (lo, lo + rng.randint(0, 3000), rng.randint(1, 12))
def big(rng, n):
    return (n // 9, n, 7)
sizes = [10**4, 10**7, 10**12]
```
