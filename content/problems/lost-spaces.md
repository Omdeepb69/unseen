---
id: lost-spaces
title: The lost spaces
level: 3
concepts: [dp-1d, dp-partition]
lookalikes: [greedy, sliding-window, two-pointers]
tier: interview
minutes: 25
signature: def lost_spaces(text: str, words: list[str]) -> bool:
tell: Can a string be cut completely into allowed pieces? The rest depends only on where the last cut is.
transfer: false
related: [lamp-code, gallery-steps]
---
# Statement
An old printer dropped all the spaces from a label. You have the list of words that may appear on labels. Each word can be used any number of times.

Return whether `text` can be cut into words from the list, using up every letter.

# Constraints
- 1 ≤ len(text) ≤ 5,000
- 1 ≤ len(words) ≤ 1,000
- 1 ≤ len(words[i]) ≤ 20
- All strings consist of lowercase letters

# Hints
1. Look at the end of the text. If it can be cut, some word is the last one. What must be true of the part before it?
2. The part before is again a beginning of the text. So the only thing that matters is how long that beginning is.
3. `ok[i]`: can the first i letters be cut? It is true if a word ends at i and `ok` holds where that word begins.
4. No word is longer than 20 letters. So only 20 starting points are possible for each end.

# Coach
## Someone always takes the longest word that fits at the front. What is the danger?
- ( ) None, a longer word leaves less work :: Less work is not the goal. The rest must also be made of words.
- (x) It can leave a rest that cannot be cut :: With "ab", "abc", "cd" and the text "abcd", taking "abc" leaves "d". Taking "ab" first works.
- ( ) It only fails when words repeat :: The example above has no repeats.

## Two ways of cutting have both used the first 9 letters. What do they have in common from here?
- ( ) Nothing, they used different words :: Words can be used again, so the ones used earlier have no influence.
- ( ) The number of words that are left :: The number of words is not limited.
- (x) Everything that can still happen :: So one yes or no per position is enough.

## For each end position, how many starts must be tested?
- (x) At most 20 :: That is the length of the longest word. Longer pieces cannot be in the list. With 5,000 positions, that is 100,000 lookups in a set.
- ( ) All earlier positions :: Correct but wasteful: up to 12,500,000 slices, many of them thousands of letters long.
- ( ) One, the position of the last cut :: There may be several last cuts that work, and you do not know which one.

# Brute
time: O(2ⁿ)
space: O(n)
Try every word that fits at the front and continue with the rest. If the rest fails, go back and try the next word. Texts such as "aaaa...b" make every path fail at the very end.

```python
def lost_spaces(text, words):
    def fits(start):
        if start == len(text):
            return True
        return any(text.startswith(w, start) and fits(start + len(w))
                   for w in words)
    return fits(0)
```

# Optimal
time: O(n · L²)
space: O(n + total length of the words)
`ok[i]` says whether the first i letters can be cut. For each i, test the pieces that end there and are at most L letters long, L being the longest word. The words are in a set, so one lookup costs only the building of the slice.

```python
def lost_spaces(text, words):
    known = set(words)
    longest = max(map(len, known))
    ok = [True] + [False] * len(text)
    for end in range(1, len(text) + 1):
        for start in range(max(0, end - longest), end):
            if ok[start] and text[start:end] in known:
                ok[end] = True
                break
    return ok[-1]
```

# Idiomatic
time: O(n · (number of different lengths) · L)
space: O(n)
Push forwards from the positions that can be reached. Only word lengths that really occur are tested.

```python
def lost_spaces(text, words):
    known = set(words)
    lengths = sorted({len(w) for w in known})
    reached = {0}
    for start in range(len(text)):
        if start in reached:
            for size in lengths:
                if text[start:start + size] in known:
                    reached.add(start + size)
    return len(text) in reached
```

# Correctness
Induction over i. The empty beginning can be cut into zero words, so `ok[0]` is true. If the first i letters can be cut, let w be the last word. It starts at some position s with i − s ≤ L, and the first s letters can be cut as well, so `ok[s]` is true and the loop finds it. The other way round, if the loop finds a start s with `ok[s]` true and a word from s to i, then the cut of the first s letters followed by this word is a cut of the first i letters.

# Wrong turns
- Always taking the longest or the shortest word that fits. Both leave a dead end for suitable lists.
- Checking whether every letter is covered by some word. Words may then overlap: "abc" with "ab" and "bc" cannot be cut.
- Searching in the list `words` instead of a set. Each lookup then compares up to 1,000 strings.

# Interview
- How do you return one possible sentence? => Store for each reachable end the start of its last word, then walk back from the end.
- How do you return all sentences? => Backtracking, but only through positions from which the end can be reached. The output itself may be exponential.
- What if there are 100,000 words? => Put them into a trie and walk forwards from every reachable position, letter by letter. The walk stops as soon as no word continues.

# Edge cases
- The text is a single word.
- A letter that occurs in no word.
- One word is the beginning of another.
- The same word many times in a row.

# Bug
tag: greedy
At each position the longest fitting word is taken and never questioned. When a shorter word would have been needed, the scan ends in a dead end and reports False.

```python
def lost_spaces(text, words):
    by_length = sorted(words, key=len, reverse=True)
    start = 0
    while start < len(text):
        for w in by_length:
            if text.startswith(w, start):
                start += len(w)
                break
        else:
            return False
    return True
```

# Tests
```tests
entry = "lost_spaces"
examples = [
    (("teapot", ["tea", "pot", "tep"]), True, "tea pot"),
    (("abcd", ["ab", "abc", "cd"]), True, "ab cd. Starting with abc is a dead end."),
    (("carton", ["car", "cart", "ton", "to"]), True, "car ton"),
]
edges = [(("a", ["a"]), "single"), (("a", ["b"]), "impossible"), (("abab", ["ab"]), "duplicates"), (("abc", ["ab", "bc"]), "overlap"), (("aaaaaaa", ["aaaa", "aaa"]), "all-equal"), (("ab", ["abc"]), "word-too-long")]
def gen(rng):
    words = ["".join(rng.choice("ab") for _ in range(rng.randint(1, 3))) for _ in range(rng.randint(1, 4))]
    if rng.random() < 0.5:
        return ("".join(rng.choice(words) for _ in range(rng.randint(1, 4))), words)
    return ("".join(rng.choice("ab") for _ in range(rng.randint(1, 9))), words)
def big(rng, n):
    return ("a" * (n - 1) + "b", ["a" * k for k in range(1, 21)])
sizes = [40, 800, 5000]
```
