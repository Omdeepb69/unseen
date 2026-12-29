---
id: mirror-phrase
title: Mirror phrases
level: 1
concepts: [strings, functions]
lookalikes: [dicts-sets, sort-keys, recursion]
tier: core
minutes: 12
signature: def is_mirror(phrase: str) -> bool:
tell: "Reads the same from both ends" compares the outermost pair first and then moves inward.
transfer: false
related: [vowel-tally, backwards-banner]
---
# Statement
A sign maker collects phrases that read the same forwards and backwards. Capital and small letters count as equal, and everything that is not a letter or a digit is ignored.

`"Never odd, or even"` is such a phrase. Return `True` if `phrase` is one, otherwise `False`. A phrase without any letter or digit counts as one too.

# Constraints
- 0 ≤ len(phrase) ≤ 200,000
- `phrase` contains English letters, digits, spaces and punctuation

# Hints
1. Which characters matter? What would the phrase look like if you wrote down only those?
2. Once the phrase is clean, which two characters do you compare first?
3. You need to compare only until you reach the middle. One pair that differs settles the answer.

# Coach
## What should happen to "Never odd, or even" first?
- (x) Drop everything except letters and digits, and make it small: "neveroddoreven" :: After that the question is the plain one: does it equal its own reverse?
- ( ) Split it into words and reverse their order :: The mirror works on characters. "even or odd, Never" is not equal to the phrase, although the phrase is fine.
- ( ) Nothing, compare it with its reverse :: The capital N, the comma and the spaces do not sit symmetrically.

## The clean text has 14 characters. How many pairs must be compared at most?
- ( ) 14 :: That would compare every pair twice, once from each side.
- ( ) 13 :: These are pairs of neighbours. We compare characters at equal distance from both ends.
- (x) 7 :: First with last, second with second to last, up to the middle. With an odd length, the middle character needs no partner.

## Is it enough that every letter occurs an even number of times?
- (x) No, the positions matter :: The count tells you whether the letters could be arranged as a mirror. The question is whether they are.
- ( ) Yes, then every letter has a partner :: "aabb" has partners for all letters and does not read the same backwards.
- ( ) Yes, if one letter may be left over :: That is the same test for odd lengths. It still ignores the order.

# Brute
time: O(n²)
space: O(n)
Build the reversed text one character at a time by putting each new character in front, then compare. Every step copies what is already there.

```python
def is_mirror(phrase):
    clean = []
    for ch in phrase.lower():
        if ch.isalnum():
            clean.append(ch)
    backwards = []
    for ch in clean:
        backwards.insert(0, ch)
    return clean == backwards
```

# Optimal
time: O(n)
space: O(1)
Use two positions on the original phrase. Each one skips characters that do not count. Compare the two characters found, then move both inward. The first difference ends the search.

```python
def is_mirror(phrase):
    left, right = 0, len(phrase) - 1
    while left < right:
        if not phrase[left].isalnum():
            left += 1
        elif not phrase[right].isalnum():
            right -= 1
        elif phrase[left].lower() != phrase[right].lower():
            return False
        else:
            left += 1
            right -= 1
    return True
```

# Idiomatic
time: O(n)
space: O(n)
Clean the phrase, then compare it with its reverse. This is shorter and usually faster in Python, at the price of two copies.

```python
def is_mirror(phrase):
    clean = [ch.lower() for ch in phrase if ch.isalnum()]
    return clean == clean[::-1]
```

# Correctness
**Invariant:** all counting characters outside `left..right` have been paired and each pair was equal. Skipping a space or a comma changes nothing about the counting characters. If both ends hold counting characters, they are partners, because equally many have been used up on each side. If they differ, the phrase cannot be a mirror. If the positions meet, at most one character is left, and it is its own partner.

# Wrong turns
- Forgetting the digits: "1a2" has only one letter, but 1 and 2 differ, so the answer is `False`.
- Skipping with a loop that has no test for the end: a phrase of only commas runs past the text.
- Comparing before making the letters small: "Aa" is reported as not a mirror.

# Interview
- What if you may remove one character? => At the first difference, try both choices: skip the left one or the right one, and check the rest. The first difference is the only place where a choice is needed.
- What about letters such as ß or é? => `casefold` handles more cases than `lower`. Ask which rules apply, because an accent can also be stored as a separate character.
- Which version would you use in a real program? => The short one. Use two positions when the text is huge or when you want to stop early.

# Edge cases
- An empty phrase, or only punctuation: `True`.
- One letter: `True`.
- Two different letters: `False`.
- Punctuation at only one end.

# Bug
tag: wrong-condition
`isalpha` accepts letters only, so digits are thrown away with the commas. "1a2" becomes "a" and is accepted, although 1 and 2 differ.

```python
def is_mirror(phrase):
    clean = [ch.lower() for ch in phrase if ch.isalpha()]
    return clean == clean[::-1]
```

# Tests
```tests
entry = "is_mirror"
examples = [
    (("Never odd, or even",), True, "neveroddoreven"),
    (("Open door",), False, "o and r differ at the ends"),
    (("1a2",), False, "digits count"),
]
edges = [(("",), "empty"), ((" ,.",), "only-punctuation"), (("Aa",), "capitals"), (("ab",), "short"), (("a!",), "one-sided")]
def gen(rng):
    half = "".join(rng.choice("aAb1 ,") for _ in range(rng.randint(0, 5)))
    text = half + rng.choice(["", "a", "-"]) + half[::-1]
    if rng.random() < 0.4:
        text += rng.choice("ab2,")
    return (text,)
def big(rng, n):
    return ("a" * n,)
sizes = [20000, 60000, 200000]
```
