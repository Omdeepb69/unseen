---
id: parts-scanner
title: The parts scanner
level: 5
concepts: [aho-corasick, tries, kmp]
lookalikes: [frequency, sliding-window, dp-strings]
tier: contest
minutes: 45
signature: def count_parts(tape: str, parts: list[str]) -> list[int]:
tell: Many patterns, one long text, and every occurrence counts.
transfer: false
related: [drum-motif]
---
# Statement
A machine prints a long tape of letters. A factory has a catalogue of part codes, and wants to know how often each code can be read on the tape.

Return a list with one number per code in `parts`: at how many positions of `tape` does the code begin? Occurrences may overlap each other, and one code may be contained in another. The codes are all different.

# Constraints
- 0 ≤ len(tape) ≤ 100,000
- 1 ≤ len(parts) ≤ 1,000
- 1 ≤ len(parts[i]), and all codes together have at most 100,000 letters
- Only lowercase letters appear.

# Hints
1. Searching the tape once per code reads it up to 1,000 times. How could you look for all codes in one pass?
2. In a trie of all codes, you can follow several codes at once. What do you do when the next letter has no branch?
3. Go to the longest ending of what you have read that is still the beginning of some code. Prepare this jump for every node, level by level.
4. Count only how often you **stand** on each node. A visit to a node is also a visit to everything on its chain of jumps. Pass the counts along the chain at the end, longest words first.

# Coach
## What does scanning the tape separately for each code cost?
- (x) Up to len(tape) · len(parts) positions, 100,000,000 here :: Even if most positions fail at the first letter, that is far too much.
- ( ) As much as reading all codes once :: The codes are short. The tape is read again for each one.
- ( ) O(len(tape)), because codes are short :: Short codes make each comparison cheap, but not the number of comparisons.

## The tape so far ends in "she". The codes are "she", "he" and "hers". Where should the scan stand?
- ( ) At "he", because it can still become "hers" :: From "she" you can still reach that node by one jump. Standing on "he" at once would forget the longer word.
- (x) At "she", the longest ending that begins a code :: "he" is one jump away, so nothing is lost.
- ( ) At both :: One place is enough. The jumps list the shorter ones.

## Codes like a, aa, aaa, ... all end at the same letter. How do you avoid 1,000 additions per letter?
- ( ) Skip codes that are contained in others :: Their occurrences must be counted as well.
- ( ) Stop the scan at the longest code :: Then shorter ones are not counted.
- (x) Count visits per node, and hand them down the jump chain once at the end :: Each node passes its sum to one other node, so this costs one addition per node.

# Brute
time: O(tape · number of codes · length)
space: O(1)
For each code, test each position of the tape.

```python
def count_parts(tape, parts):
    out = []
    for part in parts:
        hits = 0
        for i in range(len(tape) - len(part) + 1):
            if tape.startswith(part, i):
                hits += 1
        out.append(hits)
    return out
```

# Optimal
time: O(tape + total length of the codes)
space: O(total length of the codes)
Build a trie. Breadth first, give each node its failure link: the longest proper ending that is also in the trie. Walk through the tape once and count visits per node. At the end go through the nodes from deep to shallow and add each count to the node behind the link.

```python
from collections import deque

def count_parts(tape, parts):
    kids, fail, ends = [{}], [0], []
    for part in parts:
        u = 0
        for c in part:
            if c not in kids[u]:
                kids[u][c] = len(kids)
                kids.append({})
                fail.append(0)
            u = kids[u][c]
        ends.append(u)

    order, queue = [], deque(kids[0].values())
    while queue:                         # level by level
        u = queue.popleft()
        order.append(u)
        for c, v in kids[u].items():
            f = fail[u]
            while f and c not in kids[f]:
                f = fail[f]
            fail[v] = kids[f].get(c, 0)
            queue.append(v)

    visits, u = [0] * len(kids), 0
    for c in tape:
        while u and c not in kids[u]:
            u = fail[u]
        u = kids[u].get(c, 0)
        visits[u] += 1
    for u in reversed(order):            # long words first
        visits[fail[u]] += visits[u]
    return [visits[u] for u in ends]
```

# Idiomatic
time: O(tape · number of different lengths)
space: O(tape)
Often better in practice: codes have few different lengths. For each length, count all blocks of the tape with that length in a `Counter` and look the codes up. With 20 different lengths that is 20 passes. With 400 different lengths it is slow.

```python
from collections import Counter, defaultdict

def count_parts(tape, parts):
    by_length = defaultdict(set)
    for part in parts:
        by_length[len(part)].add(part)
    count = Counter()
    for size, wanted in by_length.items():
        for i in range(len(tape) - size + 1):
            block = tape[i:i + size]
            if block in wanted:
                count[block] += 1
    return [count[part] for part in parts]
```

# Correctness
**Invariant.** After each letter, the scan stands on the node of the longest ending of the tape read so far that begins some code. The failure links list all shorter endings with this property, in order of falling length. If a letter fits none, the root is right. This is the invariant of KMP, with a trie in place of a single word.

**Counting.** A code w ends at this letter exactly when w is an ending of the current node's word, so when w lies on its failure chain. So the number of occurrences of w is the number of visits to nodes whose chain contains w. Links lead to shorter words. When nodes are processed from long to short, each has received everything before it passes its sum on.

# Wrong turns
- Counting only the node you stand on. For the tape "she" with the codes "she" and "he", the "he" is missed.
- Going back to the root on a mismatch. For the tape "aab" and the code "ab", the second "a" is then lost as a beginning.
- Handing the counts on in the order the nodes were created. A long word can be older than a shorter one it must feed.
- `tape.count(code)`. It does not count overlaps: "aaa".count("aa") is 1, not 2.

# Interview
- When is this overkill? => For up to about 50 codes. A loop with `str.find` runs in C and is easier to read.
- How would you find whole words only? => Split the tape at the spaces and count the words in a dictionary.
- What if new codes arrive while the machine runs? => The links would have to be rebuilt. A common trick keeps several automata of sizes 1, 2, 4, 8 and merges them as they fill up.

# Edge cases
- An empty tape: only zeros.
- A code longer than the tape.
- One code inside another, at its beginning, middle or end.
- Codes made of one repeated letter, which overlap themselves.

# Bug
tag: missing-case
Visits are counted only at the exact node. Codes that are endings of longer codes are missed whenever the scan stands on the longer one.

```python
from collections import deque

def count_parts(tape, parts):
    kids, fail, ends = [{}], [0], []
    for part in parts:
        u = 0
        for c in part:
            if c not in kids[u]:
                kids[u][c] = len(kids)
                kids.append({})
                fail.append(0)
            u = kids[u][c]
        ends.append(u)
    queue = deque(kids[0].values())
    while queue:
        u = queue.popleft()
        for c, v in kids[u].items():
            f = fail[u]
            while f and c not in kids[f]:
                f = fail[f]
            fail[v] = kids[f].get(c, 0)
            queue.append(v)
    visits, u = [0] * len(kids), 0
    for c in tape:
        while u and c not in kids[u]:
            u = fail[u]
        u = kids[u].get(c, 0)
        visits[u] += 1
    return [visits[u] for u in ends]
```

# Tests
```tests
entry = "count_parts"
examples = [
    (("ushers", ["he", "she", "hers", "his"]), [1, 1, 1, 0], "he is inside she"),
    (("aaaa", ["a", "aa", "aaa"]), [4, 3, 2], "occurrences overlap"),
    (("abcab", ["ab", "bc", "x"]), [2, 1, 0], "x is never printed"),
]
edges = [(("", ["a"]), "empty"), (("a", ["a"]), "single"), (("ab", ["abc"]), "longer than the tape"), (("aab", ["ab"]), "overlapping start"), (("abcabcd", ["abcd", "bc", "c"]), "nested")]
def gen(rng):
    words = {"".join(rng.choice("ab") for _ in range(rng.randint(1, 4))) for _ in range(rng.randint(1, 5))}
    return ("".join(rng.choice("ab") for _ in range(rng.randint(0, 14))), sorted(words))
def big(rng, n):
    words = set()
    while len(words) < 400:
        words.add("".join(rng.choice("abc") for _ in range(rng.randint(8, 24))))
    return ("".join(rng.choice("abc") for _ in range(n)), sorted(words))
sizes = [4000, 16000, 50000]
```
