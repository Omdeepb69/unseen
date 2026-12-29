---
id: drum-motif
title: The drum motif
level: 4
concepts: [kmp, invariants]
lookalikes: [sliding-window, dp-subsequence, two-pointers]
tier: cs
minutes: 30
signature: def find_motif(beats: list[int], motif: list[int]) -> list[int]:
tell: Every place where one sequence appears inside another as an unbroken block, with both sequences long.
transfer: false
related: [cut-wallpaper, parts-scanner]
---
# Statement
A drum computer stores a recording as a list of numbers, one per beat, each standing for the drum that was hit. A producer wants to know where a certain motif was played.

Return all positions at which `motif` begins in `beats`, in rising order. The motif must appear as an unbroken block. Occurrences may overlap.

# Constraints
- 0 ≤ len(beats) ≤ 100,000
- 1 ≤ len(motif) ≤ 100,000
- 0 ≤ beats[i], motif[i] ≤ 1,000,000

# Hints
1. Compare at each position and stop at the first difference. For which recordings is this slow?
2. Suppose 50 beats fit and the 51st does not. You know the last 50 beats exactly. Which earlier part of the motif could they end with?
3. For each prefix of the motif, prepare the length of its longest proper prefix that is also its suffix.
4. On a mismatch, keep your place in the recording and continue with that shorter prefix. Prepare the table with the same loop, by matching the motif against itself.

# Coach
## When does the direct comparison need about n · m steps?
- ( ) When the motif does not occur :: With random beats, most positions fail at the first beat. That is fast.
- (x) When long parts fit almost everywhere and fail late :: For example, only drum 1 in the recording, and a motif of many 1s that ends in 2.
- ( ) When the motif is longer than the recording :: Then there is no position to test at all.

## 50 beats of the motif fit, the next one does not. What do you know?
- ( ) Nothing about the next start position :: You know the last 50 beats, so you can rule out many starts without reading.
- ( ) The next occurrence starts after these 50 beats :: The motif may overlap itself. In 1 1 1 2, the motif 1 1 2 starts one beat later.
- (x) A new start is possible only where an ending of the part equals a beginning of the motif :: The longest such piece says how far you may jump without missing anything.

## Which invariant should hold after each beat of the recording?
- (x) k is the longest beginning of the motif that ends at this beat :: If k is the full length, an occurrence ends here. All shorter candidates can be found from k.
- ( ) k is the number of occurrences so far :: That does not tell you how to continue after a mismatch.
- ( ) The last k beats are all different :: Repeated beats are allowed.

# Brute
time: O(n · m)
space: O(1)
Try each start position and compare beat by beat until something differs. This is fast on varied data and terrible on repetitive data, because the same beats are read again for each start.

```python
def find_motif(beats, motif):
    m = len(motif)
    found = []
    for start in range(len(beats) - m + 1):
        i = 0
        while i < m and beats[start + i] == motif[i]:
            i += 1
        if i == m:
            found.append(start)
    return found
```

# Optimal
time: O(n + m)
space: O(m)
Knuth, Morris and Pratt: `fail[i]` is the length of the longest proper prefix of the motif that is also a suffix of `motif[:i + 1]`. After a mismatch, fall back along this table instead of going back in the recording.

```python
def find_motif(beats, motif):
    m = len(motif)
    fail = [0] * m
    k = 0
    for i in range(1, m):                  # motif against itself
        while k and motif[i] != motif[k]:
            k = fail[k - 1]
        if motif[i] == motif[k]:
            k += 1
        fail[i] = k

    found, k = [], 0
    for i, beat in enumerate(beats):       # motif against beats
        while k and beat != motif[k]:
            k = fail[k - 1]
        if beat == motif[k]:
            k += 1
        if k == m:
            found.append(i - m + 1)
            k = fail[k - 1]                # overlaps are allowed
    return found
```

# Idiomatic
time: O(n + m)
space: O(n + m)
One table is enough if you join motif, separator and recording into a single list. The separator equals no beat, so no entry can exceed m. An occurrence ends wherever the table shows m.

```python
def find_motif(beats, motif):
    m = len(motif)
    joined = [*motif, None, *beats]
    fail = [0] * len(joined)
    for i in range(1, len(joined)):
        k = fail[i - 1]
        while k and joined[i] != joined[k]:
            k = fail[k - 1]
        fail[i] = k + (joined[i] == joined[k])
    return [i - 2 * m for i, k in enumerate(fail) if k == m]
```

# Correctness
**Invariant.** After a beat has been processed, k is the length of the longest prefix of the motif that is a suffix of the beats read so far. (After a full match, the longest proper one.)

Let the new beat be b. Any prefix that ends at b with length j + 1 comes from a prefix of length j that ended before b. All those lengths j are borders of the current prefix, and the table lists them from long to short: k, fail[k − 1], and so on. The loop takes the first one that b extends, so it finds the longest.

An occurrence ends at b exactly when this length is m. So each is reported once and none is missed.

**Cost.** k rises at most once per beat and each fallback lowers it. So there are at most n fallbacks.

# Wrong turns
- Setting k to 0 after a mismatch. In 1 1 1 2 with the motif 1 1 2, the third beat does not fit at k = 2, and starting from nothing loses the occurrence at position 1.
- Setting k to 0 after a full match. For 1 2 1 2 1 and the motif 1 2 1, the second occurrence overlaps the first and is lost.
- Turning the lists into a string of digits and using `find`. Then the beats 1, 12 look like 11, 2.

# Interview
- Why not `beats[i:i + m] == motif` for each i? => It is short and runs in C, but copies m values for each start: O(n · m). Fine for short motifs.
- What if the recording arrives live? => The second loop reads each beat once and never goes back, so it works on a stream with O(m) memory.
- What about 1,000 motifs at once? => Put them into a trie and give each node a failure link. That is Aho-Corasick.

# Edge cases
- The motif is longer than the recording: no positions.
- An empty recording.
- The motif is a single beat.
- All beats equal: an occurrence at almost every position.

# Bug
tag: stale-state
After an occurrence, the search starts from nothing. The end of one occurrence can be the beginning of the next, so overlapping ones are lost.

```python
def find_motif(beats, motif):
    m = len(motif)
    fail = [0] * m
    k = 0
    for i in range(1, m):
        while k and motif[i] != motif[k]:
            k = fail[k - 1]
        if motif[i] == motif[k]:
            k += 1
        fail[i] = k
    found, k = [], 0
    for i, beat in enumerate(beats):
        while k and beat != motif[k]:
            k = fail[k - 1]
        if beat == motif[k]:
            k += 1
        if k == m:
            found.append(i - m + 1)
            k = 0
    return found
```

# Tests
```tests
entry = "find_motif"
examples = [
    (([1, 2, 1, 2, 1, 3], [1, 2, 1]), [0, 2], "the two occurrences share a beat"),
    (([1, 1, 1, 2], [1, 1, 2]), [1], "the first two beats fit, the third does not"),
    (([11, 2], [1, 1]), [], "11 is one drum, not two hits of drum 1"),
]
edges = [(([], [4]), "empty"), (([4], [4]), "single"), (([4], [4, 4]), "motif longer"), (([7, 7, 7, 7], [7, 7]), "all-equal"), (([1, 2, 1, 1, 2, 1, 2], [1, 2, 1, 2]), "falls back")]
def gen(rng):
    return ([rng.randint(1, 2) for _ in range(rng.randint(0, 14))], [rng.randint(1, 2) for _ in range(rng.randint(1, 4))])
def big(rng, n): return ([1] * n, [1] * (n // 2) + [2])
sizes = [2000, 10000, 50000]
```
