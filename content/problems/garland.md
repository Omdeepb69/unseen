---
id: garland
title: A garland without twins
level: 3
concepts: [greedy, heap-patterns, frequency]
lookalikes: [backtracking, two-pointers, sort-patterns]
tier: interview
minutes: 30
signature: def garland(lamps: str) -> str:
tell: Rearrange so that equal items never touch. The only obstacle is an item that occurs too often.
transfer: false
related: [kiln-schedule]
---
# Statement
You have a box of coloured lamps, written as a string in which each lowercase letter is a colour. Put **all** lamps on one string so that no two neighbours have the same colour.

Return any such order as a string. If there is none, return the empty string.

# Constraints
- 1 ≤ len(lamps) ≤ 100,000
- `lamps` contains lowercase letters only

# Hints
1. Try "aaab" and "aaabb". Why does one work and the other not?
2. The colour that occurs most often is the hardest to place. How many lamps of it can a garland of length n carry at most?
3. If the most frequent colour fits, everything fits. In which order should you place the colours?
4. Fill the places 0, 2, 4, ... first, starting with the most frequent colour. When you pass the end, go on with 1, 3, 5, ...

# Coach
## A garland has 7 places. How often may one colour occur at most?
- ( ) 3 :: There is room for more: places 0, 2, 4 and 6.
- (x) 4 :: Every second place, starting at the first: (7 + 1) // 2.
- ( ) 6 :: Six equal lamps on seven places must touch somewhere.

## You always place any colour that differs from the last one. What can go wrong?
- (x) A frequent colour is left over at the end :: For "aabc", starting with b, c leaves a a. The most frequent colour must be used early.
- ( ) Nothing, the result is always valid :: The rule never looks ahead. The end can be stuck.
- ( ) The garland gets too long :: Every lamp is used exactly once, so the length is fixed.

## You fill even places first, most frequent colour first. Which colour can cross from the last even place to place 1?
- ( ) Several, one after another :: Only one colour is being placed at the moment when the end is reached.
- ( ) None, the wrap always happens between two colours :: Often it does, but not always: "aabbcc" puts a on 0, 2 and b on 4, 1.
- (x) At most one, and its places do not touch :: It takes the last even places and the first odd ones. They would touch only if the colour filled more than half of all places.

# Brute
time: O(n²)
space: O(n)
Build the garland from left to right. For each place, recount the lamps that are left, and take the most frequent colour that differs from the last one. The rule is right, but the counts hardly change from one place to the next.

```python
def garland(lamps):
    left, order = list(lamps), []
    while left:
        choices = [(left.count(c), c) for c in set(left)
                   if not order or c != order[-1]]
        if not choices:
            return ""
        _, colour = max(choices)
        order.append(colour)
        left.remove(colour)
    return "".join(order)
```

# Optimal
time: O(n)
space: O(n)
Count the colours. If one of them occurs more than `(n + 1) // 2` times, give up. Otherwise line up the lamps by colour, most frequent first, and deal them onto the even places, then onto the odd ones. Equal lamps are two places apart.

```python
from collections import Counter

def garland(lamps):
    n = len(lamps)
    ranked = Counter(lamps).most_common()
    if ranked[0][1] > (n + 1) // 2:
        return ""
    row = [c for c, count in ranked for _ in range(count)]
    order = [""] * n
    half = (n + 1) // 2
    order[::2] = row[:half]
    order[1::2] = row[half:]
    return "".join(order)
```

# Idiomatic
time: O(n log k)
space: O(k)
A max-heap of (count, colour) for k colours. Take the most frequent colour, and hold it back for one round so that it cannot follow itself. This version also adapts to a longer distance: hold back more colours.

```python
from collections import Counter
from heapq import heapify, heappop, heappush

def garland(lamps):
    heap = [(-count, c) for c, count in Counter(lamps).items()]
    heapify(heap)
    order, held = [], None
    while heap:
        count, colour = heappop(heap)
        order.append(colour)
        if held:
            heappush(heap, held)
        held = (count + 1, colour) if count + 1 else None
    return "".join(order) if not held else ""
```

# Correctness
**Necessary.** Between two equal lamps there must be another place, so a colour can occupy at most every second place, which is `(n + 1) // 2` of n.

**Sufficient.** Lamps of one colour are neighbours in `row`. Those that all land on even places, or all on odd places, are at least two apart.

One colour may be split: it fills the last even places and the first odd ones. If it is the first colour in `row`, it has at most `(n + 1) // 2` lamps, exactly the even places, so it is not split. If it is a later colour with c lamps, the first colour has at least c lamps too and comes before it. So its first even place is at least 2c. Its odd places are 1, 3, ... and it has fewer than c of them, so the last one is at most 2c - 3. The two groups do not touch.

# Wrong turns
- Shuffling until it works. For many letters with one frequent colour the chance is close to zero.
- Placing the frequent colour last. For "abaca" sorted as b, c, a, a, a the places 0, 2, 4 get b, c, a and the odd places a, a, so a meets a at the end.
- Testing `count > n // 2`. For "aab" the colour a occurs 2 times, 3 // 2 is 1, but "aba" is fine.

# Interview
- What if equal lamps must be at least d places apart? => Use the heap version and hold back the last d − 1 colours in a queue. If the heap is empty while lamps are still held back, there is no solution.
- Why does the most frequent colour come first? => Exchange argument: it has the least freedom. Any other order can only leave more of it for the end.
- What if you may only swap two lamps at a time and want few swaps? => That is a different and harder question. The greedy order says nothing about the distance from the given one.

# Edge cases
- One lamp: it is the answer
- Two equal lamps: impossible
- A colour with exactly (n + 1) // 2 lamps and n odd
- All lamps different

# Bug
tag: wrong-order
The colours are dealt in alphabetical order. The check for impossible boxes is right, but a frequent colour late in the alphabet gets split between the last even and the first odd places, and its lamps touch.

```python
from collections import Counter

def garland(lamps):
    n = len(lamps)
    if max(Counter(lamps).values()) > (n + 1) // 2:
        return ""
    row = sorted(lamps)
    order = [""] * n
    half = (n + 1) // 2
    order[::2] = row[:half]
    order[1::2] = row[half:]
    return "".join(order)
```

# Tests
```tests
entry = "garland"
examples = [
    (("aaabb",), "ababa", "The only possible order."),
    (("aaab",), "", "Three equal lamps need five places."),
    (("aabc",), "abac", "Other orders such as baca are accepted as well."),
]
edges = [(("z",), "single"), (("zz",), "impossible"), (("abcd",), "all-different"), (("abbbc",), "exactly-half"), (("abbb",), "too-many"), (("aabbcc",), "all-tied")]
def check(args, got, want):
    if not isinstance(got, str):
        return False
    if want == "":
        return got == ""
    return sorted(got) == sorted(args[0]) and all(a != b for a, b in zip(got, got[1:]))
def gen(rng):
    return ("".join(rng.choice("abcd"[:rng.randint(1, 4)]) for _ in range(rng.randint(1, 9))),)
def big(rng, n):
    return ("a" * (n // 2) + "".join(rng.choice("bcdefghij") for _ in range(n - n // 2)),)
sizes = [3000, 9000, 27000]
```
