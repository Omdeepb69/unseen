---
id: one-letter-at-a-time
title: One letter at a time
level: 4
concepts: [graph-modelling, bfs, strings]
lookalikes: [dp-strings, tries, backtracking]
tier: interview
minutes: 35
signature: def fewest_changes(start: str, goal: str, words: list[str]) -> int:
tell: "Fewest changes" from one word to another through allowed words: words are vertices, a change is an edge.
transfer: false
related: [matching-tiles, ones-and-zeros]
---
# Statement
A sign maker can replace one letter of a sign per day. Every evening the sign must show a word from the list `words`, because the shop stays open. The sign shows `start` now, which need not be in the list. All words have the same length.

Return the fewest days until the sign shows `goal`, or `-1` if it is impossible. If `start` equals `goal`, the answer is 0.

# Constraints
- 0 ≤ len(words) ≤ 5,000
- 1 ≤ word length ≤ 10
- All words consist of lowercase letters, and all have the same length as `start` and `goal`

# Hints
1. What is a situation here, and what is a move? Do all moves cost the same?
2. You need the fewest moves between two situations. Which search is made for that?
3. Finding the neighbours of a word by comparing it with all others costs 5,000 comparisons per word. How can words that differ in one place find each other without a comparison?
4. `cord` and `card` both turn into `c_rd` if you blank out the second letter. Put each word into a bucket for each of its patterns. The neighbours of a word are the words in its buckets.

# Coach
## Why is this a BFS and not an edit distance?
- ( ) Edit distance is too slow for 10 letters :: A table of 10 × 10 cells is tiny. Speed is not the reason.
- (x) Every intermediate word must be in the list :: Edit distance counts the letters that differ. Here the way may need detours, or may not exist at all.
- ( ) The words may have different lengths :: They all have the same length.

## What is the bottleneck of a plain BFS over 5,000 words?
- (x) Finding the neighbours :: Comparing with every other word gives 25,000,000 word comparisons, tens of seconds in Python.
- ( ) The queue :: It takes each word once, so 5,000 entries.
- ( ) Storing the distances :: One number per word.

## How large do the buckets get in total?
- ( ) 5,000 × 5,000 entries :: That would be all pairs. A word goes only into the buckets of its own patterns.
- ( ) 26 × 5,000 entries :: The number of possible letters does not matter, because a pattern has a blank instead of a letter.
- (x) 5,000 × 10 entries :: One entry per word and position.

## The goal is not in `words`. What follows?
- ( ) Add it, it must be allowed :: The statement requires every evening's word to be in the list, including the last.
- (x) The answer is -1, unless start equals goal :: The sign can never show it.
- ( ) The search needs one step more :: No number of steps leads to a word that is not allowed.

# Brute
time: O(w² × L) for w words of length L
space: O(w)
Breadth-first search that compares the current word with every word not yet reached. The search itself is right. Nearly all of the time goes into comparisons that find nothing.

```python
from collections import deque

def fewest_changes(start, goal, words):
    def one_apart(a, b):
        return sum(x != y for x, y in zip(a, b)) == 1

    dist = {start: 0}
    queue = deque([start])
    while queue:
        word = queue.popleft()
        if word == goal:
            return dist[word]
        for other in words:
            if other not in dist and one_apart(word, other):
                dist[other] = dist[word] + 1
                queue.append(other)
    return -1
```

# Optimal
time: O(w × L²)
space: O(w × L²)
Sort the words into buckets by pattern first. The neighbours of a word stand in its L buckets. A bucket is emptied after its first use: all its words have been reached then, and reading it again could find nothing new. So each bucket entry is read once.

```python
from collections import defaultdict, deque

def fewest_changes(start, goal, words):
    bucket = defaultdict(list)
    for word in words:
        for i in range(len(word)):
            bucket[word[:i] + "_" + word[i+1:]].append(word)
    dist = {start: 0}
    queue = deque([start])
    while queue:
        word = queue.popleft()
        if word == goal:
            return dist[word]
        for i in range(len(word)):
            pattern = word[:i] + "_" + word[i+1:]
            for other in bucket.pop(pattern, ()):
                if other not in dist:
                    dist[other] = dist[word] + 1
                    queue.append(other)
    return -1
```

# Idiomatic
time: O(w × L² × 26)
space: O(w × L)
Search from both ends and always expand the smaller side. Two small rings cover far fewer words than one large one. The neighbours come from trying all 26 letters at each position and keeping those in the set `free`.

```python
from string import ascii_lowercase

def fewest_changes(start, goal, words):
    if start == goal:
        return 0
    free = set(words)
    if goal not in free:
        return -1
    near, far = {start}, {goal}
    free -= {start, goal}
    days = 0
    while near and far:
        days += 1
        ring = set()
        for word in near:
            for i in range(len(word)):
                for ch in ascii_lowercase:
                    ring.add(word[:i] + ch + word[i+1:])
        if ring & far:
            return days
        near = ring & free
        free -= near
        if len(near) > len(far):
            near, far = far, near
    return -1
```

# Correctness
Let the words be vertices, with an edge between two words that differ in exactly one place. A plan for the sign is a route from `start` to `goal` in this graph, and its days are its edges. All edges cost one day, so BFS finds the fewest.

Two different words share a bucket exactly when they agree everywhere except at the blank. So buckets give exactly the edges.

Emptying a bucket is safe: when it is read, all its words have been reached. Any word that would read it later could only find words that already have a distance that is no larger.

# Wrong turns
- Returning the number of letters that differ. `cat` to `dog` has three differences, but the list may force a longer way or none.
- Trying always to fix a wrong letter. Sometimes a letter that is already right has to change for a while.
- Counting words instead of changes. A chain of 4 words has 3 changes.

# Interview
- How do you return the chain of words? => Store for each word the one it was reached from, then walk back from the goal.
- How do you find **all** shortest chains? => Store every predecessor in the ring before, not only the first one. Then walk back through all of them with backtracking.
- When is the search from both ends worth it? => When both ends are known and each word has many neighbours. With b neighbours and distance d, about 2 × b^(d/2) words are seen instead of b^d.

# Edge cases
- `start` equals `goal`: 0, even with an empty list.
- `goal` is not in the list: -1.
- `start` is not in the list.
- Words of one letter: every word is one step from every other.
- Repeated words in the list.

# Bug
tag: missing-goal-check
The goal is added to the allowed words to make sure that the search can find it. But the rules say every shown word must be in the list. If the goal is missing there, the answer has to be -1.

```python
from collections import defaultdict, deque

def fewest_changes(start, goal, words):
    words = set(words) | {goal}
    bucket = defaultdict(list)
    for word in words:
        for i in range(len(word)):
            bucket[word[:i] + "_" + word[i+1:]].append(word)
    dist = {start: 0}
    queue = deque([start])
    while queue:
        word = queue.popleft()
        if word == goal:
            return dist[word]
        for i in range(len(word)):
            pattern = word[:i] + "_" + word[i+1:]
            for other in bucket.pop(pattern, ()):
                if other not in dist:
                    dist[other] = dist[word] + 1
                    queue.append(other)
    return -1
```

# Tests
```tests
entry = "fewest_changes"
examples = [
    (("cold", "warm", ["cord", "card", "ward", "warm", "word"]), 4, "cold, cord, card, ward, warm (or over word)"),
    (("cat", "dog", ["cot", "cog", "dot"]), -1, "dog itself is not in the list"),
    (("lamp", "limp", ["limp", "lump"]), 1, "one letter"),
]
edges = [(("a", "a", []), "already-there"), (("a", "c", ["a", "b", "c"]), "single-letter"), (("ab", "cd", ["cb"]), "goal-missing"), (("ab", "cd", ["cd"]), "gap"), (("aa", "ba", ["ab", "bb", "ba", "ba"]), "duplicates"), (("aaa", "bbb", ["aab", "abb", "bbb", "baa"]), "chain")]
def gen(rng):
    word = lambda: "".join(rng.choice("abc") for _ in range(3))
    words = [word() for _ in range(rng.randint(0, 12))]
    return (word(), rng.choice(words) if words and rng.random() < 0.85 else word(), words)
def big(rng, n):
    word = lambda: "".join(rng.choice("abcdefgh") for _ in range(5))
    words = list({word() for _ in range(n)})
    return (words[0], "zzzzz", words)
sizes = [1500, 3000, 6000]
```
