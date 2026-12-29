---
id: scrambled-code
title: The scrambled code word
level: 3
concepts: [sliding-window, frequency]
lookalikes: [subsets-permutations, kmp, two-pointers]
tier: interview
minutes: 25
signature: def find_scrambled(noise: str, word: str) -> int:
tell: Any order of the letters is allowed, so only counts matter, and the length of the piece is fixed.
transfer: false
related: [shortest-clip]
---
# Statement
A radio station hides a code word in a stream of random letters. To make it harder to spot, the letters of the word are sent in any order, but **one directly after the other**.

Return the first position in `noise` where some rearrangement of `word` begins, or −1 if there is none.

# Constraints
- 0 ≤ len(noise) ≤ 100,000
- 1 ≤ len(word) ≤ 100,000
- Lowercase letters only

# Hints
1. How long is a piece of `noise` that could be a rearrangement of `word`?
2. Two texts are rearrangements of each other. What do they have in common, whatever the order?
3. Compare letter counts. When you move the piece by one place, how many letters change?
4. Keep the counts of a window of fixed width: one letter enters, one leaves. Compare with the word's counts.
5. To avoid comparing 26 counts each time, track for how many letters the count is wrong.

# Coach
## The word has 10 letters. How many rearrangements could you be looking for?
- ( ) 100, ten places for each letter :: That would be 10 × 10. Orders multiply as 10 × 9 × 8 × ...
- (x) 3,628,800 :: 10! orders. All of them have the same letter counts, and one comparison covers them all.
- ( ) 1,024 :: That is 2¹⁰, the number of subsets of the letters.

## What do you compare for a piece of noise?
- (x) Its letter counts with those of the word :: Equal counts mean that one text is a rearrangement of the other, in both directions.
- ( ) Its set of letters with that of the word :: "aab" and "abb" have the same set but are not rearrangements.
- ( ) Its sorted letters with the sorted word, each time from the start :: Correct, but it costs k log k for each of n positions.

## Which property makes the window fast here?
- ( ) A larger window is always better :: There is no larger window. The width is fixed.
- ( ) The letters are sorted :: They are not, and sorting `noise` would destroy "one directly after the other".
- (x) One letter enters, one leaves :: So the counts are repaired in two steps and never rebuilt.

# Brute
time: O(n · k log k) for a word of length k
space: O(k)
Cut out every piece of the right length, sort it and compare it with the sorted word. Neighbouring pieces share k − 1 letters, and all of them are sorted again.

```python
def find_scrambled(noise, word):
    k, goal = len(word), sorted(word)
    for i in range(len(noise) - k + 1):
        if sorted(noise[i:i + k]) == goal:
            return i
    return -1
```

# Optimal
time: O(n + k)
space: O(1), at most 26 counts
`diff[c]` is how many c the window has too few (positive) or too many (negative). `wrong` counts the letters whose difference is not 0. A letter that enters or leaves changes one entry, and `wrong` changes only when that entry reaches or leaves 0. The window matches when `wrong` is 0.

```python
from collections import Counter

def find_scrambled(noise, word):
    k = len(word)
    diff = Counter(word)
    wrong = len(diff)
    for right, c in enumerate(noise):
        diff[c] -= 1                  # c enters
        if diff[c] == 0:
            wrong -= 1
        elif diff[c] == -1:
            wrong += 1
        if right >= k:
            d = noise[right - k]      # d leaves
            diff[d] += 1
            if diff[d] == 0:
                wrong -= 1
            elif diff[d] == 1:
                wrong += 1
        if wrong == 0:
            return right - k + 1
    return -1
```

# Idiomatic
time: O(26 · n)
space: O(1)
Keep two counters and compare them. In Python, a `Counter` comparison treats missing letters as 0, so nothing has to be deleted. This is the version to write first in an interview.

```python
from collections import Counter

def find_scrambled(noise, word):
    k = len(word)
    goal, window = Counter(word), Counter(noise[:k])
    if window == goal:
        return 0
    for right in range(k, len(noise)):
        window[noise[right]] += 1
        window[noise[right - k]] -= 1
        if window == goal:
            return right - k + 1
    return -1
```

# Correctness
A piece is a rearrangement of the word exactly when each letter occurs equally often in both.

**Invariant.** After the updates for `right`, `diff[c]` is the count of c in the word minus its count in the last k letters read, and `wrong` is the number of letters with `diff[c] ≠ 0`.

An update changes one difference by 1, so `wrong` can change only when that difference becomes 0 or stops being 0. The code covers both. Before k letters have been read, the window holds fewer letters than the word, so some difference is positive and `wrong` cannot be 0. Positions are tested from left to right, so the first match is returned.

# Wrong turns
- Generating all rearrangements. A word of 15 letters has more than 1,000,000,000,000.
- Letting the window grow and shrink as in "shortest clip". It works, but the width is fixed, so there is nothing to search for.
- Comparing with `Counter` subtraction such as `not (goal - window)`. That tests "at least", which is enough here only because both have the same length.

# Interview
- What if you must return all positions? => Do not return at the first match, collect `right - k + 1` instead. The cost stays the same.
- What if there are many code words to look for? => Group them by length. For each length, slide one window and look its counts up in a set, stored as a tuple of 26 numbers.
- Could you use a hash of the window? => Give each letter a random large number and keep the sum. Equal letters give equal sums, and a wrong match is very unlikely, so confirm it once by counting.

# Edge cases
- The word is longer than the noise.
- The word is one letter.
- The match is at the very start or the very end.
- All letters equal.

# Bug
tag: stale-state
Letters enter the window, but none ever leaves. The counts describe everything read so far, so a match is found only if it lies at the very beginning.

```python
from collections import Counter

def find_scrambled(noise, word):
    k = len(word)
    goal, window = Counter(word), Counter()
    for right, c in enumerate(noise):
        window[c] += 1
        if window == goal:
            return right - k + 1
    return -1
```

# Tests
```tests
entry = "find_scrambled"
examples = [
    (("xxcodeyy", "deco"), 2, "\"code\" begins at position 2"),
    (("abcab", "bb"), -1, "the two b's are not neighbours"),
    (("cbabac", "ab"), 1, "\"ba\" at 1 comes before \"ab\" at 2"),
]
edges = [(("", "a"), "empty"), (("a", "a"), "single"), (("ab", "abc"), "too-short"), (("aaaa", "aa"), "all-equal"), (("zzzab", "ba"), "at-the-end")]
def gen(rng):
    n = rng.randint(0, 10)
    return ("".join(rng.choice("abc") for _ in range(n)), "".join(rng.choice("abc") for _ in range(rng.randint(1, 4))))
def big(rng, n):
    return ("ab" * (n // 2), "a" * (n // 4 + 2) + "b" * (n // 4))
sizes = [4000, 12000, 36000]
```
