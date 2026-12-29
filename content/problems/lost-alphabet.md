---
id: lost-alphabet
title: The lost alphabet
level: 4
concepts: [topological, strings]
lookalikes: [sort-keys, tries, frequency]
tier: interview
minutes: 35
signature: def recover_alphabet(words: list[str]) -> str:
tell: A sorted list hides pairwise rules "this letter comes before that one", and a complete order is wanted.
transfer: false
related: [kitchen-order, deadlocked-forms]
---
# Statement
Archaeologists find a dictionary of an unknown language. It uses Latin letters, but in an unknown alphabetical order. The words are sorted according to that order, in the usual way: compare letter by letter, and if one word is the beginning of the other, the shorter one comes first.

Return a string with every letter that occurs, each once, in an order that fits the dictionary. Any fitting order is accepted. If no order fits, return an empty string.

# Constraints
- 1 ≤ len(words) ≤ 10,000
- 1 ≤ length of each word ≤ 20
- Only lowercase letters occur

# Hints
1. Two neighbouring words are `"wrt"` and `"wrf"`. What do they tell you about the alphabet? What do they not tell you?
2. Each pair of neighbouring words gives at most one rule "x comes before y". Where does it come from?
3. Rules of the form "x before y" for many pairs, and a complete order is wanted. You know this problem.
4. Two things make it impossible: rules that form a circle, and a longer word directly before its own beginning, such as `"abc"` before `"ab"`.

# Coach
## `"baa"` stands directly before `"abcd"`. What follows?
- ( ) b before a, a before b, a before c :: Only the first difference decides the order of two words. What comes after says nothing.
- (x) b before a, and nothing else :: The first letters differ, and that settles the comparison.
- ( ) Nothing, because the lengths differ :: Length matters only if one word is the beginning of the other.

## Is it enough to compare neighbouring words?
- (x) Yes, rules for distant words follow from them :: If each word is not after the next one, the whole list is sorted. So all neighbours being in order is the complete condition.
- ( ) No, all pairs must be compared :: That gives 50,000,000 comparisons and no order that the neighbours would not already allow.
- ( ) No, only words with the same first letter :: The change of the first letter is a rule too.

## A letter occurs in the words but in no rule. What do you do with it?
- ( ) Leave it out :: Every letter that occurs must appear in the result.
- ( ) Return an empty string, since its place is unknown :: Unknown means free, not impossible.
- (x) Put it anywhere :: It waits for nothing, so it enters the queue at the start.

# Brute
time: O(k! × total letters) for k different letters
space: O(k)
Try every order of the letters that occur, and check whether the words are sorted by it. With 8 letters that is up to 40,320 orders, and with 20 letters it is hopeless.

```python
from itertools import permutations

def recover_alphabet(words):
    letters = sorted(set("".join(words)))
    for order in permutations(letters):
        rank = {ch: i for i, ch in enumerate(order)}
        coded = [[rank[ch] for ch in word] for word in words]
        if all(a <= b for a, b in zip(coded, coded[1:])):
            return "".join(order)
    return ""
```

# Optimal
time: O(total letters)
space: O(k + number of rules)
For each pair of neighbours, find the first position where they differ. That gives one edge between two letters. If there is no difference and the first word is longer, no alphabet fits. Then sort the letters topologically. If letters are left over, the rules contain a circle.

```python
from collections import deque

def recover_alphabet(words):
    after = {ch: [] for word in words for ch in word}
    waiting = dict.fromkeys(after, 0)
    for a, b in zip(words, words[1:]):
        for x, y in zip(a, b):
            if x != y:
                after[x].append(y)       # the only rule here
                waiting[y] += 1
                break
        else:
            if len(a) > len(b):
                return ""                # "abc" before "ab"
    ready = deque(ch for ch in after if waiting[ch] == 0)
    order = []
    while ready:
        x = ready.popleft()
        order.append(x)
        for y in after[x]:
            waiting[y] -= 1
            if waiting[y] == 0:
                ready.append(y)
    return "".join(order) if len(order) == len(after) else ""
```

# Idiomatic
time: O(total letters)
space: O(k²)
`next` with a default finds the first difference, and `graphlib` sorts the letters. Rules are stored in sets, so at most k² of them remain, however many words there are.

```python
from graphlib import CycleError, TopologicalSorter

def recover_alphabet(words):
    before = {ch: set() for word in words for ch in word}
    for a, b in zip(words, words[1:]):
        rule = next(((x, y) for x, y in zip(a, b) if x != y), None)
        if rule:
            before[rule[1]].add(rule[0])
        elif len(a) > len(b):
            return ""
    try:
        return "".join(TopologicalSorter(before).static_order())
    except CycleError:
        return ""
```

# Correctness
A list is sorted exactly when each word is not after its successor. Two words are in the right order exactly when, at their first difference, the letter of the first word comes first, or when there is no difference and the first word is not longer.

So an alphabet fits exactly when it satisfies all collected rules and no pair violates the length condition. The orders that satisfy all rules are the topological orders of the graph of letters. The method returns one if one exists, and otherwise detects the circle because letters are left over.

# Wrong turns
- Collecting rules from all positions of a pair. `"ab"`, `"ba"` would give both a before b and b before a, a contradiction that does not exist.
- Overlooking `"abc"` directly before `"ab"`. There is no differing letter, yet no alphabet allows it.
- Returning only letters that occur in a rule.

# Interview
- How do you know whether the alphabet is unique? => The queue never holds more than one letter at a time.
- What if you want the order that is smallest in our own alphabet? => Use a heap instead of the queue.
- The dictionary is huge and is read as a stream. How much memory is needed? => Only the previous word and at most 26 × 26 rules.

# Edge cases
- A single word: its letters in any order.
- The same word twice in a row: allowed.
- A word before its own beginning: impossible.
- Letters that occur in no rule.

# Bug
tag: missed-case
If two neighbours have no differing letter, the loop ends without a rule and the pair is ignored. For `"abc"` before `"ab"` that is wrong: the shorter word must come first, so no alphabet fits.

```python
from collections import deque

def recover_alphabet(words):
    after = {ch: [] for word in words for ch in word}
    waiting = dict.fromkeys(after, 0)
    for a, b in zip(words, words[1:]):
        for x, y in zip(a, b):
            if x != y:
                after[x].append(y)
                waiting[y] += 1
                break
    ready = deque(ch for ch in after if waiting[ch] == 0)
    order = []
    while ready:
        x = ready.popleft()
        order.append(x)
        for y in after[x]:
            waiting[y] -= 1
            if waiting[y] == 0:
                ready.append(y)
    return "".join(order) if len(order) == len(after) else ""
```

# Tests
```tests
entry = "recover_alphabet"
examples = [
    ((["wrt", "wrf", "er", "ett", "rftt"],), "wertf", "rules: t before f, w before e, r before t, e before r"),
    ((["zx", "xz", "zz"],), "", "z before x and x before z"),
    ((["ab", "c"],), "abc", "a before c; b may stand anywhere"),
]
edges = [((["cab"],), "single"), ((["abc", "ab"],), "prefix-last"), ((["ab", "abc"],), "prefix-first"), ((["aa", "aa"],), "duplicates"), ((["a", "b", "a"],), "circle"), ((["ab", "ba"],), "first-difference-only")]
def check(args, got, want):
    words = args[0]
    if not want or not got:
        return got == want
    rank = {ch: i for i, ch in enumerate(got)}
    if len(rank) != len(got) or set(got) != set("".join(words)):
        return False
    coded = [[rank[ch] for ch in w] for w in words]
    return all(a <= b for a, b in zip(coded, coded[1:]))
def gen(rng):
    letters = list("abcd")
    rng.shuffle(letters)
    words = ["".join(rng.choice(letters) for _ in range(rng.randint(1, 3))) for _ in range(rng.randint(1, 6))]
    if rng.random() < 0.75:
        words.sort(key=lambda w: [letters.index(ch) for ch in w])
    return (words,)
def big(rng, n):
    letters = list("abcdefghijklmnopqrst")
    rng.shuffle(letters)
    words = ["".join(rng.choice(letters) for _ in range(6)) for _ in range(n)]
    words.sort(key=lambda w: [letters.index(ch) for ch in w])
    return (words,)
sizes = [500, 2000, 8000]
```
