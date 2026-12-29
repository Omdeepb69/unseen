---
id: ones-and-zeros
title: A multiple made of ones and zeros
level: 5
concepts: [graph-modelling, bfs, number-theory]
lookalikes: [dp-digit, sieve, backtracking]
tier: contest
minutes: 45
signature: def smallest_multiple(n: int) -> str:
tell: The numbers are endless, but only their remainder matters, and there are only n remainders.
transfer: true
related: [one-letter-at-a-time, matching-tiles]
---
# Statement
Every positive whole number n has a multiple whose decimal digits are all 0 or 1. For 6, the smallest one is 1110, since 6 × 185 = 1110.

Given n, return the smallest positive multiple of n that consists only of the digits 0 and 1. Return it as a string, because it can be far longer than ordinary numbers.

# Constraints
- 1 ≤ n ≤ 100,000

# Hints
1. The candidates in order of size are 1, 10, 11, 100, 101, ... How does each one arise from a shorter candidate?
2. You know the remainder of a candidate when divided by n. What are the remainders after appending a 0 or a 1? Do you need the number itself for that?
3. Suppose two candidates have the same remainder. Does the longer one ever have to be extended?
4. Remainders are vertices. Each has two edges, "append 0" and "append 1". Look for the shortest way from remainder 1 to remainder 0, and try 0 before 1 at every step.

# Coach
## Why not go through the multiples n, 2n, 3n, ... and check their digits?
- (x) The answer can have dozens of digits :: For n = 999 it consists of 27 ones. Before it there are about 10²³ multiples.
- ( ) Checking digits is slow in Python :: Converting to text is fast. The number of multiples is the problem.
- ( ) Multiples are not in increasing order :: They are, so the first hit would be right, if you could wait for it.

## A candidate has the remainder r. What is the remainder after appending the digit d?
- ( ) (r + d) mod n :: Appending a digit shifts all others by one place, so the old value counts ten times.
- (x) (10 × r + d) mod n :: The new number is 10 × old + d, and it is enough to calculate with the remainder.
- ( ) It cannot be calculated from r :: Two numbers with the same remainder keep having equal remainders after the same digit.

## Two candidates have the same remainder. Why may you drop the larger one?
- ( ) It is not a multiple of n :: Neither of them is, unless the remainder is 0.
- ( ) Both lead to the same number in the end :: The numbers differ. Only the digits that may follow are the same.
- (x) Each ending that completes it also completes the smaller one :: With the same digits appended, the smaller candidate remains smaller. So the larger one can never be the beginning of the best answer.

## Which order must the search follow?
- ( ) Any, as long as all remainders are seen :: Then some multiple is found, but not the smallest.
- (x) Shorter numbers first, and 0 before 1 :: A number with fewer digits is smaller. With equal length, the order of the queue is the order of size.
- ( ) Smaller remainders first :: The size of a remainder says nothing about the size of the number.

# Brute
time: exponential in the length of the answer
space: O(1)
List the candidates in order of size: write 1, 2, 3, ... in binary and read the digits as a decimal number. Test each one for divisibility. For 999 this would take 2²⁷ − 1 tests.

```python
def smallest_multiple(n):
    i = 1
    while True:
        text = format(i, "b")
        if int(text) % n == 0:
            return text
        i += 1
```

# Optimal
time: O(n)
space: O(n)
BFS over the remainders. For each remainder, store the remainder it was reached from and the digit that was appended. When remainder 0 is reached, follow this trail back and read the digits in reverse.

```python
from collections import deque

def smallest_multiple(n):
    came = {1 % n: (None, "1")}
    queue = deque(came)
    while 0 not in came:
        r = queue.popleft()
        for digit in (0, 1):             # smaller number first
            new = (10 * r + digit) % n
            if new not in came:
                came[new] = (r, str(digit))
                queue.append(new)
    digits, r = [], 0
    while r is not None:
        r, digit = came[r]
        digits.append(digit)
    return "".join(reversed(digits))
```

# Idiomatic
time: O(n × L) for an answer with L digits
space: O(n × L)
Put the digits written so far into the queue together with the remainder. This needs more memory, but no trail has to be read back. Python stores numbers of any length, so the candidate itself can be a whole number.

```python
from collections import deque

def smallest_multiple(n):
    seen = {1 % n}
    queue = deque([(1, 1 % n)])
    while queue:
        number, r = queue.popleft()
        if r == 0:
            return str(number)
        for digit in (0, 1):
            new = (10 * r + digit) % n
            if new not in seen:
                seen.add(new)
                queue.append((10 * number + digit, new))
```

# Correctness
**The queue is ordered by size.** At the start it contains only the number 1. If the numbers in the queue are in increasing order, their extensions are too: a < b gives 10a + 1 < 10b. And for one number, the extension by 0 comes before the one by 1. So numbers are generated in increasing order.

**Skipping is safe.** A number b is skipped if a smaller number a with the same remainder has been generated. For every ending e, the number a followed by e has the same remainder as b followed by e, and it is smaller. So the smallest multiple never begins with b.

So the first number with remainder 0 is the smallest.

**An answer exists.** Among the numbers 1, 11, 111, ... with up to n + 1 digits, two have the same remainder. Their difference consists of ones followed by zeros and is divisible by n.

# Wrong turns
- Storing the numbers in the seen set instead of the remainders. No two numbers are equal, so nothing is ever skipped.
- Trying 1 before 0. The length is right, but the number may be too large.
- Going back from the end of the number. Then the size cannot be compared digit by digit.

# Interview
- How long can the answer be at most? => n digits. Each remainder occurs at most once on the shortest way.
- What if other digits are allowed, for example 3 and 7? => Start with each allowed digit except 0 and try them in increasing order. An answer need not exist, for example for n = 10 without the digit 0. Then the queue runs empty.
- What if the sum of the digits must be 10 as well? => The state becomes (remainder, sum so far), with 11 × n vertices.

# Edge cases
- n = 1: the answer is 1.
- n = 10: the answer is 10.
- n consists of ones and zeros itself.
- n = 99,999: 45 ones.

# Bug
tag: wrong-order
The digit 1 is tried before the digit 0. Among numbers of the same length, larger ones now come first, and they can block a remainder that a smaller number needs.

```python
from collections import deque

def smallest_multiple(n):
    came = {1 % n: (None, "1")}
    queue = deque(came)
    while 0 not in came:
        r = queue.popleft()
        for digit in (1, 0):
            new = (10 * r + digit) % n
            if new not in came:
                came[new] = (r, str(digit))
                queue.append(new)
    digits, r = [], 0
    while r is not None:
        r, digit = came[r]
        digits.append(digit)
    return "".join(reversed(digits))
```

# Tests
```tests
entry = "smallest_multiple"
examples = [
    ((6,), "1110", "6 × 185"),
    ((7,), "1001", "7 × 143"),
    ((4,), "100", "4 × 25"),
]
edges = [((1,), "single"), ((10,), "itself"), ((11,), "itself-odd"), ((9,), "nine-ones"), ((45,), "ones-then-a-zero"), ((37,), "three-ones")]
def gen(rng):
    return (rng.randint(1, 98),)
def big(rng, n):
    return (n,)
sizes = [999, 9999, 99999]
```
