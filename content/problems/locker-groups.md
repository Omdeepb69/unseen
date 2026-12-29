---
id: locker-groups
title: Locker groups
level: 3
concepts: [sieve, number-theory]
lookalikes: [frequency, union-find, dp-1d]
tier: interview
minutes: 25
signature: def locker_groups(n: int) -> list[tuple[int, int]]:
tell: A question about the divisors of every number up to n, not of one number.
transfer: true
related: [pulse-messages]
---
# Statement
A school has lockers numbered 2 to `n`. The caretaker walks through with paint. The first locker without paint gets a new colour, and so does every later locker whose number is a multiple of it, as long as it has no paint yet. Then he returns to the first locker without paint and takes the next colour, until all are painted.

Return one pair for each colour: the number of the first locker in that colour, and how many lockers have it. List the pairs in the order in which the colours were used.

# Constraints
- 0 ≤ n ≤ 1,000,000
- For n below 2 there are no lockers.

# Hints
1. Do it by hand up to 12. What kind of number starts a new colour?
2. Which colour does locker 91 get? How could you say it without painting?
3. The colour of a locker is its smallest prime factor. Computing that separately for every locker repeats a lot of work.
4. Paint directly: for each unpainted p, go through its multiples. From which multiple on can there be unpainted ones? And for which p is there nothing left to paint except p itself?

# Coach
## Which lockers start a new colour?
- (x) The primes :: A locker is unpainted on its turn exactly when no smaller number from 2 up divides it.
- ( ) The odd numbers :: 9 is painted together with 3.
- ( ) The numbers that no prime divides :: Every number from 2 on has a prime divisor, primes included.

## Trying divisors for each locker costs up to √n steps. Where is the waste?
- ( ) Even numbers are tested as well :: They are finished after one step. They cost almost nothing.
- (x) Each prime is tested against numbers it does not divide :: Walking along the multiples of p touches only numbers that p does divide.
- ( ) The square root is computed too often :: That is one operation per number.

## While painting with p, which is the first multiple that can still be unpainted, besides p?
- ( ) 2 · p :: It was painted with 2, unless p is 2.
- ( ) p + 1 :: That is not a multiple of p.
- (x) p · p :: p · k with k < p has a smaller prime factor and is painted already.

# Brute
time: O(n · √n)
space: O(√n)
Find the smallest divisor of each locker by trying 2, 3, 4 and so on up to its square root. If none divides it, the locker is prime and starts its own group. Count the lockers per divisor.

```python
def locker_groups(n):
    size = {}
    for x in range(2, n + 1):
        first = x
        d = 2
        while d * d <= x:
            if x % d == 0:
                first = d
                break
            d += 1
        size[first] = size.get(first, 0) + 1
    return sorted(size.items())
```

# Optimal
time: O(n log log n)
space: O(n)
Paint as described, but start at p · p. Only primes up to √n paint anything besides themselves. Everything unpainted beyond that is a prime with a group of one.

```python
def locker_groups(n):
    painted = bytearray(n + 1)
    groups = []
    for p in range(2, n + 1):
        if painted[p]:
            continue
        count = 1
        for m in range(p * p, n + 1, p):
            if not painted[m]:
                painted[m] = 1
                count += 1
        groups.append((p, count))
    return groups
```

# Idiomatic
time: O(n log log n)
space: O(n)
Let slices do the painting. `count(0)` on a bytearray slice tells how many are unpainted, and a slice assignment paints them all in C. This version is about ten times faster.

```python
def locker_groups(n):
    painted = bytearray(n + 1)
    groups = []
    for p in range(2, n + 1):
        if painted[p]:
            continue
        fresh = 0
        if p * p <= n:
            run = painted[p * p::p]
            fresh = run.count(0)
            painted[p * p::p] = b"\x01" * len(run)
        groups.append((p, fresh + 1))
    return groups
```

# Correctness
**Claim.** Locker x gets the colour of its smallest prime factor q.

Colours start at unpainted lockers. A locker p is unpainted on its turn exactly if no earlier starting number divides it. By induction the earlier starting numbers are the primes below p, so p is prime. Locker x is painted by the first prime that divides it, and since primes come in rising order, that is q.

**Starting at p · p.** A multiple p · k with 2 ≤ k < p has a prime factor at most k, which is below p. So it is painted before p has its turn, and skipping it changes nothing.

# Wrong turns
- Counting all multiples of p, painted or not. For n = 12 the prime 3 would get 4 lockers, although 6 and 12 already have the colour of 2.
- Stopping the outer loop at √n. The primes above it still form groups of one. For n = 10 the groups of 5 and 7 would be missing.
- Starting at p · p but forgetting to count p itself.

# Interview
- How many primes are there up to n? => As many as there are groups.
- How would you factorise many numbers up to n? => Store the painting prime per locker instead of a flag. Then divide by it repeatedly, at most log₂ n times per number.
- What if n were 10¹² but only the lockers from n − 1,000,000 to n matter? => Sieve that segment only, with the primes up to 1,000,000. For each prime compute the first multiple inside the segment.

# Edge cases
- n = 0 and n = 1: no lockers, an empty list.
- n = 2: one group of one.
- n is the square of a prime: that locker is the last one painted.

# Bug
tag: overcounting
Every multiple from p · p on is counted, even if it already has paint. Locker 12 is then counted for 2 and for 3.

```python
def locker_groups(n):
    painted = bytearray(n + 1)
    groups = []
    for p in range(2, n + 1):
        if painted[p]:
            continue
        count = 1
        for m in range(p * p, n + 1, p):
            painted[m] = 1
            count += 1
        groups.append((p, count))
    return groups
```

# Tests
```tests
entry = "locker_groups"
examples = [
    ((12,), [(2, 6), (3, 2), (5, 1), (7, 1), (11, 1)], "2, 4, 6, 8, 10, 12 share a colour, then 3 and 9"),
    ((5,), [(2, 2), (3, 1), (5, 1)], "2 and 4 together, 3 and 5 alone"),
    ((1,), [], "no lockers"),
]
edges = [((0,), "empty"), ((2,), "single"), ((25,), "square of a prime"), ((30,), "boundary")]
def gen(rng): return (rng.randint(0, 200),)
def big(rng, n): return (n - rng.randint(0, 9),)
sizes = [60000, 240000, 960000]
```
