---
id: advanced-number-theory
claim: Euclid's algorithm finds more than the gcd. It shows how to build the gcd from the two numbers.
minutes: 30
---
## say: Two lighthouses
One lighthouse flashes every 9 seconds, another every 15. Can you use them to measure exactly 6 seconds? Yes: 15 − 9. And 3 seconds? 2 · 9 − 15 = 3. And 2 seconds? You can try for as long as you like.

Every time you can measure has the form 9·x + 15·y with whole x and y, negative ones included. All of these are multiples of 3, the greatest common divisor.

So which values can be reached, and how do you **find** x and y?

## say: Where this is used
Interviews practically never go beyond the gcd itself. This lesson is for contests and for understanding cryptography.

Three tools, in rising order of use in contests: division under a modulus that is not prime, combining several remainder conditions into one (the Chinese remainder theorem), and testing huge numbers for primality.

## predict: Euclid once more
The gcd stays the same when you replace (a, b) by (b, a mod b). Which quotients appear for 99 and 78?

```python
a, b = 99, 78
quotients = []
while b:
    quotients.append(a // b)
    a, b = b, a % b
print(a, quotients)
```

- (x) 3 [1, 3, 1, 2, 2] :: The pairs are (99, 78), (78, 21), (21, 15), (15, 6), (6, 3). These quotients are thrown away in the plain algorithm.
- ( ) 3 [1, 3, 1, 2] :: The last step, 6 = 2 · 3 + 0, is also performed. Its remainder 0 ends the loop.
- ( ) 1 [1, 3, 1, 2, 2] :: Both numbers are divisible by 3, so the gcd cannot be 1.

## say: Remember how each remainder was made
Keep, next to each number, a recipe: how it is built from the original a and b.

- a = **1**·a + **0**·b
- b = **0**·a + **1**·b

Each step of Euclid computes `r = older − q · newer`. Do the same with the recipes:

- x of r = x of older − q · x of newer
- y of r = y of older − q · y of newer

At the end the last nonzero remainder is the gcd, and its recipe is the x and y you wanted. The quotients that the plain version throws away are all you need. This is the **extended** Euclidean algorithm.

## watch: Recipes for 99 and 78
At every moment `r0 == x0 * 99 + y0 * 78`. Check it at one of the steps.

```python
def ext_gcd(a, b):
    r0, x0, y0 = a, 1, 0
    r1, x1, y1 = b, 0, 1
    while r1:
        q = r0 // r1
        r0, r1 = r1, r0 - q * r1
        x0, x1 = x1, x0 - q * x1
        y0, y1 = y1, y0 - q * y1
    return r0, x0, y0

g, x, y = ext_gcd(99, 78)
print(g, x, y, x * 99 + y * 78)
```

## quiz: Which totals are possible?
Weights of 21 and 35 grams, any number of each, on both sides of a scale. Which amounts can be weighed?

- ( ) Every amount from 14 upwards :: 15 is impossible: 21 and 35 are both multiples of 7, so every difference is too.
- (x) Exactly the multiples of 7 :: Extended Euclid gives x and y for 7 itself. Multiply both by k to get 7k. Nothing else is possible.
- ( ) Only multiples of 21 or 35 :: 35 − 21 = 14 is neither.

## say: Inverses for any modulus
[[modular]] found the inverse of a modulo a prime with a power. Here is the general way.

You want x with a·x ≡ 1 (mod m). That means a·x + m·y = 1 for some y. This is the extended gcd of a and m, and it exists exactly when gcd(a, m) = 1.

So x from `ext_gcd(a, m)`, reduced modulo m, is the inverse. Python does this for you: `pow(a, -1, m)`.

## say: Two clocks at once
A blinking light: x leaves 2 when divided by 5, and 3 when divided by 7. Which x?

Numbers that fit the first condition: 2, 7, 12, 17, ... in general 2 + 5·t. Put this into the second condition:

2 + 5·t ≡ 3 (mod 7), so 5·t ≡ 1 (mod 7)

This is a division: t is the inverse of 5 modulo 7, which is 3. So x = 2 + 5·3 = 17. All other solutions differ by multiples of 35.

Two conditions have become one: x ≡ 17 (mod 35). With a third condition, repeat. This is the **Chinese remainder theorem**, and it needs moduli without common factors.

## quiz: Why does the merged modulus work?
x ≡ 17 (mod 35) should say the same as both conditions together. Why are there no other solutions between 0 and 34?

- ( ) Because 17 is prime :: Its primality plays no part. Other remainders give composite results.
- ( ) Because 5 + 7 is smaller than 35 :: The sum of the moduli has nothing to do with it.
- (x) Two solutions differ by a multiple of 5 and of 7, so by a multiple of 35 :: That uses that 5 and 7 share no factor. With 4 and 6 the difference would only be a multiple of 12.

## key: One recipe, three uses
Euclid run with recipes gives x and y with a·x + b·y = gcd(a, b).

If the gcd is 1, x is the inverse of a modulo b. An inverse lets you merge two remainder conditions into one.

## fix: Merging clocks
`conditions` holds pairs (remainder, modulus), moduli without common factors. Return the smallest x ≥ 0 that fits all. The first merge works. From the third condition on the results are wrong.

- hint: After two merges, which step may you add to x without breaking the first two conditions?
- hint: x may change only in multiples of the product of **all** moduli handled so far.
- hint: Update `step` after each merge.

```python
def merge_all(conditions):
    x, step = 0, 1
    for r, m in conditions:
        t = (r - x) * pow(step, -1, m) % m
        x += step * t
        step = m
    return x
```

```tests
entry = "merge_all"
cases = [(([(2, 5), (3, 7)],), 17), (([(2, 3), (3, 5), (2, 7)],), 23, "three clocks"), (([],), 0, "no condition"), (([(0, 4), (0, 9), (0, 25)],), 0), (([(1, 2), (2, 3), (3, 5), (4, 7)],), 53)]
```

```solution
def merge_all(conditions):
    x, step = 0, 1
    for r, m in conditions:
        t = (r - x) * pow(step, -1, m) % m
        x += step * t
        step *= m
    return x
```

## say: Is this number prime?
Trial division for a number with 18 digits needs 1,000,000,000 steps. Use a **property of primes** instead: aᵖ⁻¹ ≡ 1 (mod p).

Compute aⁿ⁻¹ mod n. If it is not 1, n is certainly composite, and you know this without a factor. If it is 1, n may be prime.

May be: 561 = 3 · 11 · 17 passes this for every a that shares no factor with it. So a sharper test is needed.

## say: The square root of 1
If p is prime and y² ≡ 1 (mod p), then p divides (y − 1)(y + 1). A prime divides one of the two factors. So y is 1 or −1, nothing else.

Now write n − 1 = d · 2ˢ with d odd. Compute aᵈ, and square it s times to reach aⁿ⁻¹. For a prime this list is either 1 from the beginning, or it contains a −1 right before the first 1.

If a 1 appears after something other than −1, a third root of 1 has been found, and n is composite. This is the **Miller-Rabin** test. A composite n fools at most a quarter of all bases a.

## run: 561 is caught
The first line is the simple test for base 2. The second shows the squares: 1 follows 67, which is neither 1 nor 560. Try 1105 and 1729, and a prime such as 569.

```python
n = 561
print(pow(2, n - 1, n))

d, s = n - 1, 0
while d % 2 == 0:
    d //= 2
    s += 1
y = pow(2, d, n)
chain = [y]
for _ in range(s):
    y = y * y % n
    chain.append(y)
print(chain)
```

## write: A primality test for big numbers
Return whether `n` is prime, for n up to 10¹⁸. Use the bases 2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37. It is proven that no composite number below 3 · 10²³ passes all twelve, so the answer is certain.

- hint: First handle n < 2 and divisibility by the bases themselves. n may be equal to a base.
- hint: For each base compute y = pow(a, d, n). If y is 1 or n − 1, this base finds nothing.
- hint: Otherwise square y up to s − 1 times. If n − 1 never appears, n is composite.

```python
def is_prime(n):
    pass
```

```tests
entry = "is_prime"
cases = [((561,), False, "passes the simple test"), ((999_999_999_989,), True), ((1,), False), ((2,), True), ((37,), True, "a base"), ((1_000_000_007 * 998_244_353,), False, "two large factors"), ((3215031751,), False, "fools 2, 3, 5 and 7"), ((0,), False), ((1369,), False, "square of a base")]
def big(rng, n): return (n,)
sizes = [1000000007, 100000000000031, 999999999999999989]
```

```solution
def is_prime(n):
    bases = (2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37)
    if n < 2:
        return False
    for p in bases:
        if n % p == 0:
            return n == p
    d, s = n - 1, 0
    while d % 2 == 0:
        d //= 2
        s += 1
    for a in bases:
        y = pow(a, d, n)
        if y in (1, n - 1):
            continue
        for _ in range(s - 1):
            y = y * y % n
            if y == n - 1:
                break
        else:
            return False
    return True
```

## say: Where the limits are
- **Moduli with a common factor**: x ≡ 1 (mod 4) and x ≡ 2 (mod 6) contradict each other, one says odd and the other even. Merge only if the remainders agree modulo the gcd, and use the least common multiple as the new modulus.
- **Composite, but which factors?** Miller-Rabin does not tell you. Up to about 10¹² use trial division with primes from a [[sieve]]. Beyond that, Pollard's rho method is the usual next step.
- **Many small numbers**: a sieve is faster than testing each one.

## recall: What does the extended Euclidean algorithm return besides the gcd, and how does it track it?
x and y with a·x + b·y = gcd. Each remainder carries its recipe, and the recipes go through the same step as the numbers: older − q · newer.

## recall: When does a·x ≡ 1 (mod m) have a solution, and why?
Exactly when gcd(a, m) = 1. The equation means a·x + m·y = 1, and such combinations reach only multiples of the gcd.

## recall: How do you merge x ≡ r₁ (mod m₁) and x ≡ r₂ (mod m₂)?
Write x = r₁ + m₁·t. Solve for t modulo m₂ with the inverse of m₁. The result is valid modulo m₁·m₂, if the moduli share no factor.

## recall: Why is aⁿ⁻¹ ≡ 1 (mod n) not a proof that n is prime?
Some composite numbers pass for every base without a common factor, for example 561. The condition is necessary for primes, not sufficient.

## recall: What extra fact does Miller-Rabin use?
Modulo a prime, the only square roots of 1 are 1 and −1. If repeated squaring reaches 1 from any other value, the number is composite.
