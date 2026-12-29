---
id: vowel-tally
title: Vowels on the shop sign
level: 1
concepts: [strings, functions]
lookalikes: [grids, sort-keys, recursion]
tier: core
minutes: 8
signature: def count_vowels(text: str) -> int:
tell: "How many characters are of a certain kind" is one counter and one test per character.
transfer: false
related: [mirror-phrase]
---
# Statement
A sign painter charges extra for round letters, and for her these are the vowels `a`, `e`, `i`, `o` and `u`, small or capital.

Return how many vowels the sign `text` contains. The text may also contain spaces, digits and punctuation.

# Constraints
- 0 ≤ len(text) ≤ 100,000
- `text` uses the English alphabet, digits, spaces and punctuation

# Hints
1. If you did this with a pencil, what would you do with each letter?
2. Capital and small letters should count the same. Can you make them the same before you test?
3. `in` tells you whether a character occurs in a string such as "aeiou".

# Coach
## What do you need to remember while going through the text?
- (x) One number: the vowels counted so far :: Nothing about earlier characters matters for later ones.
- ( ) The list of vowels found :: It works, but you only want to know how long it is.
- ( ) Which vowels you have already seen :: The question counts every occurrence, not the different ones.

## `ch == "a" or "e" or "i"` is used as the test. What happens?
- ( ) It counts a, e and i correctly :: It reads that way in English, but Python does not compare "e" with anything here.
- ( ) Python reports an error :: The line is legal, which makes the mistake hard to notice.
- (x) It counts every character :: `"e"` alone is a non-empty string, which counts as true. Write `ch in "aeiou"`.

## Why turn the whole text into small letters once before the loop?
- ( ) Because Python cannot compare capital letters :: It can. `"A"` and `"a"` are different characters.
- (x) Because then one test with five letters is enough :: The alternative is a test against all ten characters, "aeiouAEIOU", which is fine too.
- ( ) Because it makes the text shorter :: The length stays the same.

# Brute
time: O(n)
space: O(1)
Go through the text once for each of the ten characters that count, and add up the finds. It is correct and reads the whole text ten times.

```python
def count_vowels(text):
    count = 0
    for vowel in "aeiouAEIOU":
        for ch in text:
            if ch == vowel:
                count += 1
    return count
```

# Optimal
time: O(n)
space: O(n)
Make everything small, then go through the text once. Every character is either one of the five or not. The lowered copy is the only extra memory.

```python
def count_vowels(text):
    count = 0
    for ch in text.lower():
        if ch in "aeiou":
            count += 1
    return count
```

# Idiomatic
time: O(n)
space: O(1)
A comparison is worth 1 when it is true and 0 when it is false, so the tests can be added up directly.

```python
def count_vowels(text):
    return sum(ch in "aeiouAEIOU" for ch in text)
```

# Correctness
After each round, `count` is the number of vowels among the characters read so far. It holds before the first round, where nothing has been read and `count` is 0. A round adds 1 exactly when the new character is a vowel, so it stays true. After the last round all characters have been read. Lowering turns A, E, I, O, U into their small forms and turns no consonant into a vowel.

# Wrong turns
- Forgetting the capitals: "Open" gives 1 instead of 2.
- Counting the different vowels with a set: "banana" gives 1 instead of 3.
- Calling `text.lower()` on its own line and ignoring the result. Strings do not change in place.

# Interview
- How would you count every vowel separately? => Use a dictionary from vowel to count, or `Counter(text.lower())` and read five entries.
- What if letters such as é should count? => Ask which characters are meant. Then keep them in a set, so that the rule is data and not code.
- Does the text have to fit into memory? => No. The count needs one character at a time, so you can read a file in pieces.

# Edge cases
- An empty text gives 0.
- Only capitals, as in "AEIOU".
- No vowels at all, as in "rhythm 42".

# Bug
tag: wrong-condition
The test compares only with small letters, so every capital vowel is missed. "Open Air" gives 2 instead of 4. When a statement says "small or capital", put one of each into your first test.

```python
def count_vowels(text):
    count = 0
    for ch in text:
        if ch in "aeiou":
            count += 1
    return count
```

# Tests
```tests
entry = "count_vowels"
examples = [
    (("Open Air",), 4, "O, e, A, i"),
    (("banana",), 3, "the same vowel counts every time"),
    (("rhythm 42",), 0, "no vowels"),
]
edges = [(("",), "empty"), (("AEIOU",), "capitals"), (("a",), "single"), (("bcd!? 7",), "none")]
def gen(rng):
    return ("".join(rng.choice("aeiouAEIOUbcdXYZ 1!") for _ in range(rng.randint(0, 12))),)
```
