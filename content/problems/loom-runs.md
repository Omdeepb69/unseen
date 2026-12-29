---
id: loom-runs
title: Notes for the weaver
level: 1
concepts: [words-to-steps, strings]
lookalikes: [dicts-sets, sort-keys, grids]
tier: core
minutes: 14
signature: def weaving_notes(threads: str) -> list[tuple[str, int]]:
tell: "In a row" means a current run that grows while the item repeats and is written down when it changes.
transfer: false
related: [biggest-step]
---
# Statement
A weaving pattern is a string with one letter per thread, for example `"rrrbbr"` for three red threads, two blue ones and one red. Reading that aloud is tiring. The weaver prefers notes such as "3 r, 2 b, 1 r".

Return the notes as a list of pairs `(letter, how_many)`, from left to right. Each pair covers as many equal neighbouring threads as possible.

# Constraints
- 0 ≤ len(threads) ≤ 300,000
- `threads` contains small letters only

# Hints
1. Read "rrrbbr" aloud as notes. At which moment do you know that a group is finished?
2. What must you remember while you are inside a group?
3. Which letter tells you that the last group is over?

# Coach
## Is a count for every letter enough?
- ( ) Yes, 4 r and 2 b describes the pattern :: The order is lost. "rrrrbb" would get the same notes as "rrrbbr".
- ( ) Yes, if the counts are sorted :: Sorting cannot bring back which group came first.
- (x) No, the same letter can form several groups :: The two groups of r have to stay apart. So the current group matters, not the letter in general.

## What do you remember between two threads?
- (x) The letter and the length of the current group :: That is enough to decide whether the next thread continues the group or starts a new one.
- ( ) Only the length :: Then you cannot tell whether the next letter is the same.
- ( ) All threads of the group :: Their letter and number say the same with less.

## When is a group written into the notes?
- ( ) At every thread :: Then "rrr" would produce three notes.
- ( ) Only when a different letter arrives :: The last group is never followed by another letter and would be missing.
- (x) When a different letter arrives, and once more after the loop :: The end of the text finishes a group too. Only an empty text has no group at all.

# Brute
time: O(n²)
space: O(n)
Look at the first letter, count how often it repeats at the front, note it, and cut that piece off. Then do the same with the rest. Every cut copies the remaining text, which hurts when there are many short groups.

```python
def weaving_notes(threads):
    notes = []
    while threads:
        letter = threads[0]
        length = 0
        while length < len(threads) and threads[length] == letter:
            length += 1
        notes.append((letter, length))
        threads = threads[length:]
    return notes
```

# Optimal
time: O(n)
space: O(n)
Let `start` be the place where the current group begins. Walk on until the letter changes or the text ends. The distance is the length, and the place where you stopped is the next start.

```python
def weaving_notes(threads):
    notes = []
    start = 0
    for i in range(1, len(threads) + 1):
        # a group ends at the end of the text or at a new letter
        if i == len(threads) or threads[i] != threads[start]:
            notes.append((threads[start], i - start))
            start = i
    return notes
```

# Idiomatic
time: O(n)
space: O(n)
`groupby` from `itertools` does exactly this grouping of equal neighbours. Each group is an iterator, so its length is found by going through it.

```python
from itertools import groupby

def weaving_notes(threads):
    groups = groupby(threads)
    return [(letter, len(list(same))) for letter, same in groups]
```

# Correctness
**Invariant:** at the start of round i, all threads before `start` are covered by the notes, and the threads from `start` to i - 1 are equal. If thread i has the same letter, the group grows and nothing is written. Otherwise the group cannot be longer, so it is noted with length i - start and a new one begins at i. In the last round, i equals the length of the text, and the open group is written. Every thread is covered once, and neighbouring notes have different letters.

# Wrong turns
- Forgetting the last group: "rrb" gives only (r, 2).
- Using a dictionary from letter to count. All groups of the same letter melt into one.
- Comparing with the first letter of the text and not with the letter of the current group.

# Interview
- Can the notes be longer than the pattern? => Yes. "abc" needs three pairs, each with a letter and a number. This kind of compression only pays off for long groups.
- How do you get the pattern back? => Repeat each letter: `"".join(letter * count for letter, count in notes)`. Turning it there and back is a good test.
- How would you find the longest group only? => Keep the best length so far and never build the list. The memory drops to a few variables.

# Edge cases
- An empty pattern: the notes are an empty list.
- One thread: one note with count 1.
- All threads equal: one note.
- Every thread different from the one before: as many notes as threads.

# Bug
tag: stale-state
A group is only written when a new letter arrives, so the last group stays in `letter` and `count` and never reaches the notes. "rrrbbr" ends after (b, 2).

```python
def weaving_notes(threads):
    notes = []
    letter, count = "", 0
    for t in threads:
        if t == letter:
            count += 1
        else:
            if count > 0:
                notes.append((letter, count))
            letter, count = t, 1
    return notes
```

# Tests
```tests
entry = "weaving_notes"
examples = [
    (("rrrbbr",), [("r", 3), ("b", 2), ("r", 1)], "the second group of r stays separate"),
    (("ggg",), [("g", 3)], "one group"),
]
edges = [(("",), "empty"), (("a",), "single"), (("abab",), "alternating"), (("aab",), "short-last-group")]
def gen(rng):
    return ("".join(rng.choice("abc") for _ in range(rng.randint(0, 12))),)
def big(rng, n):
    return ("ab" * (n // 2),)
sizes = [20000, 60000, 300000]
```
