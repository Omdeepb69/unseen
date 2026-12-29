---
id: shortest-clip
title: The shortest clip
level: 4
concepts: [sliding-window, frequency]
lookalikes: [dp-subsequence, two-pointers, binary-search]
tier: interview
minutes: 40
signature: def shortest_clip(footage: str, wanted: str) -> str:
tell: Shortest contiguous piece that contains at least certain counts, and a longer piece never contains less.
transfer: false
related: [scrambled-code, repaint-panels]
---
# Statement
A camera writes one letter per second for what it saw: `"b"` for a bird, `"F"` for a fox, and so on. Upper and lower case are different things.

You need the shortest piece of uncut footage that shows everything in `wanted`. If a letter occurs twice in `wanted`, the piece must contain it at least twice. The order does not matter, and other letters may be in between.

Return that piece. If there are several shortest ones, return the one that starts first. If there is none, return `""`.

# Constraints
- 0 ≤ len(footage) ≤ 100,000
- 1 ≤ len(wanted) ≤ 100,000
- Both contain only letters

# Hints
1. If a piece already shows everything, what happens when you make it longer? And when you cut its first second?
2. Let a window grow on the right until it shows everything. Then shorten it from the left for as long as it still does.
3. How do you know, without comparing two whole dictionaries each time, that everything wanted is present?
4. Keep one number: how many wanted letters, counted with repeats, are still missing. A letter that enters lowers it only if it was still needed.
5. Let the counts go below zero. A negative count means the window has more of this letter than it needs, so one can leave without harm.

# Coach
## What is different from a "longest stretch" window?
- ( ) Nothing, record the answer after repairing :: Here the window is good when it is large. Repairing is not the goal.
- (x) It is recorded while being shortened :: For "shortest", each shortened legal window is a better candidate than the one before.
- ( ) The left end has to move back at times :: It does not. A start whose shortest legal end was found is finished.

## wanted is "aab". When does the window show everything?
- ( ) When it contains the letters a and b :: One a is not enough. Repeats count.
- ( ) When it contains exactly two a's and one b :: More is fine. "caxabaa" also shows everything.
- (x) When it has two or more a's and a b :: This is a condition per letter, with "at least".

## Checking a window by comparing two dictionaries works. Why avoid it?
- (x) It costs up to 52 steps for every move of a pointer :: That is still linear, but slow in Python. One running number of missing letters answers it in one step.
- ( ) Dictionaries cannot be compared with "at least" :: `Counter` can do it: `need <= have`. It is correct, and slower.
- ( ) It gives wrong results with repeated letters :: Counters handle repeats. Sets are what would go wrong.

# Brute
time: O(n²)
space: O(1), at most 52 counts
From every start, extend to the right until everything is shown. That gives the shortest clip for this start. Every start counts the same letters again.

```python
from collections import Counter

def shortest_clip(footage, wanted):
    best = ""
    for left in range(len(footage)):
        need = Counter(wanted)
        missing = len(wanted)
        for right in range(left, len(footage)):
            if need[footage[right]] > 0:
                missing -= 1
            need[footage[right]] -= 1
            if missing == 0:
                if not best or right - left + 1 < len(best):
                    best = footage[left:right + 1]
                break
    return best
```

# Optimal
time: O(n + m)
space: O(1), at most 52 counts
`need[c]` says how many more c the window requires. It goes negative when there are spare ones. `missing` counts the letters still required in total. When it reaches 0, move `left` past everything spare, record the window, then let the first required letter go and continue.

```python
from collections import Counter

def shortest_clip(footage, wanted):
    need = Counter(wanted)
    missing = len(wanted)
    left, start, size = 0, 0, len(footage) + 1
    for right, c in enumerate(footage):
        if need[c] > 0:
            missing -= 1
        need[c] -= 1
        if missing:
            continue
        while need[footage[left]] < 0:     # spare, let it go
            need[footage[left]] += 1
            left += 1
        if right - left + 1 < size:
            start, size = left, right - left + 1
        need[footage[left]] += 1           # break the window
        missing += 1
        left += 1
    return footage[start:start + size] if size <= len(footage) else ""
```

# Idiomatic
time: O(n + m)
space: O(n)
Throw away everything that is not wanted first, and keep the rest with positions. If the footage is long and few letters are wanted, the window moves over a much shorter list.

```python
from collections import Counter

def shortest_clip(footage, wanted):
    need, missing = Counter(wanted), len(wanted)
    hits = [(i, c) for i, c in enumerate(footage) if c in need]
    best, left = (len(footage) + 1, 0), 0
    for i, c in hits:
        missing -= need[c] > 0
        need[c] -= 1
        while missing == 0:
            j, d = hits[left]
            best = min(best, (i - j + 1, j))
            need[d] += 1
            missing += need[d] > 0
            left += 1
    size, start = best
    return footage[start:start + size] if size <= len(footage) else ""
```

# Correctness
**The counts are right.** `need[c]` is always the number wanted minus the number in the window. `missing` is the sum of the positive ones, so it is 0 exactly when the window shows everything.

**No best clip is missed.** Fix a right end. If any clip ending there is legal, the inner loop stops at the largest legal `left`, because it advances only past spare letters and halts at one that is required. That is the shortest clip for this right end.

After recording, one required letter is dropped. Could that start still be useful with a later right end? The clip would be longer than the one just recorded, so no. And `left` never needs to move back, since a longer clip loses nothing that a shorter one shows.

Recording only on a strict improvement keeps the earliest start among equals.

# Wrong turns
- Using sets. For wanted = "aa" and footage = "ab" a set says that everything is shown.
- Lowering `missing` for every wanted letter that enters. In "aab" for wanted = "ab" the second a must not count.
- Building the slice `footage[left:right + 1]` at each improvement. Up to n copies of up to n letters. Keep the borders and slice once.

# Interview
- What if the wanted letters must appear in the given order? => Then a window with counts does not work. It is a subsequence question: for each end, track the latest start that matches each prefix of `wanted`.
- What if `footage` is a stream? => The loop reads each letter once. You must buffer the current window, because letters leaving on the left have to be known.
- What if there are many queries on the same footage? => Store the positions of each letter. Each query then only visits positions of its own letters.

# Edge cases
- `wanted` is longer than `footage`: `""`.
- A wanted letter that never occurs: `""`.
- The whole footage is the answer.
- Repeats in `wanted`.
- Several shortest clips: the first one counts.

# Bug
tag: overcounting
Every wanted letter that enters lowers `missing`, even if the window already has enough of it. For wanted = "ab" the piece "aa" then counts as complete.

```python
from collections import Counter

def shortest_clip(footage, wanted):
    need = Counter(wanted)
    missing = len(wanted)
    left, start, size = 0, 0, len(footage) + 1
    for right, c in enumerate(footage):
        if c in need:
            missing -= 1
            need[c] -= 1
        while missing <= 0:
            if right - left + 1 < size:
                start, size = left, right - left + 1
            d = footage[left]
            if d in need:
                need[d] += 1
                missing += 1
            left += 1
    return footage[start:start + size] if size <= len(footage) else ""
```

# Tests
```tests
entry = "shortest_clip"
examples = [
    (("foxbirdxfob", "bfo"), "fob", "\"foxb\" also has all three, but is longer"),
    (("aab", "aa"), "aa", "both a's are needed"),
    (("bird", "x"), "", "never seen"),
]
edges = [(("", "a"), "empty"), (("a", "a"), "single"), (("a", "aa"), "too-short"), (("abab", "ab"), "ties"), (("xaybzc", "abc"), "gaps"), (("aA", "A"), "case")]
def gen(rng):
    n = rng.randint(0, 10)
    return ("".join(rng.choice("abc") for _ in range(n)), "".join(rng.choice("abc") for _ in range(rng.randint(1, 4))))
def big(rng, n):
    return ("".join(rng.choice("abcdefgh") for _ in range(n)), "abcdefgh" * (n // 16))
sizes = [2000, 6000, 18000]
```
