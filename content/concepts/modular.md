---
id: modular
claim: Take remainders at every step of +, − and ×. Division is the one step that needs a new idea.
minutes: 26
---
## say: Three digits of a giant
What are the last three digits of 2 multiplied by itself a million times?

Python can compute the whole number. It has 301,030 digits, and you would throw away 301,027 of them. The work goes into digits nobody asked for.

The last three digits are the remainder after dividing by 1,000. The question of this lesson: can you keep only the remainder **from the start** and never build the giant?

## say: When this matters
In interviews you meet it in one form: "the answer can be huge, return it modulo 1,000,000,007". That needs the first half of this lesson, reducing as you go. It takes one extra line.

The second half, dividing under a modulus, is almost never asked in an interview. It belongs to contests, cryptography and hashing.

## predict: Do the lost digits matter?
Keep only the last two digits of each factor, then multiply. What prints?

```python
print(1234 * 5678 % 100, 34 * 78 % 100)
```

- ( ) 52 32 :: 34 × 78 is 2,652, so its last two digits are 52, not 32.
- (x) 52 52 :: 1234 = 12 · 100 + 34. The part with the 100 only ever adds multiples of 100, which a remainder ignores.
- ( ) 6652 2652 :: Those are remainders by 10,000. `% 100` keeps two digits.

## say: Why it is allowed
Write a = q·m + r, where r is the remainder of a. In the same way b = t·m + s.

- a + b = (q + t)·m + (r + s)
- a · b = (something)·m + r·s

In both lines the first part is a multiple of m, so it vanishes. The remainder of a sum or product depends **only on the remainders** of its parts. You may reduce after every step, as often as you like, and the final remainder is the same.

When a and b have the same remainder, we write a ≡ b (mod m), read "a is congruent to b".

## run: The price of not reducing
Both loops give the same answer. Compare the time, then double `steps`. The first loop drags a growing number along. The second never holds more than a few digits.

```python
from time import perf_counter

steps, m = 40_000, 1_000_000_007

start = perf_counter()
x = 1
for _ in range(steps):
    x = x * 3
print(x % m, round(perf_counter() - start, 4))

start = perf_counter()
y = 1
for _ in range(steps):
    y = y * 3 % m
print(y, round(perf_counter() - start, 4))
```

## predict: Below zero
Subtraction may dip under zero. What does Python print?

```python
print((2 - 5) % 7, -8 % 7)
```

- ( ) -3 -1 :: That is what C++ and Java give. They round division towards zero.
- (x) 4 6 :: Python's remainder has the sign of the divisor: −3 = (−1)·7 + 4. In other languages write ((x % m) + m) % m.
- ( ) 3 1 :: Dropping the minus sign changes the number. 3 and −3 have different remainders by 7.

## quiz: The exponent is different
You need a to the power b, modulo m. Which rewriting is **wrong**?

- ( ) Reduce a by m before starting :: Safe. A power is repeated multiplication, and factors may be reduced.
- ( ) Reduce after every multiplication :: Safe, and it is the whole point: numbers stay below m².
- (x) Reduce b by m before starting :: b counts multiplications. It is not a factor. 2⁵ mod 5 is 2, but reducing the exponent gives 2⁰ = 1.

## say: A million multiplications are too many
Reducing keeps the numbers small, but the loop still runs b times. Contest exponents reach 10¹⁸.

Look for repeated work: a⁸ is a⁴ · a⁴, and a⁴ is a² · a². **Three** multiplications instead of seven. For 13, use 13 = 8 + 4 + 1:

a¹³ = a⁸ · a⁴ · a

So keep squaring a, and multiply the current square into the result whenever the exponent needs it. The exponent needs it when its last binary digit is 1, which means it is odd. Each round halves the exponent, so 10¹⁸ takes 60 rounds.

## watch: Squaring towards 3¹³
Watch `b` halve. `result` changes only when `b` is odd. At every step, `result · aᵇ` has the same remainder as the original power.

```python
def power(a, b, m):
    result = 1
    a %= m
    while b > 0:
        if b % 2 == 1:           # this square is needed
            result = result * a % m
        a = a * a % m            # next square
        b //= 2
    return result

print(power(3, 13, 1000), 3 ** 13)
```

## say: Division breaks
8 / 2 = 4. Now work modulo 6. The remainder of 8 is 2, and 2 / 2 = 1. But 4 is not congruent to 1 modulo 6. Dividing remainders gave a wrong answer.

So replace division. Dividing by 3 is multiplying by the number that turns 3 into 1. Modulo 7 such a number exists among the whole numbers: 3 · 5 = 15 ≡ 1. So 5 is the **inverse** of 3 modulo 7, and multiplying by 5 undoes multiplying by 3.

When does one exist? Multiply 1 to 6 by 3 and look.

## predict: Every remainder, reshuffled
What does this print?

```python
print([3 * i % 7 for i in range(1, 7)])
```

- (x) [3, 6, 2, 5, 1, 4] :: All six values appear, each once. So 1 appears somewhere, and its position is the inverse of 3.
- ( ) [3, 6, 9, 12, 15, 18] :: These are the products before the remainder is taken.
- ( ) [3, 6, 2, 3, 6, 2] :: If 3i and 3j had the same remainder, 7 would divide 3(i − j). 7 is prime and divides neither part.

## say: The shuffle gives a formula
Let p be prime and a not a multiple of p. The numbers a·1, a·2, ..., a·(p−1) are the numbers 1 to p−1 in another order. So both lists have the same product:

aᵖ⁻¹ · (1·2·...·(p−1)) ≡ 1·2·...·(p−1)

The common product is not divisible by p, so it can be cancelled: **aᵖ⁻¹ ≡ 1**. This is Fermat's little theorem. Split one a off: a · aᵖ⁻² ≡ 1. The inverse of a is aᵖ⁻², and you can already compute powers fast.

In Python, use the built-ins, which are written in C: `pow(a, b, m)` for powers and `pow(a, -1, m)` for inverses. The second also works for a composite m, provided a and m share no factor. Otherwise it raises ValueError.

## key: What survives a modulus
Sums, differences and products may be reduced at any moment, because multiples of m vanish. An exponent may not. Division becomes multiplication by an inverse, and an inverse exists exactly when the divisor and m have no common factor.

## fix: The shared cost
`total` items cost `price` each, and the bill is split between `people`, always evenly. Return the share modulo the prime 1,000,000,007. The code reduces, then divides. It fails for large bills.

- hint: Try total = 1,000,000,008, price = 3, people = 2. The reduced bill is 3, and 3 // 2 is 1. The true share is 1,500,000,012.
- hint: After reducing, the bill may no longer be a multiple of `people`. Which operation replaces `//`?
- hint: Multiply by `pow(people, -1, M)`.

```python
M = 1_000_000_007

def share(total, price, people):
    bill = total % M * price % M
    return bill // people
```

```tests
entry = "share"
cases = [((1_000_000_008, 3, 2), 500_000_005, "reduced before dividing"), ((6, 4, 3), 8, "small"), ((10**18, 7, 7), 49), ((0, 5, 5), 0, "nothing bought")]
```

```solution
M = 1_000_000_007

def share(total, price, people):
    bill = total % M * price % M
    return bill * pow(people, -1, M) % M
```

## write: A fraction as a remainder
Contest problems about averages say: "if the answer is P/Q, print P · Q⁻¹ mod p". Given fractions as pairs `(a, b)`, meaning a/b, return their sum in that form for the prime p = 998,244,353. No b is a multiple of p.

Example: 1/2 + 1/2 is 1. So the inverse of 2, added to itself, must give 1.

- hint: Each fraction is one number modulo p: a times the inverse of b.
- hint: Add those numbers, reducing after every addition. No common denominator is needed.

```python
P = 998_244_353

def fraction_sum(parts):
    pass
```

```tests
entry = "fraction_sum"
cases = [(([(1, 2), (1, 2)],), 1, "two halves"), (([(1, 2)],), 499122177, "one half"), (([(1, 2), (1, 3), (1, 6)],), 1), (([],), 0, "empty"), (([(-1, 4), (5, 4)],), 1, "negative")]
```

```solution
P = 998_244_353

def fraction_sum(parts):
    total = 0
    for a, b in parts:
        total = (total + a * pow(b, -1, P)) % P
    return total
```

## recall: Why may you reduce modulo m after every addition and multiplication?
Any number is a multiple of m plus its remainder. In sums and products the multiples of m only produce more multiples of m, so the result's remainder depends on the remainders alone.

## recall: Why can you not reduce the exponent modulo m when computing a power?
The exponent counts multiplications, it is not a factor. For a prime p and a not divisible by p, the exponent may be reduced modulo p − 1, because a to the p − 1 is 1.

## recall: How does fast exponentiation reach a huge exponent b in about log₂ b rounds?
It squares the base each round and halves the exponent. The current square is multiplied into the result only when the exponent is odd, matching the binary digits of b.

## recall: When does a have an inverse modulo m, and how do you get it in Python?
Exactly when a and m share no factor above 1. Use pow(a, -1, m), which raises ValueError if there is none. For a prime m it equals pow(a, m - 2, m).

## recall: What goes wrong if you reduce a number and then divide it with //?
The remainder may not be a multiple of the divisor any more, and even when it is, the quotient can be wrong. 8 // 2 is 4, but modulo 6 the 8 becomes 2 and 2 // 2 is 1.
