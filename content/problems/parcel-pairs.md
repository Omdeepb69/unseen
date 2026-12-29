---
id: parcel-pairs
title: All combined weights
level: 5
concepts: [fft, divide-conquer]
lookalikes: [dp-knapsack, frequency, prefix-sums]
tier: contest
minutes: 50
signature: def pair_weights(left: list[int], right: list[int]) -> list[int]:
tell: For every total, count the pairs with one item from each side. The positions add up.
transfer: true
related: [badge-shares]
---
# Statement
A lift always carries exactly two parcels: one from the left hall and one from the right hall. `left[w]` is the number of parcels in the left hall that weigh `w` kilograms, and `right[w]` is the same for the right hall. The parcels are all different.

For each possible total weight from 0 to `len(left) + len(right) - 2`, return how many pairs have this total.

# Constraints
- 1 ≤ len(left), len(right) ≤ 50,000
- 0 ≤ left[w], right[w] ≤ 100

# Hints
1. For the total 7, which weights can be combined? Write the sum. Do you know this pattern from multiplying polynomials?
2. If you take `left` and `right` as coefficients, the answer is the list of coefficients of the product. How else can a polynomial be described, so that multiplying is cheap?
3. By its values at enough points. Choose the points so that they come in pairs x and −x, on every level. Then both halves of the work share their results.
4. Modulo the prime 998,244,353 there are suitable points for each power of two up to 2²³. No answer exceeds 500,000,000, so the remainder is the answer itself.

# Coach
## Which sum gives the number of pairs with total weight 7?
- ( ) left[7] + right[7] :: Parcels of 7 kg in one hall need a parcel of 0 kg from the other.
- (x) left[0]·right[7] + left[1]·right[6] + ... + left[7]·right[0] :: Each split of 7 gives left · right pairs. This is coefficient 7 of a product of polynomials.
- ( ) (left[0] + ... + left[7]) · (right[0] + ... + right[7]) :: That counts all pairs with at most 7 kg on each side.

## Both lists have 50,000 entries. How many points does the transform need?
- ( ) 50,000 :: The product is longer than each factor. With too few points its end is added to its beginning.
- ( ) 2,500,000,000 :: That is the number of products in the direct method.
- (x) 131,072, the first power of two from 99,999 on :: The product has 99,999 coefficients. A power of two is needed so that the halving works to the end.

## Why is it safe to calculate modulo 998,244,353?
- (x) The largest possible answer is 50,000 · 100 · 100, which is smaller :: So the remainder is the number itself. With larger inputs you would need a second prime.
- ( ) Remainders never change a sum of products :: They do, as soon as the true value passes the modulus.
- ( ) Because the modulus is prime :: That ensures that inverses exist, not that results are small enough.

# Brute
time: O(n · m)
space: O(n + m)
Combine each weight on the left with each weight on the right, and add the number of pairs to the total.

```python
def pair_weights(left, right):
    out = [0] * (len(left) + len(right) - 1)
    for i, a in enumerate(left):
        for j, b in enumerate(right):
            out[i + j] += a * b
    return out
```

# Optimal
time: O(n log n)
space: O(n)
Treat both lists as polynomials. Compute their values at n powers of a root of 1 modulo 998,244,353, multiply value by value, and transform back. The transform splits a list into even and odd places. One pass over the half results gives the values at x and at −x.

```python
P = 998_244_353

def transform(a, w):
    n = len(a)
    if n == 1:
        return a
    square = w * w % P
    even = transform(a[::2], square)
    odd = transform(a[1::2], square)
    low, high, x = [], [], 1
    for e, o in zip(even, odd):
        t = x * o % P
        low.append((e + t) % P)          # value at x
        high.append((e - t) % P)         # value at -x
        x = x * w % P
    return low + high

def pair_weights(left, right):
    need = len(left) + len(right) - 1
    n = 1
    while n < need:
        n *= 2
    w = pow(3, (P - 1) // n, P)
    a = transform(left + [0] * (n - len(left)), w)
    b = transform(right + [0] * (n - len(right)), w)
    product = [x * y % P for x, y in zip(a, b)]
    back = transform(product, pow(w, -1, P))
    scale = pow(n, -1, P)
    return [x * scale % P for x in back[:need]]
```

# Idiomatic
time: O(n^1.58), in C
space: O(n)
Let Python's big integers do it. Write each list as one huge number with 4 bytes per entry. No total exceeds 500,000,000, so no field overflows into the next. One multiplication, then cut the result into fields. For these sizes this is the fastest version in pure Python.

```python
def pair_weights(left, right):
    def pack(counts):
        data = b"".join(x.to_bytes(4, "little") for x in counts)
        return int.from_bytes(data, "little")

    size = len(left) + len(right) - 1
    data = (pack(left) * pack(right)).to_bytes(4 * size, "little")
    return [int.from_bytes(data[i:i + 4], "little")
            for i in range(0, 4 * size, 4)]
```

# Correctness
**Product.** A pair with weights i and j has the total i + j, and there are left[i] · right[j] such pairs. Adding over all i + j = s gives coefficient s of the product.

**Values.** The product has `need` coefficients. A polynomial with at most n coefficients is determined by its values at n different points, and n ≥ need.

**Halving.** P(x) = E(x²) + x · O(x²). The points are the powers of w with wⁿ = 1. The point n/2 places later is −x, since w to the n/2 is −1. Its square is the same, so E and O serve both. The squares are the n/2 powers of w², and the same argument holds one level down.

**Back.** Transforming with 1/w and dividing by n restores the coefficients, because the sum of all powers of a root of 1 other than 1 is zero. All true answers are below the prime, so the remainders are exact.

# Wrong turns
- Making a transform of length max(len(left), len(right)). The result wraps around: heavy totals are added to light ones.
- Calculating with complex floats and forgetting to round. 2.9999999 becomes 2 with `int`.
- Listing all parcels one by one. With 5,000,000 parcels per hall there are 25,000,000,000,000 pairs.

# Interview
- What is a simpler method that beats n²? => Karatsuba: split both lists in half and compute three half products instead of four, using (a + b)(c + d) − ac − bd. That gives n^1.58 steps.
- What if the counts were up to 1,000,000? => The answers could pass the prime. Transform with two or three primes and combine the remainders with the Chinese remainder theorem.
- What if both parcels come from the same hall? => Square the list, subtract the pairs of a parcel with itself, and halve the result.

# Edge cases
- Both lists have one entry: only the total 0.
- Lists of different lengths.
- A hall without any parcels: only zeros.
- Zeros at the end stay in the result.

# Bug
tag: overflow
The transform length is chosen from the longer list, not from the length of the product. Totals beyond that wrap around and are added at the beginning, and entries are missing at the end.

```python
P = 998_244_353

def transform(a, w):
    n = len(a)
    if n == 1:
        return a
    even = transform(a[::2], w * w % P)
    odd = transform(a[1::2], w * w % P)
    low, high, x = [], [], 1
    for e, o in zip(even, odd):
        low.append((e + x * o) % P)
        high.append((e - x * o) % P)
        x = x * w % P
    return low + high

def pair_weights(left, right):
    n = 1
    while n < max(len(left), len(right)):
        n *= 2
    w = pow(3, (P - 1) // n, P)
    a = transform(left + [0] * (n - len(left)), w)
    b = transform(right + [0] * (n - len(right)), w)
    back = transform([x * y % P for x, y in zip(a, b)],
                     pow(w, -1, P))
    scale = pow(n, -1, P)
    need = len(left) + len(right) - 1
    return [x * scale % P for x in back[:need]]
```

# Tests
```tests
entry = "pair_weights"
examples = [
    (([1, 2], [3, 4]), [3, 10, 8], "total 1: 1 · 4 + 2 · 3 pairs"),
    (([0, 0, 1], [0, 5]), [0, 0, 0, 5], "one parcel of 2 kg with one of five of 1 kg"),
]
edges = [(([2], [3]), "single"), (([0, 0], [0, 0, 0]), "zeros"), (([1, 1, 1], [1]), "different lengths"), (([100, 100, 100], [100, 100, 100]), "largest counts")]
def gen(rng):
    return ([rng.randint(0, 9) for _ in range(rng.randint(1, 8))], [rng.randint(0, 9) for _ in range(rng.randint(1, 8))])
def big(rng, n): return ([rng.randint(0, 100) for _ in range(n)], [rng.randint(0, 100) for _ in range(n)])
sizes = [1000, 3000, 8000]
```
