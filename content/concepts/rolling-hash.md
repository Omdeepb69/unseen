---
id: rolling-hash
claim: Compare fingerprints in O(1), and choose them so that nobody can predict a collision.
minutes: 28
---
## say: Comparing the same letters again
Does any block of 1,000 letters appear twice in a text of 100,000 letters? The direct way puts every block into a set.

Python copies 1,000 letters per block and then reads them again to hash them. Neighbouring blocks share 999 letters, so almost all of that reading repeats.

[[sliding-window]] solved this for sums: one value enters, one leaves. Can a string's **hash** be updated the same way?

## say: How likely is it?
Rolling hashes do come up in interviews: "find repeated substrings of length k" and "longest duplicated substring" are the usual forms. For the first, a set of slices is often accepted, and the rolling hash is the follow-up.

In contests it is a general tool, since it compares **any** two substrings in O(1). Outside, the same idea finds duplicated blocks in backup and file-sync tools.

## say: A string as a number
Sum the letter codes? Then `ab` and `ba` collide. Position must count.

Read the string as a number in some base B, as you read 472 as 4·100 + 7·10 + 2:

h("cab") = c·B² + a·B + b

Adding a letter on the right: multiply by B and add the letter. The numbers grow without limit, so take everything modulo a large prime M, as in [[modular]].

Dropping the letter on the left: it was multiplied by Bᵏ⁻¹, so subtract letter · Bᵏ⁻¹.

## predict: Rolling with decimal digits
With B = 10 and no modulus, you can check the arithmetic by eye. The window is 3 wide. What prints?

```python
digits = [4, 7, 2, 9]
h = 472
h = (h - digits[0] * 100) * 10 + digits[3]
print(h)
```

- (x) 729 :: Remove 400, shift 72 to 720, add 9.
- ( ) 4729 :: That appends without removing the oldest digit.
- ( ) 329 :: The oldest digit stands in the hundreds place, so it is worth 400, not 4 · 100 taken after the shift.

## watch: The rolling window
`old` leaves and `ch` enters. The hash is updated with three operations, whatever the width k.

```python
def block_hashes(s, k, base=257, mod=1_000_003):
    top = pow(base, k - 1, mod)     # weight of the oldest
    h = 0
    out = []
    for right, ch in enumerate(s):
        if right >= k:
            old = ord(s[right - k])
            h = (h - old * top) % mod
        h = (h * base + ord(ch)) % mod
        if right >= k - 1:
            out.append(h)
    return out

print(block_hashes("abcabc", 3))
```

## quiz: Equal hashes
Two blocks have the same hash modulo M. What do you know?

- ( ) They are equal :: There are far more strings than remainders, so different strings must sometimes share one.
- (x) They may be equal; different hashes would prove them different :: The hash is computed from the letters, so equal strings always agree. The reverse is only likely.
- ( ) Nothing at all :: It is strong evidence. With M near 2⁶¹ two given different blocks of 1,000 letters agree with a chance below one in 10¹⁵.

## say: How large must M be?
With n blocks there are about n²/2 pairs, and **any** pair may collide. For n = 100,000 that is 5,000,000,000 pairs.

With M near 10⁹ you should expect several false matches. This is the birthday effect. With M = 2⁶¹ − 1, which is prime, the expected number is close to zero. Python integers do not overflow, so one large modulus is enough. In C++ or Java people often use two smaller ones.

The base matters too. If B is fixed and public, someone can construct strings that collide. Choose B **at random** when the program starts.

## say: Any substring, any time
The rolling window has one width. For all widths, store prefix hashes: H[i] is the hash of the first i letters. This is the idea of a running total.

H[r] contains the letters before l too, multiplied by Bʳ⁻ˡ. Remove them:

hash of s[l:r] = H[r] − H[l] · Bʳ⁻ˡ (mod M)

With the powers of B in a table, comparing two substrings costs O(1).

## key: What a hash can prove
Different hashes prove that strings differ. Equal hashes only suggest that they are equal.

So either verify the letters when hashes agree, or use a huge modulus with a random base and accept a chance of error far below that of a hardware fault.

## order: Prefix hashes
Order the lines. The check compares the hashes of equal pieces and of different pieces.

```python
B, M = 911, (1 << 61) - 1
def build(s):
    H, P = [0], [1]
    for ch in s:
        H.append((H[-1] * B + ord(ch)) % M)
        P.append(P[-1] * B % M)
    return H, P
def piece(H, P, l, r):
    return (H[r] - H[l] * P[r - l]) % M
```

```distract
    return (H[r] - H[l]) % M
    return (H[r] - H[l] * P[l]) % M
```

```check
H, P = build("abcxabc")
assert piece(H, P, 0, 3) == piece(H, P, 4, 7)
assert piece(H, P, 0, 3) != piece(H, P, 1, 4)
assert piece(H, P, 2, 2) == 0
```

## fix: The window forgets the wrong thing
Return whether any block of `k` letters appears twice. The code misses real duplicates, because old letters never fully leave the hash. One line is wrong.

- hint: Take digits and base 10 again: 472 to 729. What weight does the 4 have before the shift?
- hint: When a letter leaves a window of k letters, k − 1 letters stand to its right.

```python
def has_repeat(s, k):
    B, M = 911_382_323, (1 << 61) - 1
    top = pow(B, k, M)
    h, seen = 0, set()
    for right, ch in enumerate(s):
        if right >= k:
            h = (h - ord(s[right - k]) * top) % M
        h = (h * B + ord(ch)) % M
        if right >= k - 1:
            if h in seen:
                return True
            seen.add(h)
    return False
```

```tests
entry = "has_repeat"
cases = [(("abcxabc", 3), True), (("abcdefg", 2), False), (("aaaa", 3), True, "overlapping"), (("ab", 3), False, "k too long"), (("banana", 3), True), (("xaybzab", 2), False)]
```

```solution
def has_repeat(s, k):
    B, M = 911_382_323, (1 << 61) - 1
    top = pow(B, k - 1, M)
    h, seen = 0, set()
    for right, ch in enumerate(s):
        if right >= k:
            h = (h - ord(s[right - k]) * top) % M
        h = (h * B + ord(ch)) % M
        if right >= k - 1:
            if h in seen:
                return True
            seen.add(h)
    return False
```

## run: When plain slices win
Python's slicing and hashing run in C. Compare a set of slices with a rolling hash. Then raise k to 20,000 and look again.

```python
from random import choice
from time import perf_counter

B, M = 911_382_323, (1 << 61) - 1

def slices(s, k):
    n = len(s) - k + 1
    return len({s[i:i + k] for i in range(n)})

def rolling(s, k):
    top, h, seen = pow(B, k - 1, M), 0, set()
    for i, ch in enumerate(s):
        if i >= k:
            h -= ord(s[i - k]) * top
        h = (h * B + ord(ch)) % M
        if i >= k - 1:
            seen.add(h)
    return len(seen)

s = "".join(choice("ab") for _ in range(30_000))
for k in (10, 1_000):
    for f in (slices, rolling):
        start = perf_counter()
        f(s, k)
        ms = (perf_counter() - start) * 1000
        print(k, f.__name__, round(ms, 1), "ms")
```

## write: Shifted by how much?
`a` and `b` have the same length. If `b` can be made from `a` by moving some letters from the front to the back, return the smallest number moved. Otherwise return -1. `"abcde"` and `"cdeab"` give 2.

Do it with a rolling hash over `a + a`, and verify with a real comparison when the hashes agree.

- hint: Every rotation of a is a block of length n in a + a, starting at 0 to n − 1.
- hint: Compute the hash of b once, then roll a window of width n over a + a.
- hint: On equal hashes, compare the slice with b before you answer.

```python
def rotation(a, b):
    pass
```

```tests
entry = "rotation"
cases = [(("abcde", "cdeab"), 2), (("abc", "abc"), 0, "no move"), (("abc", "acb"), -1, "same letters"), (("", ""), 0, "empty"), (("aab", "aba"), 1), (("ab", "abc"), -1, "lengths differ")]
def big(rng, n):
    return ("a" * n + "b" + "a" * n, "a" * (n + 1) + "b" + "a" * (n - 1))
sizes = [5000, 15000, 45000]
```

```solution
from random import randrange

def rotation(a, b):
    n = len(a)
    if n != len(b):
        return -1
    if a == b:
        return 0
    M = (1 << 61) - 1
    B = randrange(1_000, M)
    top = pow(B, n - 1, M)
    want = h = 0
    for x, y in zip(a, b):
        want = (want * B + ord(y)) % M
        h = (h * B + ord(x)) % M
    for shift in range(1, n):
        old = ord(a[shift - 1])         # leaves, then re-enters
        h = ((h - old * top) * B + old) % M
        if h == want and a[shift:] + a[:shift] == b:
            return shift
    return -1
```

## recall: How do you move a rolling hash one step to the right in O(1)?
Subtract the oldest letter times B to the k − 1, multiply by B, add the new letter, and reduce modulo M.

## recall: What do equal hashes prove, and what do different hashes prove?
Different hashes prove the strings differ. Equal hashes prove nothing for certain: verify the letters, or make a collision so unlikely that you accept the risk.

## recall: Why is a modulus near 10⁹ too small when comparing 100,000 blocks with each other?
There are about 5 billion pairs and each collides with a chance near one in a billion, so false matches are expected. Use a modulus near 2⁶¹ or two independent hashes.

## recall: How do prefix hashes give the hash of s[l:r]?
H[r] − H[l] · B to the (r − l), modulo M. The multiplication lines up the letters before l so that they cancel.

## recall: When is a set of slices better than a rolling hash in Python?
When the width k is small, up to a few hundred or thousand. Slicing and hashing run in C, and there are no false matches. The cost is O(n · k) time and memory.
