---
id: sieve
claim: Do not ask every number whether it is prime. Let each prime cross out its own multiples.
minutes: 22
---
## say: The same question a million times
List every prime below 1,000,000. The direct way takes each number n and tries divisors up to √n, as in [[number-theory]].

For 999,983, which is prime, that means 998 failed divisions. Then you start again for the next number, and nothing you learned about 999,983 helps.

Turn the question around. When you know 7 is prime, you know at once that 14, 21, 28 and so on are not. Nobody has to test them.

## say: How likely is this to matter?
"Count the primes below n" does appear in interviews as an easy or medium question, and the plain sieve is the expected answer. That is the first half of this lesson.

The second half, storing the smallest prime factor of every number, is a contest tool. It turns factorising into table lookups when you must factorise many numbers.

## predict: Crossing out by hand
Cross out multiples of 2, then of 3, among 2 to 24. What survives?

```python
alive = set(range(2, 25))
for p in (2, 3):
    for multiple in range(2 * p, 25, p):
        alive.discard(multiple)
print(sorted(alive))
```

- ( ) [5, 7, 11, 13, 17, 19, 23] :: Crossing starts at 2p, so 2 and 3 themselves stay.
- (x) [2, 3, 5, 7, 11, 13, 17, 19, 23] :: Two primes were enough. Every composite up to 24 has a factor of 2 or 3.
- ( ) [2, 3, 5, 7, 11, 13, 17, 19, 23, 25] :: 25 would survive, because its smallest factor is 5. But it is outside the range.

## say: Where to start and where to stop
Two savings come from one fact: a composite number c = a·b with a ≤ b has a·a ≤ c. So its **smallest prime factor is at most √c**.

**Stop early.** To clear all composites up to n, only primes up to √n need to cross out. For n = 1,000,000 that is the 168 primes below 1,000.

**Start late.** When it is the turn of p, look at p·2, p·3, ... below p·p. Each has a factor smaller than p, so a smaller prime already removed it. The first new number is p·p.

## watch: The sieve on 2 to 29
`p` is the prime at work, `m` the multiple being crossed out. Notice that 5 starts at 25, and that p = 6 is never used because it was crossed out.

```python
def primes_below(n):
    prime = [True] * n
    prime[0] = prime[1] = False
    p = 2
    while p * p < n:
        if prime[p]:
            for m in range(p * p, n, p):
                prime[m] = False
        p += 1
    return [i for i in range(n) if prime[i]]

print(primes_below(30))
```

## quiz: What does it cost?
Prime p crosses out about n/p numbers. So the total is n · (1/2 + 1/3 + 1/5 + 1/7 + ...). For n = 1,000,000, what is that bracket?

- (x) Below 3 :: The sum over primes grows extremely slowly, like log log n. The sieve is close to linear: O(n log log n).
- ( ) About 500 :: That treats every prime as if it crossed out as much as 2 does. Prime 997 removes a thousandth of the numbers.
- ( ) About 1,000 :: That is √n, the cost factor of testing each number by trial division.

## say: The version that is fast in Python
A Python loop over every multiple is slow. Hand the inner loop to C with a slice assignment on a `bytearray`, which stores one byte per number instead of an 8-byte reference:

```python
sieve = bytearray([1]) * n
sieve[p * p::p] = bytes(len(range(p * p, n, p)))
```

The right side is a run of zero bytes of the exact length needed. `sum(sieve)` counts the primes. For n = 10,000,000 this takes a fraction of a second on a laptop, where the plain loop needs several seconds.

## run: Measure the two versions
Change n and watch the gap. On a phone the numbers are larger but the ratio is similar.

```python
from time import perf_counter
from math import isqrt

def plain(n):
    prime = [True] * n
    prime[0] = prime[1] = False
    for p in range(2, isqrt(n) + 1):
        if prime[p]:
            for m in range(p * p, n, p):
                prime[m] = False
    return sum(prime)

def sliced(n):
    sieve = bytearray([1]) * n
    sieve[0] = sieve[1] = 0
    for p in range(2, isqrt(n) + 1):
        if sieve[p]:
            zeros = bytes(len(range(p * p, n, p)))
            sieve[p * p::p] = zeros
    return sum(sieve)

for f in (plain, sliced):
    start = perf_counter()
    print(f.__name__, f(400_000), perf_counter() - start)
```

## key: Who does the crossing out
Every composite number up to n is crossed out by its smallest prime factor, and that factor is at most √n. So p ranges to √n, starts at p · p, and whatever survives is prime.

## fix: One composite slips through
This counts the primes from 2 up to **and including** n. It is wrong for some n, such as 9 and 25.

- hint: Run it on n = 9. Which number is counted that should not be?
- hint: 9 = 3 · 3 can only be removed when p = 3. Does the loop reach 3?
- hint: `isqrt(n)` must be included in the range of p.

```python
from math import isqrt

def count_primes(n):
    if n < 2:
        return 0
    prime = [True] * (n + 1)
    prime[0] = prime[1] = False
    for p in range(2, isqrt(n)):
        if prime[p]:
            for m in range(p * p, n + 1, p):
                prime[m] = False
    return sum(prime)
```

```tests
entry = "count_primes"
cases = [((9,), 4, "square of a prime"), ((25,), 9, "square of a prime"), ((2,), 1), ((1,), 0), ((0,), 0), ((100,), 25), ((30,), 10)]
```

```solution
from math import isqrt

def count_primes(n):
    if n < 2:
        return 0
    prime = [True] * (n + 1)
    prime[0] = prime[1] = False
    for p in range(2, isqrt(n) + 1):
        if prime[p]:
            for m in range(p * p, n + 1, p):
                prime[m] = False
    return sum(prime)
```

## say: Keep who did it, not only that it happened
The sieve knows more than prime or not. When p crosses out m for the first time, p is the **smallest prime factor** of m. Store it instead of a flag:

```python
spf = list(range(n + 1))      # each number, for now
# when prime p reaches m, and spf[m] == m:
spf[m] = p
```

Now 360 factorises by lookups: spf[360] = 2, leaving 180, then 90, 45, and so on. Each step divides by at least 2, so a number up to 1,000,000 needs at most 19 steps and no failed divisions.

## optimise: Factorise many numbers
Return, for each query, its number of prime factors counted with repetition. 12 = 2 · 2 · 3 has 3, and 1 has 0. The starter is correct, but it does trial division from scratch for every query.

- hint: Build `spf` once, up to the largest query.
- hint: Only write `spf[m] = p` if m still holds itself, so the smallest prime wins.
- hint: Then divide by `spf[x]` until x is 1, counting the steps.

```python
def factor_counts(queries):
    out = []
    for x in queries:
        count, d = 0, 2
        while d * d <= x:
            while x % d == 0:
                x //= d
                count += 1
            d += 1
        out.append(count + (x > 1))
    return out
```

```tests
entry = "factor_counts"
cases = [(([12, 1, 7, 360],), [3, 0, 1, 6]), (([],), [], "empty"), (([49, 2],), [2, 1], "prime square"), (([64],), [6], "power of two")]
def big(rng, n):
    flags = bytearray([1]) * 200_000
    for p in range(2, 450):
        if flags[p]:
            flags[p * p::p] = bytes(len(range(p * p, 200_000, p)))
    primes = [i for i in range(150_000, 200_000) if flags[i]]
    return ([rng.choice(primes) for _ in range(n)],)
sizes = [10000, 30000, 90000]
```

```solution
def factor_counts(queries):
    top = max(queries, default=1)
    spf = list(range(top + 1))
    p = 2
    while p * p <= top:
        if spf[p] == p:
            for m in range(p * p, top + 1, p):
                if spf[m] == m:
                    spf[m] = p
        p += 1
    out = []
    for x in queries:
        count = 0
        while x > 1:
            x //= spf[x]
            count += 1
        out.append(count)
    return out
```

## quiz: When not to sieve
You must decide whether the single number 1,000,000,000,039 is prime. What do you do?

- ( ) Sieve up to that number and look it up :: That table would need a terabyte. A sieve pays for every number below n.
- (x) Try divisors up to its square root :: About a million divisions, well under a second. A sieve pays off only when you ask about many numbers.
- ( ) Sieve only the odd numbers up to it :: Skipping even numbers halves the memory. Half a terabyte is still impossible.

## recall: Why may the sieve start crossing out at p · p instead of 2p?
Every smaller multiple p · k with k < p has a prime factor below p, so an earlier prime has already crossed it out.

## recall: Why is it enough to let primes up to √n cross out?
A composite c = a · b with a ≤ b has a ≤ √c. So each composite up to n has a prime factor at most √n that removes it.

## recall: Why is the sieve nearly linear although it has a loop inside a loop?
Prime p does n/p work. The sum of 1/p over the primes up to n grows like log log n, which stays below 4 for any n you can store.

## recall: What does a smallest-prime-factor table give you that a prime table does not?
Factorisation of any number in the table in at most log₂ n lookups, by dividing by spf[x] until 1 is left.

## recall: When is a sieve the wrong tool?
When you ask about one or a few large numbers. Its time and memory grow with the size of the range, so test a single number with trial division up to its square root, or a primality test.
