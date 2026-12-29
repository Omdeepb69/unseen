---
id: z-function
claim: Everything inside a stretch that matches the start is a copy, so its answers are copies too.
minutes: 20
---
## say: How much of the beginning is here?
For every position i of a string, ask: how many letters starting at i agree with the beginning of the string? Call the answer z[i].

For `aabxaab` the answer at position 4 is 3, because `aab` appears there again.

If you know z, pattern search is finished: put the pattern in front of the text and look for positions where z is at least the length of the pattern.

The direct way compares letter by letter from each i. On `aaaa...a` that is n + (n−1) + ... comparisons, O(n²).

## say: Do you need this?
Almost no interview asks for the Z function by name. It is a contest tool, and it solves mostly the same problems as [[kmp]].

It is worth knowing for one reason: many people find it easier to write correctly from memory, because z[i] has a meaning you can check by eye.

## predict: Read off the values
What does this slow version print?

```python
def z_slow(s):
    z = [0] * len(s)
    for i in range(1, len(s)):
        while i + z[i] < len(s) and s[z[i]] == s[i + z[i]]:
            z[i] += 1
    return z

print(z_slow("aabaab"))
```

- ( ) [0, 1, 0, 1, 2, 3] :: That is the failure table from KMP. It looks at matches ending at i. Z looks at matches starting at i.
- (x) [0, 1, 0, 3, 1, 0] :: At 3 the whole `aab` repeats. At 4 only `a` agrees, then `b` against `a` fails.
- ( ) [6, 1, 0, 3, 1, 0] :: Position 0 matches everything, but that is no information. We leave z[0] at 0.

## say: The wasted comparisons
Suppose at position 3 of some string you found a match of length 5. So `s[3:8]` equals `s[0:5]`.

Now you need z[4]. Position 4 lies inside that stretch, and it corresponds to position 1 at the beginning. You already computed z[1].

If z[1] is 2, the two letters at 4 agree with the start, and the third disagrees, exactly as it did at position 1. No comparison is needed.

Keep the matching stretch `[left, right)` that reaches furthest to the right. Inside it, position i is a copy of position i − left.

## quiz: When the copy reaches the edge
The stretch is `[left, right)`, i is inside, and `z[i - left]` equals `right - i` exactly. What is z[i]?

- ( ) Exactly right − i :: That would need to know that the next letter disagrees. The letter at `right` was never compared from this alignment.
- ( ) Zero, the stretch ends there :: The letters inside the stretch do match. That is at least right − i of them.
- (x) At least right − i, so keep comparing from there :: Inside the stretch the copy is exact. Beyond `right` nothing is known, so letters must be read.

## say: The rule
For i inside the stretch, start with

`z[i] = min(right - i, z[i - left])`

The `min` cuts the copied value at the border of what is known. Then try to extend by comparing letters, as in the slow version. If the match now reaches past `right`, it becomes the new stretch.

When the copied value ends before the border, the first extra comparison fails at once. So one plain `while` handles every case.

## watch: Watch the stretch move
`left` and `right` mark the stretch. At i = 5 and later, values are copied from the beginning.

```python
def z_function(s):
    n = len(s)
    z = [0] * n
    left = right = 0
    for i in range(1, n):
        if i < right:                       # copy
            z[i] = min(right - i, z[i - left])
        while i + z[i] < n and s[z[i]] == s[i + z[i]]:
            z[i] += 1                       # extend
        if i + z[i] > right:                # furthest stretch
            left, right = i, i + z[i]
    return z

print(z_function("aabcaabxaab"))
```

## quiz: Why linear?
There is a while loop inside a for loop again. Which count proves O(n)?

- (x) Every successful comparison moves right forward :: Comparisons that succeed start at `right` or later, so there are at most n of them. Failed ones end the loop, one per position.
- ( ) Copied values are never compared again :: They cause one failed comparison each, which is fine, but this does not limit the successful ones.
- ( ) z[i] can never exceed the length of the stretch :: It can. That is when the stretch is replaced.

## key: The invariant
`s[left:right]` equals the beginning of s, and no stretch found so far reaches further right.

A value may be copied only up to `right`. Beyond it, letters must be compared.

## fill: Pattern search with Z
Fill the blanks so that every start of `pattern` in `text` is returned. The two strings are joined with a character that appears in neither.

- hint: The joined string must begin with the thing you are looking for.
- hint: A match is a position whose z value equals the full pattern length.
- hint: Position i of the joined string is position i − m − 1 of the text.

```python
def occurrences(text, pattern):
    m = len(pattern)
    s = ___ + "\0" + ___
    n = len(s)
    z = [0] * n
    left = right = 0
    found = []
    for i in range(1, n):
        if i < right:
            z[i] = min(right - i, z[i - left])
        while i + z[i] < n and s[z[i]] == s[i + z[i]]:
            z[i] += 1
        if i + z[i] > right:
            left, right = i, i + z[i]
        if z[i] == m:
            found.append(___)
    return found
```

```tests
entry = "occurrences"
cases = [(("ababcabab", "abab"), [0, 5]), (("aaaa", "aa"), [0, 1, 2], "overlapping"), (("abc", "x"), [], "none"), (("", "a"), [], "empty text")]
```

```solution
def occurrences(text, pattern):
    m = len(pattern)
    s = pattern + "\0" + text
    n = len(s)
    z = [0] * n
    left = right = 0
    found = []
    for i in range(1, n):
        if i < right:
            z[i] = min(right - i, z[i - left])
        while i + z[i] < n and s[z[i]] == s[i + z[i]]:
            z[i] += 1
        if i + z[i] > right:
            left, right = i, i + z[i]
        if z[i] == m:
            found.append(i - m - 1)
    return found
```

## write: How often does each beginning appear?
Return a list where entry k (counting from 0) is the number of times the prefix of length k + 1 occurs in `s`, the beginning itself included. For `"abab"` that is `[2, 2, 1, 1]`.

- hint: z[i] = 3 means that the prefixes of length 1, 2 and 3 all occur at i.
- hint: Count how many positions have each z value. A prefix of length L occurs wherever z is at least L.
- hint: Add the counts up from the longest to the shortest, then add 1 for position 0.

```python
def prefix_counts(s):
    pass
```

```tests
entry = "prefix_counts"
cases = [(("abab",), [2, 2, 1, 1]), (("aaa",), [3, 2, 1], "all same"), (("abc",), [1, 1, 1], "no repeats"), (("",), [], "empty"), (("abacaba",), [4, 2, 2, 1, 1, 1, 1])]
def big(rng, n): return ("a" * n,)
sizes = [3000, 10000, 40000]
```

```solution
def prefix_counts(s):
    n = len(s)
    z = [0] * n
    left = right = 0
    for i in range(1, n):
        if i < right:
            z[i] = min(right - i, z[i - left])
        while i + z[i] < n and s[z[i]] == s[i + z[i]]:
            z[i] += 1
        if i + z[i] > right:
            left, right = i, i + z[i]
    exact = [0] * (n + 1)
    for value in z:
        exact[value] += 1
    out = [0] * n
    seen = 0
    for length in range(n, 0, -1):
        seen += exact[length]
        out[length - 1] = seen + 1
    return out
```

## say: Z or KMP?
Use Z when the question is about matches **starting** at a position: occurrences, how long a suffix agrees with the beginning, comparing two shifted copies.

Use the KMP table when the text arrives letter by letter. Z needs the letters ahead of i, so it needs the whole string.

Both only compare with the **beginning** of one string. To compare two arbitrary substrings, use hashing or a suffix array instead. In Python, a single search is still faster with `text.find`.

## recall: What does z[i] measure, and how does that differ from the KMP failure value at i?
z[i] is the length of the longest match with the prefix that starts at i. The failure value is the longest prefix that ends at i.

## recall: Why is the copied value cut off with min(right − i, ...)?
The stretch left..right is only known to equal the beginning up to `right`. Letters beyond it have not been compared with this alignment, so a longer copied value would be a guess.

## recall: Why is the Z function linear?
Every successful comparison pushes `right` forward, which happens at most n times. Every position adds at most one failed comparison.

## recall: Why join pattern and text with a separator character that appears in neither?
It caps z at the pattern length, so a value equal to the length means one full match. Without it a match could run on, and you would have to test for "at least" the length.
