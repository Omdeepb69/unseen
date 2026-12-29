---
id: dp-digit
claim: Count numbers by writing them digit by digit, remembering only whether you still follow the limit exactly.
minutes: 26
---
## say: Counting without looking
A lift manufacturer avoids the digit 4 on its panels. How many numbers from 0 to 999 contain no 4?

Testing a thousand numbers is easy. Now ask for the numbers up to 10¹⁸. At ten million tests a second that takes more than 3,000 years.

But the answer for 999 needs no testing at all. **Write** the number instead: each of the three places can hold any of 9 digits.

## predict: Places instead of numbers
Does the count agree with a real test?

```python
tested = sum("4" not in str(x) for x in range(1000))
print(tested, 9 ** 3)
```

- ( ) 900 729 :: Leaving out the numbers that *end* in 4 would give 900. The other places count too.
- ( ) 728 729 :: Written with three places, 0 is 000. It contains no 4, so it is counted on both sides.
- (x) 729 729 :: Numbers with fewer digits are covered as well: 57 is written as 057. The leading zeros do no harm here.

## say: A limit that is not round
Up to 999 every place is free. Up to 523 it is not: after a 5, the next digit may be at most 2.

Write the first digit:

- 0, 1, 2 or 3: the number is already below 523, whatever follows. The other two places are **free**.
- 5: so far the number equals the limit's beginning. The next digit is still bounded.
- 6 to 9: too large.

So what must be remembered about the digits written so far? Not which digits they are. Only whether they are **equal to the limit's beginning**, or already smaller. This yes or no is usually called `tight`.

## quiz: Still tight?
The limit is 523 and you have written 5, then 1. What holds for the third digit?

- (x) Any digit from 0 to 9 is allowed :: 51 is smaller than 52, so even 519 stays below 523. Once you fall below the limit, you stay below it.
- ( ) At most 3, the limit's third digit :: That applies only after 5, 2. The comparison was decided one place earlier.
- ( ) At most 1, since digits must not grow :: Nothing in the task says so.

## watch: Up to 52
The state is the position and `tight`. All pasts that are no longer tight share one answer.

```python
limit = "52"
memo = {}

def count(pos, tight):
    if pos == len(limit):
        return 1                       # one finished number
    if (pos, tight) not in memo:
        top = int(limit[pos]) if tight else 9
        total = 0
        for d in range(top + 1):
            if d != 4:
                total += count(pos + 1, tight and d == top)
        memo[pos, tight] = total
    return memo[pos, tight]

print(count(0, True))
```

## key: The digit state
**Position:** which place comes next.

**Tight:** do the digits so far equal the limit's beginning?

**Summary:** whatever your rule needs to know about the digits so far, and nothing more.

New tight = old tight **and** the digit equals the limit's digit.

## fix: Tight again
This counts numbers from 0 to `n` without the digit 4. For n = 523 it returns less than 346. One expression makes a free number bounded again.

- hint: Suppose the digits so far are smaller than the limit. What is `top`, and what happens for d = 9?
- hint: A number that fell below the limit can never become equal to it again.

```python
from functools import cache

def without_four(n):
    limit = str(n)

    @cache
    def count(pos, tight):
        if pos == len(limit):
            return 1
        top = int(limit[pos]) if tight else 9
        return sum(count(pos + 1, d == top)
                   for d in range(top + 1) if d != 4)

    return count(0, True)
```

```tests
entry = "without_four"
cases = [((523,), 346), ((9,), 9, "one digit"), ((0,), 1, "only zero"), ((40,), 36, "limit contains a 4"), ((999,), 729), ((10**18,), 150094635296999122)]
```

```solution
from functools import cache

def without_four(n):
    limit = str(n)

    @cache
    def count(pos, tight):
        if pos == len(limit):
            return 1
        top = int(limit[pos]) if tight else 9
        return sum(count(pos + 1, tight and d == top)
                   for d in range(top + 1) if d != 4)

    return count(0, True)
```

## say: Which summary does the rule need?
Use the test from [[dp-state]]: when do two beginnings of equal length have different futures?

- "The digit sum is 20": remember the sum so far.
- "Divisible by 7": remember the remainder. Appending `d` turns remainder `r` into `(r * 10 + d) % 7`.
- "No two equal neighbours": remember the last digit.
- "All digits different": remember the set of digits used, as a bitmask.
- "At most three digits that are not 0": remember how many there were.

The remainder is the nicest case. The number itself could be anything up to 10¹⁸, but only 7 classes of beginnings differ.

## quiz: How many states?
You count numbers up to 10¹⁸ whose digit sum is divisible by 9. Which state is sufficient and smallest?

- ( ) Position, tight, digit sum so far :: Correct, with up to about 170 sums. But sums that differ by 9 have the same futures.
- ( ) Position, digit sum modulo 9 :: Without `tight` you would treat beginnings on the limit like free ones and count numbers above the limit.
- (x) Position, tight, digit sum modulo 9 :: 19 × 2 × 9 = 342 states with at most 10 digits each. That is a few thousand steps instead of 10¹⁸.

## say: From a to b
Questions often ask for a range: numbers from `a` to `b`. Two bounds in one recursion are possible but easy to get wrong.

Use the idea of [[dp-transitions]] in its simplest form, a difference:

`count(a to b) = count(0 to b) − count(0 to a − 1)`

Watch the lower end. It is `a − 1`, because `a` itself belongs to the range. And if `a` is 0, there is nothing to subtract.

## order: Digit sums in a range
How many numbers up to `n` have the digit sum `s`? Put the lines in order.

```python
from functools import cache
def with_sum(n, s):
    limit = str(n)
    @cache
    def count(pos, tight, left):
        if left < 0:
            return 0
        if pos == len(limit):
            return int(left == 0)
        top = int(limit[pos]) if tight else 9
        return sum(count(pos + 1, tight and d == top, left - d)
                   for d in range(top + 1))
    return count(0, True, s)
print(with_sum(100, 5))
```

```distract
            return 1
        return sum(count(pos + 1, tight or d == top, left - d)
```

## quiz: Zeros in front
You count numbers whose digits are **all different**. The number 57 is written as 0057 for a limit with four digits. What goes wrong?

- ( ) Nothing, since leading zeros never matter :: They did not matter for "no digit 4". Here the rule looks at zeros.
- (x) 57 is rejected because of its equal zeros :: The zeros are not part of the number. The state must know whether the number has **started**.
- ( ) 57 is counted twice, as 57 and as 0057 :: Each number has exactly one way of being written with four places.

## fill: No equal neighbours
Count the numbers from 0 to `n` in which no two neighbouring digits are equal. `last` is the previous digit, or −1 while only leading zeros have been written.

- hint: If the number has not started and the digit is 0, it still has not started.
- hint: A real digit is not allowed if it equals `last`. Since −1 equals no digit, the first real digit is always allowed.

```python
from functools import cache

def no_twins(n):
    limit = str(n)

    @cache
    def count(pos, tight, last):
        if pos == len(limit):
            return 1
        top = int(limit[pos]) if tight else 9
        total = 0
        for d in range(top + 1):
            if d == ___:
                continue
            waiting = last == -1 and ___
            total += count(pos + 1, tight and d == top,
                           ___ if waiting else d)
        return total

    return count(0, True, -1)
```

```tests
entry = "no_twins"
cases = [((9,), 10, "one digit"), ((99,), 91), ((100,), 91, "100 has twins"), ((0,), 1, "only zero"), ((999,), 820), ((1010,), 821, "zeros inside")]
```

```solution
from functools import cache

def no_twins(n):
    limit = str(n)

    @cache
    def count(pos, tight, last):
        if pos == len(limit):
            return 1
        top = int(limit[pos]) if tight else 9
        total = 0
        for d in range(top + 1):
            if d == last:
                continue
            waiting = last == -1 and d == 0
            total += count(pos + 1, tight and d == top,
                           -1 if waiting else d)
        return total

    return count(0, True, -1)
```

## run: Always compare with counting
Digit DP is short, but its errors are quiet. Testing every number is slow and hard to get wrong, so let both run for small limits. Break the fast version on purpose, for example with `pos + 1, d == top`, and see which limit reveals it.

```python
from functools import cache

def fast(n):
    limit = str(n)
    @cache
    def count(pos, tight):
        if pos == len(limit):
            return 1
        top = int(limit[pos]) if tight else 9
        return sum(count(pos + 1, tight and d == top)
                   for d in range(top + 1) if d != 4)
    return count(0, True)

def slow(n):
    return sum("4" not in str(x) for x in range(n + 1))

wrong = [n for n in range(600) if fast(n) != slow(n)]
print("first wrong limit:", wrong[:1] or "none")
```

## write: Balanced codes
Count the numbers from `lo` to `hi`, both included, whose digit sum is divisible by `k`. Limits go up to 10¹⁵, and 1 ≤ k ≤ 50. The number 0 has digit sum 0, which is divisible by every k.

- hint: Write a function for 0 to n first. The range is a difference of two calls.
- hint: The summary is the digit sum modulo k. A finished number counts if it is 0.
- hint: If `lo` is 0, `lo - 1` is −1. Nothing must be subtracted then.

```python
def balanced(lo, hi, k):
    pass
```

```tests
entry = "balanced"
cases = [((1, 20, 5), 3, "5, 14, 19 have sums 5, 5, 10"), ((0, 9, 3), 4, "zero included"), ((10, 10, 1), 1, "one number"), ((11, 11, 3), 0), ((0, 999, 9), 112), ((123, 456, 7), 47)]
def big(rng, n): return (n // 7, n, 13)
sizes = [100000, 10**9, 10**15]
```

```solution
from functools import cache

def balanced(lo, hi, k):
    def up_to(n):
        if n < 0:
            return 0
        limit = str(n)

        @cache
        def count(pos, tight, rest):
            if pos == len(limit):
                return int(rest == 0)
            top = int(limit[pos]) if tight else 9
            return sum(count(pos + 1, tight and d == top,
                             (rest + d) % k)
                       for d in range(top + 1))

        return count(0, True, 0)

    return up_to(hi) - up_to(lo - 1)
```

## recall: What does `tight` mean in a digit DP, and how is it updated?
The digits so far equal the beginning of the limit. The new value is: old tight and the chosen digit equals the limit's digit. Once false, it stays false.

## recall: How do you count numbers in a range a to b with a property?
Count from 0 to b and subtract the count from 0 to a − 1. Take care when a is 0.

## recall: When do leading zeros need their own part of the state?
When the rule looks at zeros or at the first digit, for example "all digits different" or "no equal neighbours". Then remember whether the number has started.

## recall: How do you track divisibility by m while writing digits from left to right?
Remember the remainder r. Appending the digit d gives (r × 10 + d) mod m.

## recall: How do you check a digit DP?
Compare it with a direct test of every number for all limits up to a few hundred or thousand.
