---
id: ribbon-symmetry
title: Symmetry on the ribbon
level: 5
concepts: [manacher, dp-strings]
lookalikes: [sliding-window, two-pointers, dp-subsequence]
tier: contest
minutes: 35
signature: def widest_symmetry(beads: str) -> str:
tell: The longest contiguous piece that reads the same from both ends, with a length that rules out O(n²).
transfer: false
related: [cut-wallpaper, echoed-passage]
---
# Statement
Coloured beads are sewn on a long ribbon. Each letter in `beads` is a colour. A tailor wants to cut out one unbroken piece that looks the same when it is turned around.

Return the longest such piece. If several have the greatest length, return the one that starts furthest to the left.

# Constraints
- 1 ≤ len(beads) ≤ 200,000
- `beads` consists of lowercase letters.

# Hints
1. A symmetrical piece has a centre. How many possible centres are there, and what does it cost to grow from each?
2. Growing from every centre is right, but slow on a ribbon of one colour. What do you know about the right half of a large symmetrical piece?
3. It is the left half in reverse. So a centre in the right half has a mirror centre, whose size is already known.
4. The copied size holds only inside the large piece. Cut it off at the edge and compare beads only beyond the edge.

# Coach
## The ribbon has n beads. How many centres can a piece have?
- ( ) n, one per bead :: Pieces of even length, such as "abba", have their centre between two beads.
- (x) 2n − 1, beads and the gaps between them :: That is few. What costs time is the growing, not the number of centres.
- ( ) About n², one per piece :: All pieces with the same centre are nested, so one growth covers them.

## Which input makes growing from each centre slow?
- (x) A ribbon of one colour :: Every centre grows to the nearest end, which is n/4 on average. For 200,000 beads that is about 20,000,000,000 comparisons.
- ( ) A ribbon with many different colours :: Then growing stops at once.
- ( ) A ribbon whose two halves differ :: Differences end the growth. They help.

## You know a large piece from 10 to 30 and look at centre 25. The mirror centre 15 has a piece from 13 to 17. What do you know about 25?
- ( ) Its piece is at least 23 to 27, maybe larger :: The mirror's piece ended inside the large one, because beads 12 and 18 differ. Their reflections 28 and 22 differ too.
- ( ) Nothing before comparing :: Positions 10 to 30 are reflected completely, so everything in there is known.
- (x) Its piece is exactly 23 to 27 :: The reason for the mirror's end is reflected as well. No comparison is needed.

# Brute
time: O(n²)
space: O(1)
Grow from each centre while both neighbours are equal. Centres are visited from left to right, and only a strictly longer piece replaces the best one, so the leftmost wins.

```python
def widest_symmetry(beads):
    n = len(beads)
    start, size = 0, 0
    for centre in range(2 * n - 1):
        a = centre // 2
        b = a + centre % 2
        while a >= 0 and b < n and beads[a] == beads[b]:
            a -= 1
            b += 1
        if b - a - 1 > size:
            start, size = a + 1, b - a - 1
    return beads[start:start + size]
```

# Optimal
time: O(n)
space: O(n)
Manacher: put a mark between all beads, so that each piece has a centre character. Keep the piece that reaches furthest right. A centre inside it copies the radius of its mirror, cut off at the edge, and grows only from there.

```python
def widest_symmetry(beads):
    t = "#" + "#".join(beads) + "#"
    n = len(t)
    r = [0] * n
    c = right = 0                       # piece reaching furthest
    for i in range(n):
        if i < right:
            r[i] = min(right - i, r[2 * c - i])
        a, b = i - r[i] - 1, i + r[i] + 1
        while a >= 0 and b < n and t[a] == t[b]:
            a -= 1
            b += 1
        r[i] = b - i - 1
        if b - 1 > right:
            c, right = i, b - 1
    size = max(r)
    i = r.index(size)                   # leftmost one
    start = (i - size) // 2
    return beads[start:start + size]
```

# Idiomatic
time: O(n²), but only one slice comparison per position
space: O(n)
A short trick: go through the end positions. The best length can grow by at most 2 per step, so test only whether a piece of length best + 2 or best + 1 ends here. Each test is a slice and a reversed slice in C. On a laptop it handles 20,000 equal beads in a fraction of a second, but 200,000 take many seconds.

```python
def widest_symmetry(beads):
    start, size = 0, 0
    for end in range(1, len(beads) + 1):
        for longer in (size + 2, size + 1):
            begin = end - longer
            if begin >= 0:
                piece = beads[begin:end]
                if piece == piece[::-1]:
                    start, size = begin, longer
                    break
    return beads[start:start + size]
```

# Correctness
**Copying.** Let the known piece have centre c and right end `right`, and let c < i < right. Positions c + d and c − d hold equal characters for all distances inside it. So the surroundings of i, up to `right`, are the reflected surroundings of m = 2c − i. If the radius at m is smaller than right − i, the mismatch that ended it is reflected too, and r[i] = r[m]. Otherwise r[i] is at least right − i, and the loop compares the rest. In both cases `min` is a safe start.

**Cost.** Every successful comparison moves `right` one further. That happens at most 2n + 1 times.

**Leftmost.** Two pieces of equal length begin in the same order as their centres. `index` finds the first centre with the greatest radius.

# Wrong turns
- Looking for the longest common block of the ribbon and its reverse. For "abcxcba" it works, but "abcxyzcba" gives "abc", which is not symmetrical.
- Growing only from beads, not from gaps. "abba" would give "a".
- Copying the mirror's radius without the limit. On "ababcb" the result is too long.

# Interview
- Which version would you write here? => Growing from the centres. It takes five minutes and O(1) memory. I would mention that Manacher does it in O(n).
- How do you count all symmetrical pieces? => A centre with radius r in the marked string contributes (r + 1) // 2 pieces. Add them up.
- What if the tailor may leave out beads? => Then it is a subsequence, and you need a DP over intervals in O(n²).

# Edge cases
- One bead: the ribbon itself.
- All beads equal: the whole ribbon.
- No symmetry beyond single beads: the first bead.
- The longest piece has even length.

# Bug
tag: missing-case
Only beads are used as centres. Pieces of even length, whose centre lies between two beads, are never found.

```python
def widest_symmetry(beads):
    n = len(beads)
    start, size = 0, 0
    for centre in range(n):
        a = b = centre
        while a >= 0 and b < n and beads[a] == beads[b]:
            a -= 1
            b += 1
        if b - a - 1 > size:
            start, size = a + 1, b - a - 1
    return beads[start:start + size]
```

# Tests
```tests
entry = "widest_symmetry"
examples = [
    (("xabbay",), "abba", "the centre lies between the two b"),
    (("babad",), "bab", "aba is equally long but starts later"),
    (("abc",), "a", "single beads only, the first one counts"),
]
edges = [(("z",), "single"), (("aaaa",), "all-equal"), (("ababcb",), "copy beyond the edge"), (("abcxyzcba",), "reverse block"), (("aacbbbbcaab",), "even and long")]
def gen(rng):
    letters = rng.choice(["ab", "abc"])
    return ("".join(rng.choice(letters) for _ in range(rng.randint(1, 14))),)
def big(rng, n): return ("a" * n,)
sizes = [2000, 8000, 30000]
```
