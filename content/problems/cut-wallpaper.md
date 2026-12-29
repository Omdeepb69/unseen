---
id: cut-wallpaper
title: The cut wallpaper
level: 4
concepts: [kmp, z-function, rolling-hash]
lookalikes: [sliding-window, dp-strings, frequency]
tier: interview
minutes: 25
signature: def pattern_length(strip: str) -> int:
tell: A string compared with a shifted copy of itself.
transfer: true
related: [drum-motif, echoed-passage]
---
# Statement
Wallpaper is printed by repeating one pattern along the roll, always from its first motif to its last. You find an old strip. It starts at the beginning of a pattern, but the end was cut off anywhere, so the last copy may be incomplete.

Each letter in `strip` stands for one motif. Return the length of the **shortest** pattern that could have produced the strip.

# Constraints
- 1 ≤ len(strip) ≤ 200,000
- `strip` consists of capital letters.

# Hints
1. Lay a copy of the strip over the original and push it to the right. When does it fit?
2. If the pattern has length p, then every letter equals the letter p places before it. What does this say about the first n − p and the last n − p letters?
3. The strip has a beginning that equals its end, with length n − p. To make p small, which length do you want?
4. The longest proper prefix that is also a suffix is the last entry of the KMP failure table.

# Coach
## The strip has n letters. A pattern of length p fits. What must be equal?
- ( ) The first p letters and the last p letters :: Not if the last copy is cut: for ABCAB, p = 3, but the last three letters are CAB.
- (x) The first n − p letters and the last n − p letters :: That is the strip pushed by p and laid over itself.
- ( ) The strip and its reverse :: Patterns need not be symmetrical.

## What is slow about testing p = 1, 2, 3, ... one after another?
- (x) Each test may read almost the whole strip before it fails :: On AAAA...AB, each p finds its first error at the last letter. That is O(n²).
- ( ) There are too many different patterns :: For each p there is only one candidate: the first p letters.
- ( ) p must divide n, so finding the divisors is slow :: The last copy may be cut, so p need not divide n.

## What does the failure table give you directly?
- ( ) The number of copies on the strip :: That follows later from n and p.
- ( ) The most frequent motif :: Counts play no part here.
- (x) The longest beginning of the strip that is also its ending :: The longest such border b gives the smallest shift p = n − b.

# Brute
time: O(n²)
space: O(1)
Try each length p from 1 on. The pattern fits if each letter equals the letter p places before it. The first p that fits is the answer, and p = n always fits.

```python
def pattern_length(strip):
    n = len(strip)
    for p in range(1, n + 1):
        i = p
        while i < n and strip[i] == strip[i - p]:
            i += 1
        if i == n:
            return p
```

# Optimal
time: O(n)
space: O(n)
A pattern of length p fits exactly if the strip has a border of length n − p. The smallest p belongs to the longest proper border, and this is the last entry of the failure table.

```python
def pattern_length(strip):
    n = len(strip)
    fail = [0] * n
    k = 0
    for i in range(1, n):
        while k and strip[i] != strip[k]:
            k = fail[k - 1]
        if strip[i] == strip[k]:
            k += 1
        fail[i] = k
    return n - fail[-1]
```

# Idiomatic
time: O(n²) in the worst case, in C
space: O(n)
Say it directly: the smallest p for which the strip begins with its own rest. Each test copies and compares memory in C, which handles tens of thousands of letters in milliseconds. For 200,000 letters in the worst case it takes a few seconds, so know the linear version too.

```python
def pattern_length(strip):
    return next(p for p in range(1, len(strip) + 1)
                if strip.startswith(strip[p:]))
```

# Correctness
**A pattern of length p fits ⇔ there is a border of length n − p.** A fit means strip[i] = strip[i − p] for all i from p to n − 1. Written as pieces, that is strip[p:] = strip[:n − p]: the last n − p letters equal the first n − p. Read backwards, the same equation shows that the strip repeats its first p letters.

So a smaller p corresponds to a longer border, and the smallest p to the longest proper border. The failure table computes that border for each prefix, and its last entry is for the whole strip. With no border, p = n: the strip is one pattern.

# Wrong turns
- Requiring that p divides n. ABCAB has pattern length 3, although 3 does not divide 5.
- Taking the distance to the second occurrence of the first letter. For AABAAB this gives 1 instead of 3.
- Searching for `strip` in `strip + strip` from position 1. That finds only patterns that fit a whole number of times, and answers 5 for ABCAB.

# Interview
- When is the strip made of complete copies only? => When n is divisible by p. That is the common variant "is this string a repetition of a shorter one?".
- Return all possible pattern lengths, not only the shortest. => Follow the chain of borders: n − k for k = fail[-1], fail[k − 1], and so on, and finally n.
- Which other tool would work? => The Z function: the smallest p with p + z[p] = n. Or prefix hashes, with an O(1) test for each p.

# Edge cases
- A single motif: 1.
- All motifs equal: 1.
- No repetition at all: n.
- The last copy is cut after a single letter.

# Bug
tag: missing-case
This version tests only lengths that divide n. When the last copy is cut, it misses the real pattern and reports the whole strip.

```python
def pattern_length(strip):
    n = len(strip)
    for p in range(1, n + 1):
        if n % p == 0 and strip[:p] * (n // p) == strip:
            return p
```

# Tests
```tests
entry = "pattern_length"
examples = [
    (("ABCABCAB",), 3, "ABC, ABC, and a copy cut after AB"),
    (("AABAAB",), 3, "two complete copies of AAB"),
    (("ABCD",), 4, "nothing repeats, so the pattern is at least as long as the strip"),
]
edges = [(("A",), "single"), (("AAAAA",), "all-equal"), (("ABA",), "cut after one"), (("AABAAA",), "almost"), (("ABCABD",), "no repetition")]
def gen(rng):
    n = rng.randint(1, 12)
    if rng.random() < 0.6:
        base = "".join(rng.choice("AB") for _ in range(rng.randint(1, 5)))
        return ((base * 12)[:n],)
    return ("".join(rng.choice("AB") for _ in range(n)),)
def big(rng, n): return ("A" * (n - 1) + "B",)
sizes = [2000, 8000, 30000]
```
