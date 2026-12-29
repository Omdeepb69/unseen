---
id: backwards-banner
title: The banner hung backwards
level: 1
concepts: [strings, lists]
lookalikes: [dicts-sets, recursion, sort-keys]
tier: core
minutes: 10
signature: def fix_banner(line: str) -> str:
tell: The words stay whole and only their order turns around, so the unit to work with is the word.
transfer: false
related: [mirror-phrase]
---
# Statement
Helpers put up a banner made of word cards and started from the wrong end. The words are readable, but their order is reversed. On top of that, some gaps between the cards are too wide.

Given the `line` as it hangs, return the words in the opposite order with exactly one space between them and no spaces at the start or end.

# Constraints
- 0 ≤ len(line) ≤ 100,000
- `line` contains letters, digits, punctuation and spaces
- The line may contain no word at all

# Hints
1. What are you reordering, characters or words?
2. Which string method gives you the words without worrying about wide gaps?
3. Turn the list of words around, then glue it together with one space.

# Coach
## What is `line[::-1]` for "good day"?
- (x) "yad doog" :: The word order is turned around, but every word is reversed as well.
- ( ) "day good" :: That is what we want. But the slice reverses characters, not words.
- ( ) An error, because a string has no words :: The slice is legal and works on characters.

## Why `split()` and not `split(" ")`?
- (x) A wide gap would produce empty words :: "a  b".split(" ") gives "a", "" and "b". Joined again, the wide gap would come back.
- ( ) `split(" ")` is slower :: Speed is not the issue. The two differ in their result.
- ( ) `split(" ")` returns a string :: Both return a list.

## The list of words is ready. How do you get the final text?
- ( ) `str(words)` :: This gives the list as Python shows it, with brackets, quotes and commas.
- (x) `" ".join(words)` :: The separator is placed between the words only, so there is no extra space at the end.
- ( ) Add each word plus a space in a loop :: This leaves a space at the end that you would have to remove again.

# Brute
time: O(n²)
space: O(n)
Go through the words and put each new one in front of the text built so far. The order comes out right, but every step copies the whole text again.

```python
def fix_banner(line):
    out = ""
    for word in line.split():
        if out == "":
            out = word
        else:
            out = word + " " + out
    return out
```

# Optimal
time: O(n)
space: O(n)
Split the line into a list of words, turn the list around, and join it once. Every character is copied a fixed number of times.

```python
def fix_banner(line):
    words = line.split()
    words.reverse()
    return " ".join(words)
```

# Idiomatic
time: O(n)
space: O(n)
The same in one line. `reversed` hands over the words from the last to the first without changing the list.

```python
def fix_banner(line):
    return " ".join(reversed(line.split()))
```

# Correctness
`split()` returns exactly the words of the line from left to right and drops every run of spaces. Reversing the list puts the word at place i at place k - 1 - i, for k words, which is the opposite order. `join` puts one space between neighbours and nothing at the ends. With no words the list is empty and the result is the empty string.

# Wrong turns
- `line[::-1]` reverses the letters inside the words too.
- `split(" ")` turns wide gaps into empty words, so "a  b" becomes "b  a" with the wide gap kept.
- Writing `words = words.reverse()`: the method changes the list in place and returns None.

# Interview
- Can you do it without split? => Walk from the right end, remember where the current word ends, and collect a slice each time a space comes before a letter.
- What if the line is a list of characters and you may not use extra memory? => Reverse the whole list, then reverse each word on its own. Two turns bring the letters back into order.
- Why is adding words to the front slow? => Every addition copies all characters collected so far, which adds up to about n²/2 copies for many short words.

# Edge cases
- An empty line, or a line with only spaces: the result is empty.
- One word with spaces around it.
- Wide gaps between words.

# Bug
tag: wrong-condition
`split(" ")` cuts at each single space. Two spaces in a row produce an empty word, and after joining the wide gap is back. Spaces at the start or end survive as well.

```python
def fix_banner(line):
    words = line.split(" ")
    words.reverse()
    return " ".join(words)
```

# Tests
```tests
entry = "fix_banner"
examples = [
    (("town our to welcome",), "welcome to our town", "four words, turned around"),
    (("  sale   summer ",), "summer sale", "extra spaces disappear"),
    (("open",), "open", "one word"),
]
edges = [(("",), "empty"), (("    ",), "only-spaces"), (("a b",), "short"), ((" x",), "leading-space")]
def gen(rng):
    return ("".join(rng.choice("ab  !") for _ in range(rng.randint(0, 12))),)
def big(rng, n):
    return (" ".join(["on"] * n),)
sizes = [20000, 60000, 240000]
```
