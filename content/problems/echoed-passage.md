---
id: echoed-passage
title: The echoed passage
level: 5
concepts: [rolling-hash, search-answer]
lookalikes: [dp-subsequence, sliding-window, tries]
tier: interview
minutes: 40
signature: def echoed_passage(song: str) -> str:
tell: "Longest block that appears twice": if length L works, L − 1 works too, and one length can be tested with hashes.
transfer: false
related: [cut-wallpaper, drum-motif]
---
# Statement
A composer writes a melody as a string of letters, one per note. She wants to know which passage comes back.

Return the **longest** passage that appears at two or more different places in `song`. The two places may overlap. If several passages have the greatest length, return any of them. If no note is ever repeated, return the empty string.

# Constraints
- 1 ≤ len(song) ≤ 30,000
- `song` consists of lowercase letters.

# Hints
1. If a passage of length 10 appears twice, what do you know about length 9?
2. So you can binary search the length. For one fixed length L, how do you find out whether any block of length L appears twice?
3. Put all blocks of length L into a set. Copying each costs L steps. How do you get the hash of the next block from the hash of the previous one?
4. Roll a polynomial hash along the song. When a hash was seen before, compare the real letters before you believe it.

# Coach
## A passage of length 12 appears twice. What follows?
- (x) A passage of length 11 appears twice as well :: Drop the last note of both places. So the lengths that work form a block from 0 to the answer, and binary search applies.
- ( ) A passage of length 13 appears twice :: The notes after the two places may differ.
- ( ) Nothing about other lengths :: Every part of a repeated passage is repeated too.

## What dominates the cost of testing one length L with a set of slices?
- ( ) Looking up n entries in the set :: Lookups are O(1) each once the hash is known.
- ( ) Sorting the blocks :: Nothing is sorted here.
- (x) Copying and hashing n blocks of L letters :: That is O(n · L) per length. A rolling hash reads each letter twice per length instead.

## Two blocks have the same rolling hash. What next?
- ( ) They are equal, report them :: Different blocks can share a hash. With a small modulus this happens quickly.
- (x) Compare the letters, or use a modulus so large that a collision is practically impossible :: Comparing costs L steps, but only when hashes agree, which is nearly always a true match.
- ( ) Take a different length :: The length has nothing to do with the collision.

# Brute
time: O(n³) in the worst case
space: O(n)
Compare every pair of start positions and count how many notes agree from there on. Keep the longest.

```python
def echoed_passage(song):
    n = len(song)
    best = ""
    for i in range(n):
        for j in range(i + 1, n):
            k = 0
            while j + k < n and song[i + k] == song[j + k]:
                k += 1
            if k > len(best):
                best = song[i:i + k]
    return best
```

# Optimal
time: O(n log n) expected
space: O(n)
Binary search the length. For one length, roll a hash along the song and store the start positions by hash. If a hash was seen before, compare the letters to be sure. The modulus 2⁶¹ − 1 makes false alarms so rare that this comparison costs nothing overall.

```python
from random import randrange

MOD = (1 << 61) - 1
BASE = randrange(1_000, MOD)

def repeated(song, size):
    """Start of a block of this size that occurs again, or -1."""
    codes = song.encode()
    top = pow(BASE, size - 1, MOD)
    h = 0
    for c in codes[:size]:
        h = (h * BASE + c) % MOD
    seen = {h: 0}
    for i in range(size, len(codes)):
        h = ((h - codes[i - size] * top) * BASE + codes[i]) % MOD
        start = i - size + 1
        if h in seen:
            old = seen[h]
            if song[old:old + size] == song[start:start + size]:
                return old
        else:
            seen[h] = start
    return -1

def echoed_passage(song):
    lo, hi, best = 1, len(song) - 1, ""
    while lo <= hi:
        mid = (lo + hi) // 2
        start = repeated(song, mid)
        if start >= 0:
            best = song[start:start + mid]
            lo = mid + 1
        else:
            hi = mid - 1
    return best
```

# Idiomatic
time: O(n²) in the worst case, in C
space: O(n²) in the worst case
The same binary search with a set of plain slices. There are no collisions to think about. It is usually faster for passages up to a few thousand notes, but needs memory for all the blocks: with 30,000 notes and a length of 15,000 that is over 200 MB.

```python
def echoed_passage(song):
    def repeated(size):
        seen = set()
        for i in range(len(song) - size + 1):
            block = song[i:i + size]
            if block in seen:
                return block
            seen.add(block)
        return None

    lo, hi, best = 1, len(song) - 1, ""
    while lo <= hi:
        mid = (lo + hi) // 2
        block = repeated(mid)
        if block is None:
            hi = mid - 1
        else:
            best, lo = block, mid + 1
    return best
```

# Correctness
**Binary search.** Let L be the answer's length. Every length below L also has a repeated block: a beginning of the longest one. No length above L has one. So "is there a repeated block of this length?" changes from yes to no exactly once, and the search ends at L with a block found at that length.

**One length.** All blocks of the given size are visited from left to right. If two are equal, their hashes are equal, so the later one meets the hash of an earlier one. A reported block has been compared letter by letter, so it is truly repeated. The only gap: if two different blocks share a hash, the second is not stored. With a random base and a modulus near 2⁶¹, the chance is below one in a million million for a whole run.

# Wrong turns
- Growing the length one by one from 1. In a song of 30,000 equal notes that means 30,000 tests instead of 15.
- Using the DP for two strings on (song, song). The table has 900,000,000 cells.
- Forbidding overlaps. For `aaaa` the answer is `aaa`: places 0 and 1.
- Trusting a hash modulo 1,000,003. With 30,000 blocks there are 450 million pairs, so hundreds of false matches are expected.

# Interview
- Is there a method without hashing? => A suffix array: sort all suffixes. The longest repeated passage is the longest common beginning of two neighbours. A suffix automaton does it in O(n).
- What if the passage must appear at least three times? => Count the hashes instead of only remembering them. The binary search stays valid.
- What if the two places must not overlap? => Remember the first position per hash and accept only if the distance is at least the length. It is still monotonic.

# Edge cases
- A single note: the empty string.
- All notes different: the empty string.
- All notes equal: n − 1 notes, overlapping.
- Two longest passages: either is right.

# Bug
tag: collision
The hash adds up the letters, so the order is lost: `ab` and `ba` look the same. And equal hashes are trusted without a look at the letters.

```python
def echoed_passage(song):
    def repeated(size):
        h = sum(map(ord, song[:size]))
        seen = {h}
        for i in range(size, len(song)):
            h += ord(song[i]) - ord(song[i - size])
            if h in seen:
                return i - size + 1
            seen.add(h)
        return -1
    lo, hi, best = 1, len(song) - 1, ""
    while lo <= hi:
        mid = (lo + hi) // 2
        start = repeated(mid)
        if start >= 0:
            best = song[start:start + mid]
            lo = mid + 1
        else:
            hi = mid - 1
    return best
```

# Tests
```tests
entry = "echoed_passage"
examples = [
    (("banana",), "ana", "at positions 1 and 3, sharing one note"),
    (("cdefg",), "", "no note comes back"),
    (("abcdxabcdyabc",), "abcd", "abc appears three times, but abcd is longer"),
]
edges = [(("a",), "single"), (("aaaa",), "all-equal"), (("aa",), "boundary"), (("abba",), "reversed is not repeated"), (("abcabc",), "two copies")]
def check(args, got, want):
    song = args[0]
    if not isinstance(got, str) or len(got) != len(want):
        return False
    if not got:
        return True
    first = song.find(got)
    return first >= 0 and song.find(got, first + 1) >= 0
def gen(rng):
    letters = rng.choice(["ab", "abc", "abcdef"])
    return ("".join(rng.choice(letters) for _ in range(rng.randint(1, 14))),)
def big(rng, n):
    part = "".join(rng.choice("abcd") for _ in range(n // 3))
    rest = "".join(rng.choice("abcd") for _ in range(n - 2 * len(part)))
    return (part + rest + part,)
sizes = [1000, 3000, 9000]
```
