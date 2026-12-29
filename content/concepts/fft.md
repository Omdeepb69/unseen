---
id: fft
claim: Half of the points give the other half for free. That turns n² multiplications into n log n.
minutes: 32
---
## say: School multiplication is n²
Multiply two numbers of 100,000 digits the way you learned in school. Every digit meets every digit: 10,000,000,000 small products.

The same pattern appears for polynomials: (1 + 2x)(3 + 4x) multiplies each coefficient with each. And in counting: if a list says how many ways there are to reach each sum with one die, combining two dice does the same thing.

Is it really necessary that everything meets everything?

## say: How much of this do you need?
For interviews: none. FFT is the engine behind audio, images, radio and the multiplication of huge numbers, and it decides a few hard contest problems.

Read it once for its idea, which is among the most beautiful in computing. The code is short. In practice you call a library or use the trick at the end of this lesson.

## predict: Collecting by degree
Coefficient lists start with the constant. What is (1 + 2x) · (3 + 4x)?

```python
def multiply(a, b):
    out = [0] * (len(a) + len(b) - 1)
    for i, x in enumerate(a):
        for j, y in enumerate(b):
            out[i + j] += x * y
    return out

print(multiply([1, 2], [3, 4]))
```

- ( ) [3, 8] :: That multiplies place by place. The mixed products 1·4 and 2·3 are missing.
- (x) [3, 10, 8] :: 1·3, then 1·4 + 2·3, then 2·4. Entry k collects all pairs whose positions add up to k.
- ( ) [3, 4, 6, 8] :: Those are the four products, not yet collected by power of x.

## say: Another way to describe a polynomial
Two points determine a line. Three points determine a parabola. In general, n points determine a polynomial with n coefficients.

So a polynomial can be stored as a list of **values** at agreed points. In that form, multiplication is trivial: if A(5) = 7 and B(5) = 3, then the product has the value 21 at 5. One multiplication per point.

The plan:

1. Coefficients → values
2. Multiply value by value
3. Values → coefficients

Step 2 is O(n). But computing one value costs n steps, so step 1 is O(n²) again. Unless we choose the points cleverly.

## quiz: How many points?
A has 4 coefficients, B has 3. How many points do you need to recover the product?

- ( ) 4, the longer of the two :: The product is longer than both factors. With 4 points, different polynomials would fit.
- ( ) 12, one per pair :: That is the number of products in the direct method, not the number of unknowns.
- (x) At least 6 :: The highest powers are x³ and x², so the product reaches x⁵ and has 6 coefficients. Usually you round up to 8.

## say: Two points for the price of one
Split a polynomial into even and odd powers:

P(x) = 5 + 2x + 7x² + 4x³ = (5 + 7x²) + x · (2 + 4x²)

With E(y) = 5 + 7y and O(y) = 2 + 4y, this is P(x) = E(x²) + x · O(x²).

Now look at −x. The square is the same:

- P(x) = E(x²) + x · O(x²)
- P(−x) = E(x²) − x · O(x²)

Compute E and O **once** and you have two values of P. With n points in pairs ±x, you need E and O at only n/2 points, and both have n/2 coefficients. Two half-size problems plus n steps: the recurrence of merge sort in [[divide-conquer]], O(n log n).

## say: The pairs must survive
There is a catch. The half-size problems use the points x². For the trick to work again, the squares must also come in pairs ±.

Take 1 and −1. Their square is 1. One level more: we need y² = −1. Among real numbers this does not exist.

Two worlds have what we need. The complex numbers, with points on a circle. And, easier on the eye, **remainders modulo a prime**. Modulo 17, 4² = 16 ≡ −1.

Take the powers of 2 modulo 17: 1, 2, 4, 8, 16, 15, 13, 9. Then the next would be 1 again.

## predict: What squaring does to them
What does this print?

```python
points = [pow(2, i, 17) for i in range(8)]
print([x * x % 17 for x in points])
```

- (x) [1, 4, 16, 13, 1, 4, 16, 13] :: Eight points become four, each twice, because points i and i + 4 are x and −x. The four are the even powers, and they pair up again.
- ( ) [1, 4, 16, 64, 256, 225, 169, 81] :: These are the squares before the remainder is taken.
- ( ) [1, 4, 16, 13, 9, 15, 2, 8] :: Squaring can never give 8 different values here, since x and −x have the same square.

## key: Why it is fast
Choose as points the n powers of a number w with wⁿ = 1. The second half are the negatives of the first half. Their squares are the n/2 powers of w².

So one level halves both the coefficients and the points, and the values of E and O serve two points each.

## watch: The transform on four values
Modulo 17 with w = 4: the points are 1, 4, 16, 13. The two calls work with w² = 16, so with the points 1 and −1.

```python
def ntt(a, w, p):
    n = len(a)
    if n == 1:
        return a
    even = ntt(a[0::2], w * w % p, p)
    odd = ntt(a[1::2], w * w % p, p)
    out = [0] * n
    x = 1                               # current point
    for i in range(n // 2):
        t = x * odd[i] % p
        out[i] = (even[i] + t) % p              # at x
        out[i + n // 2] = (even[i] - t) % p     # at -x
        x = x * w % p
    return out

print(ntt([5, 2, 7, 4], 4, 17))
```

## say: The way back
From values to coefficients you could solve equations. But something better holds: **apply the same transform again**, with the inverse of w, and divide everything by n.

Why? The value at point wⁱ is the sum of aⱼ · wⁱʲ. Transforming back multiplies by w⁻ⁱᵏ and adds over all i. For j = k every term is 1, so you get n · aₖ. For j ≠ k you add up all powers of some root r = wʲ⁻ᵏ. Multiplying this sum by r only reorders it, so it must be 0.

This version with remainders is called NTT, number theoretic transform. It is exact. The prime 998,244,353 is popular since it is 119 · 2²³ + 1, which allows lengths up to 2²³. A suitable w for length n is `pow(3, (p - 1) // n, p)`.

## fix: The ends run into each other
`product(a, b)` multiplies two polynomials. For `[1, 1]` and `[1, 1]` it gives `[2, 2]` instead of `[1, 2, 1]`. The transform itself is right.

- hint: How many coefficients does the product have, and how many points are used?
- hint: With too few points, xⁿ is the same as 1, so high powers are added to low ones.
- hint: The length must be a power of two that is at least len(a) + len(b) − 1.

```python
P = 998_244_353

def ntt(a, w):
    n = len(a)
    if n == 1:
        return a
    even, odd = ntt(a[::2], w * w % P), ntt(a[1::2], w * w % P)
    out, x = [0] * n, 1
    for i in range(n // 2):
        t = x * odd[i] % P
        out[i] = (even[i] + t) % P
        out[i + n // 2] = (even[i] - t) % P
        x = x * w % P
    return out

def product(a, b):
    need = max(len(a), len(b))
    n = 1
    while n < need:
        n *= 2
    w = pow(3, (P - 1) // n, P)
    fa = ntt(a + [0] * (n - len(a)), w)
    fb = ntt(b + [0] * (n - len(b)), w)
    back = ntt([x * y % P for x, y in zip(fa, fb)], pow(w, -1, P))
    scale = pow(n, -1, P)
    return [x * scale % P for x in back[:len(a) + len(b) - 1]]
```

```tests
entry = "product"
cases = [(([1, 1], [1, 1]), [1, 2, 1], "wraps around"), (([1, 2], [3, 4]), [3, 10, 8]), (([5], [7]), [35], "constants"), (([1, 2, 3, 4], [1, 0, 1]), [1, 2, 4, 6, 3, 4])]
```

```solution
P = 998_244_353

def ntt(a, w):
    n = len(a)
    if n == 1:
        return a
    even, odd = ntt(a[::2], w * w % P), ntt(a[1::2], w * w % P)
    out, x = [0] * n, 1
    for i in range(n // 2):
        t = x * odd[i] % P
        out[i] = (even[i] + t) % P
        out[i + n // 2] = (even[i] - t) % P
        x = x * w % P
    return out

def product(a, b):
    need = len(a) + len(b) - 1
    n = 1
    while n < need:
        n *= 2
    w = pow(3, (P - 1) // n, P)
    fa = ntt(a + [0] * (n - len(a)), w)
    fb = ntt(b + [0] * (n - len(b)), w)
    back = ntt([x * y % P for x, y in zip(fa, fb)], pow(w, -1, P))
    scale = pow(n, -1, P)
    return [x * scale % P for x in back[:len(a) + len(b) - 1]]
```

## say: What Python really uses
**Python's own integers.** They multiply in C, and for large numbers they use Karatsuba's method: three half-size products instead of four, about n^1.58 steps.

You can lend this speed to polynomials. Write the coefficients into one huge number, each in a field wide enough that nothing overflows into the next. Multiply the two numbers once. Read the fields.

With fields of 100 (two decimal digits): [1, 2] is 0201 and [3, 4] is 0403. Their product is 81003, read as 08 10 03: the coefficients 3, 10, 8.

## write: One multiplication for everything
Multiply two lists of non-negative whole numbers as polynomials with a **single** multiplication of Python integers. Return the list of len(a) + len(b) − 1 coefficients.

Find the field width first: how large can one coefficient of the product get?

- hint: A coefficient is a sum of at most min(len(a), len(b)) products, each at most max(a) · max(b).
- hint: Use whole bytes per field. `x.to_bytes(width, "little")` writes a number, and `int.from_bytes(data, "little")` reads one.
- hint: Join the fields with b"".join(...), multiply, turn the result into bytes and cut it into pieces of `width`.

```python
def packed_product(a, b):
    pass
```

```tests
entry = "packed_product"
cases = [(([1, 2], [3, 4]), [3, 10, 8]), (([5], [7]), [35], "constants"), (([0, 0], [0, 0, 0]), [0, 0, 0, 0], "all zero"), (([10**9, 10**9], [10**9, 10**9]), [10**18, 2 * 10**18, 10**18], "large values"), (([1, 0, 0], [1]), [1, 0, 0], "zeros at the end")]
def big(rng, n): return ([rng.randint(0, 1000) for _ in range(n)], [rng.randint(0, 1000) for _ in range(n)])
sizes = [1000, 4000, 12000]
```

```solution
def packed_product(a, b):
    largest = min(len(a), len(b)) * max(a) * max(b)
    width = largest.bit_length() // 8 + 1
    size = len(a) + len(b) - 1

    def pack(items):
        return int.from_bytes(
            b"".join(x.to_bytes(width, "little") for x in items),
            "little")

    data = (pack(a) * pack(b)).to_bytes(size * width, "little")
    return [int.from_bytes(data[i:i + width], "little")
            for i in range(0, size * width, width)]
```

## say: Complex numbers, and when to stay away
The original FFT uses points on the complex unit circle, `cmath.exp(2j * pi * i / n)`. The code is the same. Results are floats, so round them. With large coefficients the errors pass 0.5 and results become wrong, while NTT stays exact modulo its prime.

Do not use either one if:

- the lists are short. Below a few hundred entries the double loop is faster in Python.
- the operation is not a sum of products. For "best sum of two positions", with max in place of plus, −x has no counterpart and the trick fails.

## recall: Why does multiplying polynomials become easy when they are stored as values?
The value of a product at a point is the product of the values there. So one multiplication per point is enough, instead of every coefficient meeting every other.

## recall: How do half of the points give the other half for free?
P(x) = E(x²) + x·O(x²), and P(−x) = E(x²) − x·O(x²). The values of E and O are computed once and used for both x and −x.

## recall: Why must the points be powers of a root of 1?
After squaring, the remaining points must again come in pairs x and −x, at every level. The powers of w with wⁿ = 1 and n a power of two have this property.

## recall: What happens if the transform length is smaller than the product's length?
The points satisfy xⁿ = 1, so coefficient n is added to coefficient 0, and so on. The end of the result wraps around onto its beginning.

## recall: What is the quickest practical way to multiply long integer polynomials in plain Python?
Pack the coefficients into two huge integers with fields wide enough for any result coefficient, multiply once, and cut the product into fields.
