---
id: number-theory
claim: Divisors come in pairs, so looking up to the square root is enough. Common divisors survive taking remainders.
minutes: 24
---
## say: Is 1,000,003 prime?
A **prime** is a whole number above 1 that only 1 and itself divide without remainder.

The direct test tries every number from 2 to 1,000,002. That is a million divisions for one question. For a number with 12 digits it would take a day.

Before improving it, look at the divisors of a number that has many.

## run: Divisors come in pairs
Run it for 36. Then try 100, 37 and 49.

```python
n = 36
for d in range(1, n + 1):
    if n % d == 0:
        print(d, "x", n // d)
```

## say: The turning point
For 36 the list reads 1 × 36, 2 × 18, 3 × 12, 4 × 9, 6 × 6, and then the same pairs again, swapped.

The middle is the square root, 6. In every pair, the smaller partner is **at most √n**. If both were larger, their product would be larger than n.

So if no number from 2 to √n divides n, nothing does. For 1,000,003 that means 999 divisions instead of 1,000,001.

The cost drops from O(n) to **O(√n)**.

## watch: Stop at the root
Follow `d`. The condition `d * d <= n` avoids computing a root, so no decimals are involved.

```python
def is_prime(n):
    if n < 2:
        return False
    d = 2
    while d * d <= n:
        if n % d == 0:
            return False
        d += 1
    return True

print(is_prime(47), is_prime(49), is_prime(1))
```

## quiz: Less than, or less or equal
What breaks if the condition is `d * d < n`?

- ( ) Nothing, the root is never a divisor :: It is one for every square number: 7 divides 49.
- ( ) Even numbers are reported as prime :: 2 is tested first, and 2 × 2 < n for every even n above 4. Only 4 itself slips through.
- (x) Squares of primes such as 49 are reported as prime :: Their only divisor besides 1 and themselves is exactly the root, and it is never tried.

## fill: All divisors, in pairs
Return all divisors of `n` in any order, in O(√n) steps. Each `d` you find brings its partner with it.

- hint: The partner of d is n // d.
- hint: For 36 and d = 6 the partner is 6 again. It must not appear twice.

```python
def divisors(n):
    found = []
    d = 1
    while d * d <= n:
        if n % d == 0:
            found.append(d)
            if ___:
                found.append(___)
        d += 1
    return found
```

```tests
entry = "divisors"
compare = "unordered"
cases = [((36,), [1, 2, 3, 4, 6, 9, 12, 18, 36], "a square"), ((1,), [1], "one"), ((13,), [1, 13], "prime"), ((28,), [1, 2, 4, 7, 14, 28])]
```

```solution
def divisors(n):
    found = []
    d = 1
    while d * d <= n:
        if n % d == 0:
            found.append(d)
            if d != n // d:
                found.append(n // d)
        d += 1
    return found
```

## say: Every number is built from primes
Any whole number above 1 is a product of primes, and there is only one such product apart from the order: 360 = 2 × 2 × 2 × 3 × 3 × 5.

To find it, divide out the smallest divisor as often as possible, then go on.

You never need to check whether `d` is prime. When you reach d = 6, all 2s and 3s are gone already, so 6 cannot divide what is left.

If something above 1 is left when d × d exceeds it, that rest is itself prime.

## order: Take a number apart
Build the factorisation. It prints [2, 2, 2, 3, 3, 5].

```python
def factors(n):
    primes = []
    d = 2
    while d * d <= n:
        while n % d == 0:
            primes.append(d)
            n //= d
        d += 1
    if n > 1:
        primes.append(n)
    return primes
print(factors(360))
```

```distract
        if n % d == 0:
    if n > 2:
```

## say: What two numbers share
A floor of 48 × 36 is to be covered with equal square tiles, as large as possible. The side must divide both 48 and 36. The largest such number is the **greatest common divisor**, gcd(48, 36).

You could try 36, 35, 34, ... There is a faster way, 2,300 years old.

If d divides 48 and 36, it also divides their difference, 12. So you may replace the larger number by the difference. Taking away 36s until less than 36 is left is what the remainder does:

**gcd(a, b) = gcd(b, a mod b)**, and gcd(a, 0) = a.

## watch: Euclid's algorithm
Three rounds for 48 and 36. Then try 89 and 55, which are neighbours in the Fibonacci sequence and the slowest kind of input.

```python
def gcd(a, b):
    while b:
        a, b = b, a % b
    return a

print(gcd(48, 36))
```

## quiz: How fast is it?
Why does Euclid's algorithm need only O(log n) rounds?

- ( ) Because b gets smaller by at least 1 per round :: True, but that alone would allow n rounds.
- ( ) Because it only tries divisors up to the root :: It never tries divisors. That idea belongs to the prime test.
- (x) Because after two rounds the larger number has at least halved :: a mod b is always less than a/2 when b ≤ a. Something that halves again and again is gone after about log₂ n halvings.

## key: Two ideas to keep
**Pairs:** a divisor above √n has a partner below it.

**Remainders keep the gcd:** whatever divides a and b also divides a mod b, and the other way round. So the pair may shrink without changing the answer.

## predict: Remainders below zero
Python's `%` takes the sign of the right-hand number. What does this print?

```python
print(-7 % 5, -7 // 5)
```

- (x) 3 -2 :: `//` rounds down, to −2. Then −2 × 5 + 3 = −7. The remainder is never negative for a positive divisor.
- ( ) -2 -1 :: That is how C, C++ and Java do it. They cut towards zero.
- ( ) 2 -1 :: Dropping the sign is not a remainder: −1 × 5 + 2 is −3.

## say: Clock arithmetic
Remainders behave well under addition and multiplication. For any m:

- (a + b) mod m = ((a mod m) + (b mod m)) mod m
- (a × b) mod m = ((a mod m) × (b mod m)) mod m

So you may reduce at **every step** and keep the numbers small. The last digit of 7¹⁰⁰ needs no number above 63: multiply by 7 and keep the last digit, a hundred times.

Typical uses: walking around a circle with `(i + 1) % n`, days of the week, and "answer modulo 1,000,000,007".

Division does **not** work this way. 8 / 2 = 4, but modulo 6 that would read 2 / 2 = 1.

## fix: Least common multiple
Two lamps blink every `a` and every `b` seconds and start together. Return after how many seconds they blink together again. The code is wrong for some pairs.

- hint: Compare a = 4 and b = 6. When do they really meet?
- hint: 4 × 6 contains the shared factor 2 twice. How often is it needed?

```python
def meet(a, b):
    return a * b
```

```tests
entry = "meet"
cases = [((4, 6), 12, "shared factor"), ((3, 5), 15, "nothing shared"), ((7, 7), 7, "equal"), ((1, 9), 9), ((12, 18), 36)]
```

```solution
def meet(a, b):
    x, y = a, b
    while y:
        x, y = y, x % y
    return a // x * b
```

## write: Cut the boards
You have boards with the given lengths, all positive whole numbers. Cut all of them into pieces of **one** equal length, with nothing left over, as long as possible. Return the number of pieces.

Lengths [12, 18, 30] give pieces of 6 and a count of 2 + 3 + 5 = 10.

- hint: The piece length must divide every board. The longest one is the gcd of all of them.
- hint: gcd(a, b, c) = gcd(gcd(a, b), c). Fold the list from left to right. Starting with 0 works, because gcd(0, x) = x.

```python
def pieces(boards):
    pass
```

```tests
entry = "pieces"
cases = [(([12, 18, 30],), 10), (([7],), 1, "one board"), (([5, 5, 5],), 3, "all equal"), (([4, 9],), 13, "only 1 fits"), (([100, 75],), 7)]
def big(rng, n): return ([10**9 + 7, 10**9 + 9] * n,)
sizes = [100, 1000, 5000]
```

```solution
def pieces(boards):
    g = 0
    for x in boards:
        while x:
            g, x = x, g % x
    return sum(b // g for b in boards)
```

## say: Use what is there, know the limits
`math.gcd(*numbers)` and `math.lcm(*numbers)` accept any number of arguments. `math.isqrt(n)` gives the exact whole square root, while `int(n ** 0.5)` can be off for large n.

O(√n) is fast up to about 10¹² or 10¹³ in Python. Beyond that you need other tests.

If you need *all* primes up to a limit, testing them one by one repeats a lot of work. Crossing out multiples is better: that is the sieve, a later lesson.

## recall: Why is it enough to test divisors up to √n?
If n = a × b and both were larger than √n, their product would exceed n. So every divisor pair has a member that is at most √n.

## recall: Why does gcd(a, b) = gcd(b, a mod b)?
a mod b is a minus a multiple of b. Any number that divides a and b divides that too, and any number that divides b and a mod b divides a. The common divisors are the same.

## recall: In trial division, why do you never have to check that d is prime?
All smaller primes have been divided out already, so a composite d can no longer divide the rest.

## recall: For which operations may you reduce modulo m in between, and for which not?
Addition, subtraction and multiplication are safe. Division is not.

## recall: What does Python give for -7 % 5, and why is that handy?
3. The result has the sign of the divisor, so with a positive n the index `(i - 1) % n` is always valid, even for i = 0.
