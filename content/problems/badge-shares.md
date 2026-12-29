---
id: badge-shares
title: Sharing out the badges
level: 4
concepts: [modular, combinatorics]
lookalikes: [dp-knapsack, memoization, matrix-power]
tier: contest
minutes: 35
signature: def shares(questions: list[tuple[int, int]]) -> list[int]:
tell: Many counts of selections with large numbers, wanted modulo a prime.
transfer: true
related: [pulse-messages, three-dials]
---
# Statement
A club has identical badges to give away. For a question `(badges, people)`, all badges are handed out, and each person may get any number of them, also none. The people are different, the badges are not.

Return, for each question, in how many ways the badges can be shared out, modulo 1,000,000,007.

Example: 2 badges for 3 people can go 2-0-0, 0-2-0, 0-0-2, 1-1-0, 1-0-1 or 0-1-1. That is 6 ways.

# Constraints
- 1 ≤ len(questions) ≤ 100,000
- 0 ≤ badges ≤ 200,000
- 1 ≤ people ≤ 200,000

# Hints
1. Lay the badges in a row. How can you show with separators who gets which ones?
2. 5 badges and 3 people: a row of 5 stars and 2 bars. Each arrangement is one way. How many arrangements are there?
3. So the answer is a binomial coefficient, "badges + people − 1 choose people − 1". It is a fraction of factorials. How do you divide modulo a prime?
4. Compute all factorials once, and the inverse of the largest one with a power. The other inverses follow by multiplying downwards. Then each question costs two multiplications.

# Coach
## How can one way of sharing out be written as a row of symbols?
- ( ) One symbol per person, showing the number of badges :: That is a list of numbers with a fixed sum. It is right, but hard to count.
- (x) badges stars, with people − 1 bars between them :: The stars between two bars go to one person. Two neighbouring bars mean that someone gets nothing.
- ( ) badges stars and people bars :: With one bar too many, some ways are counted more than once.

## You know n! and k! modulo p. How do you get n! / k! modulo p?
- ( ) Divide the two remainders with // :: The remainder of n! need not be a multiple of the remainder of k!.
- ( ) Divide as floats and round :: Remainders say nothing about the size of the true quotient.
- (x) Multiply n! by the inverse of k! :: The inverse exists since p is prime and larger than k, so p does not divide k!.

## 100,000 questions, each with n up to 400,000. What should be prepared?
- (x) All factorials and all inverse factorials :: That costs O(n) once. Then each question needs two multiplications.
- ( ) Pascal's triangle :: It would have 80,000,000,000 entries.
- ( ) Nothing, `math.comb` per question :: It computes the exact number, with up to 120,000 digits, before the remainder is taken.

# Brute
time: O(badges) multiplications of growing numbers per question
space: O(size of the exact number)
Compute the binomial coefficient exactly, step by step: C(m, i + 1) = C(m, i) · (m − i) / (i + 1). Each division is exact. At the end take the remainder.

```python
def shares(questions):
    out = []
    for badges, people in questions:
        m = badges + people - 1
        k = min(badges, people - 1)
        ways = 1
        for i in range(k):
            ways = ways * (m - i) // (i + 1)
        out.append(ways % 1_000_000_007)
    return out
```

# Optimal
time: O(n + q)
space: O(n)
The count is C(badges + people − 1, people − 1). Prepare factorials up to the largest upper number needed. The inverse of the last factorial comes from `pow`. Then 1/(i−1)! = 1/i! · i gives all others without another power.

```python
MOD = 1_000_000_007

def shares(questions):
    top = max(b + p - 1 for b, p in questions)
    fact = [1] * (top + 1)
    for i in range(1, top + 1):
        fact[i] = fact[i - 1] * i % MOD
    inverse = [1] * (top + 1)
    inverse[top] = pow(fact[top], -1, MOD)
    for i in range(top, 0, -1):
        inverse[i - 1] = inverse[i] * i % MOD
    return [fact[b + p - 1] * inverse[b] % MOD * inverse[p - 1] % MOD
            for b, p in questions]
```

# Idiomatic
time: O(n + q log MOD)
space: O(n)
`accumulate` builds the factorials in one line. If there are only a few thousand questions, one modular inverse per question is good enough and saves the second table.

```python
from itertools import accumulate

MOD = 1_000_000_007

def shares(questions):
    top = max(b + p for b, p in questions)
    fact = list(accumulate(range(1, top),
                           lambda a, i: a * i % MOD, initial=1))
    return [fact[b + p - 1] * pow(fact[b] * fact[p - 1], -1, MOD) % MOD
            for b, p in questions]
```

# Correctness
**Stars and bars.** Write the badges as stars and put people − 1 bars into the row. The stars before the first bar go to person 1, those up to the next bar to person 2, and so on. Each sharing gives exactly one row, and each row exactly one sharing. A row has badges + people − 1 places, and you choose which hold the bars. That is the binomial coefficient.

**Division.** C(m, k) · k! · (m − k)! = m! holds for whole numbers, so also for remainders. All factorials here belong to numbers below the prime 1,000,000,007, so none is divisible by it, and they have inverses. Multiplying the equation by them gives the formula.

**Inverse table.** i! · (1/i!) = 1 implies (i − 1)! · (i · 1/i!) = 1. So i · 1/i! is the inverse of (i − 1)!.

# Wrong turns
- people instead of people − 1 bars: for 2 badges and 3 people you get C(5, 3) = 10 instead of 6.
- Dividing with // after reducing. The result is almost always wrong, and small tests do not show it, because no reduction happens there.
- Computing one inverse per number with `pow`. It works, but 400,000 powers cost far more time than one power and 400,000 multiplications.

# Interview
- What if everyone must get at least one badge? => Give each person one first. Then share out badges − people in the same way. If this is negative, the answer is 0.
- What if the modulus is a small prime such as 13? => Factorials become 0 from 13! on. Lucas' theorem splits both numbers into digits in base 13.
- What if the modulus is not prime? => Inverses may not exist. Use Pascal's rule for small numbers, or work with prime powers and combine the results.

# Edge cases
- 0 badges: one way, everyone gets nothing.
- One person: one way.
- 1 badge: as many ways as people.
- The largest upper number is 399,999, more than each single number.

# Bug
tag: wrong-order
The factorials are reduced and then divided with //. As long as no factorial has passed the modulus, up to 12!, the results are right. After that they are wrong.

```python
MOD = 1_000_000_007

def shares(questions):
    top = max(b + p for b, p in questions)
    fact = [1]
    for i in range(1, top + 1):
        fact.append(fact[-1] * i % MOD)
    return [fact[b + p - 1] // (fact[b] * fact[p - 1])
            for b, p in questions]
```

# Tests
```tests
entry = "shares"
examples = [
    (([(2, 3), (5, 1)],), [6, 1], "the six ways from the text, and one person who takes all"),
    (([(0, 4), (1, 4), (3, 2)],), [1, 4, 4], "3-0, 2-1, 1-2, 0-3 for two people"),
]
edges = [(([(0, 1)],), "single"), (([(20, 20)],), "beyond 12 factorial"), (([(40, 30), (30, 40)],), "larger than the modulus"), (([(1, 1000)],), "boundary")]
def gen(rng): return ([(rng.randint(0, 25), rng.randint(1, 25)) for _ in range(rng.randint(1, 4))],)
def big(rng, n): return ([(rng.randint(n // 2, n), rng.randint(n // 2, n)) for _ in range(n // 100)],)
sizes = [2000, 10000, 50000]
```
