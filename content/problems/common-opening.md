---
id: common-opening
title: The same first notes
level: 2
concepts: [strings, tries]
lookalikes: [sliding-window, dp-subsequence, kmp]
tier: interview
minutes: 15
signature: def common_opening(songs: list[str]) -> str:
tell: All strings are compared from the first position on, and the first disagreement ends everything.
transfer: false
related: [smudged-labels]
---
# Statement
A collector suspects that several folk songs go back to the same tune. Each song is written as a string with one letter per note.

Return the longest opening that **all** songs share. It must start at the first note of every song. If there is no such opening, return the empty string.

# Constraints
- 1 ≤ number of songs ≤ 200
- 0 ≤ length of a song ≤ 110,000
- All songs together have at most 1,000,000 notes
- Notes are the letters a to g

# Hints
1. If the songs disagree at note 5, can they still agree on an opening of length 8?
2. Can the answer be longer than the shortest song?
3. Compare the first notes of all songs, then all second notes, and so on. When do you stop?

# Coach
## The songs share an opening of length 6. What about length 5?
- (x) They share it too :: Every beginning of a shared opening is shared. So there is one point where agreement ends for good.
- ( ) It depends on the sixth note :: The sixth note lies behind the first five and has no influence on them.
- ( ) Not necessarily, it has to be tested again :: Testing it again is precisely the work you can save.

## In the worst case, how many notes must be read?
- ( ) Only those of the shortest song :: You read the shortest song's length in *each* of the songs.
- (x) All notes, if every song is the same :: To be sure that identical songs agree, no note may be skipped. So O(total notes) is the best possible worst case.
- ( ) The square of the number of notes :: That happens only if each length is tested from the beginning.

## One of the songs is empty. What follows?
- ( ) It can be ignored, as it contradicts nothing :: The opening must be an opening of *every* song, the empty one included.
- ( ) The task has no answer :: The empty string is an opening of every song, so there is always an answer.
- (x) The answer is the empty string :: The only opening of an empty song is empty.

# Brute
time: O(k · L²)
space: O(L)
Test the opening of length 1, then of length 2, and so on, each time against all k songs. The first five notes are compared again when length 6 is tested, and again for length 7.

```python
def common_opening(songs):
    first = songs[0]
    best = ""
    for length in range(1, len(first) + 1):
        opening = first[:length]
        if not all(s.startswith(opening) for s in songs):
            break
        best = opening
    return best
```

# Optimal
time: O(total notes)
space: O(1)
Go through the songs side by side, one position at a time. As soon as a song ends or has a different note than the first song, everything before that position is the answer. Every note is read once at most.

```python
def common_opening(songs):
    first = songs[0]
    for i, note in enumerate(first):
        for song in songs:
            if i == len(song) or song[i] != note:
                return first[:i]
    return first
```

# Idiomatic
time: O(total notes)
space: O(1)
Of all songs, only the alphabetically smallest and largest matter. Every other song lies between them in the alphabet, so it shares whatever opening these two share. `min` and `max` compare strings quickly in C.

```python
def common_opening(songs):
    low, high = min(songs), max(songs)
    for i, note in enumerate(low):
        if note != high[i]:
            return low[:i]
    return low
```

# Correctness
**Invariant.** When position `i` is examined, all songs agree on positions 0 to i − 1.

This holds at the start, where nothing has been compared. If all songs have the same note at `i`, it holds for i + 1 as well. If a song ends at `i` or differs there, no shared opening can contain position `i`. The opening of length `i` is shared by the invariant, so it is the longest. If the loop runs through the whole first song, that song is an opening of all others, and nothing longer than it can be shared.

# Wrong turns
- Letting the index run over the first song without checking the others' lengths. For `["abc", "ab"]` that ends in an IndexError.
- Looking for the longest common *piece* anywhere in the songs. In `["gab", "ab"]` the piece `ab` is shared, but no opening is.
- Collecting every matching position instead of stopping at the first difference. `["abc", "adc"]` would then give `ac`.

# Interview
- When would you use a trie here? => If songs are added over time or many groups are asked about. The shared opening is the way from the root down to the first node with two children or an end mark.
- Can you binary search the length? => Yes. If length L is shared, every smaller length is too. It costs O(log L) tests of up to k · L notes, so the simple scan is no slower in the worst case.
- How would you spread this over several machines? => The shared opening of all songs is the shared opening of the results of the groups, because the operation is associative.

# Edge cases
- One song: the song itself.
- An empty song among the others.
- All songs equal.
- One song is the opening of another.

# Bug
tag: boundary
`zip` stops at the end of the shortest song, which is fine. But the function returns only when it meets a difference. If the songs agree up to the end of the shortest one, it returns the complete first song, even if that is longer.

```python
def common_opening(songs):
    first = songs[0]
    for i, notes in enumerate(zip(*songs)):
        if len(set(notes)) > 1:
            return first[:i]
    return first
```

# Tests
```tests
entry = "common_opening"
examples = [
    ((["gabbe", "gabd", "gabbf"],), "gab", "the fourth note differs"),
    ((["ed", "fed"],), "", "the first notes already differ"),
    ((["cab", "cabbage", "ca"],), "ca", "the shortest song limits the opening"),
]
edges = [((["fade"],), "single"), ((["", "a"],), "empty-song"), ((["aaa", "aaa", "aaa"],), "all-equal"), ((["abc", "adc"],), "agrees-again-later"), ((["bag", "bagg"],), "prefix")]
def gen(rng):
    root = "".join(rng.choice("ab") for _ in range(rng.randint(0, 4)))
    return ([root + "".join(rng.choice("ab") for _ in range(rng.randint(0, 3))) for _ in range(rng.randint(1, 4))],)
def big(rng, n):
    base = "".join(rng.choice("abcdefg") for _ in range(n))
    return ([base + "a", base + "b"] + [base + "c"] * 7,)
sizes = [6000, 25000, 100000]
```
