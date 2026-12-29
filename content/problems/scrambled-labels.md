---
id: scrambled-labels
title: Scrambled spice labels
level: 2
concepts: [dicts-sets, sort-keys]
lookalikes: [sort-patterns, recursion, tries]
tier: interview
minutes: 20
signature: def group_labels(labels: list[str]) -> list[list[str]]:
tell: Two things are "the same" under a rule, so find a form that is identical for all members of a group and use it as a key.
transfer: false
related: [second-visit, podium-ties]
---
# Statement
In a spice shop a toddler has rearranged the magnetic letters on the jar labels. No letter was lost and none moved to another jar, only the order within a label changed. Two labels may name the same spice if one can be turned into the other by reordering its letters.

Group the labels that belong together. Groups appear in the order of their first label, and the labels inside a group keep the order of the input. Equal labels are listed as often as they occur.

# Constraints
- 0 ≤ len(labels) ≤ 20,000
- 1 ≤ len(labels[i]) ≤ 30, small letters only

# Hints
1. How do you decide for two labels, on paper, whether they belong together?
2. Comparing every label with every other one is slow. Could each label be turned into something that is equal for all members of its group?
3. Put the letters of a label into alphabetical order. What do "mace" and "acme" become?
4. Use the ordered letters as a dictionary key and collect the labels under it.

# Coach
## Which of these is equal for "mace" and "acme", but different for "mace" and "maces"?
- ( ) The first letter :: "mace" and "acme" start with different letters although they belong together.
- ( ) The set of letters :: For these labels it would do, but "aab" and "abb" have the same set and are not reorderings of each other.
- (x) The letters in sorted order :: Reordering changes nothing about the sorted form, and labels with the same sorted form are reorderings of each other.

## Why must the key be a string or a tuple and not the list that `sorted` returns?
- (x) Dictionary keys must not be able to change :: `sorted("mace")` is a list, and Python answers with "unhashable type". `"".join(...)` or `tuple(...)` repairs it.
- ( ) Lists are too slow to compare :: Speed is not the reason. Python refuses them outright.
- ( ) A list would lose repeated letters :: A list keeps them. A set would lose them.

## What is the bottleneck of comparing all pairs of labels?
- ( ) Sorting the letters of a label :: A label has at most 30 letters, so this is a small, fixed cost.
- ( ) Storing the groups :: Every label is stored exactly once in any version.
- (x) The number of pairs :: 20,000 labels make about 200,000,000 pairs. With a key, each label is handled once.

# Brute
time: O(n² · k) for n labels of length k
space: O(n · k)
Keep the groups found so far. Compare every new label with the first label of every group by sorting the letters of both. If all labels are different, there are as many groups as labels.

```python
def group_labels(labels):
    groups = []
    for label in labels:
        for group in groups:
            if sorted(group[0]) == sorted(label):
                group.append(label)
                break
        else:
            groups.append([label])
    return groups
```

# Optimal
time: O(n · k log k) for n labels of length k
space: O(n · k)
Compute the sorted letters once per label and use them as the key. The dictionary leads straight to the right group. Since Python dictionaries remember the order in which keys were added, the groups come out in the order of their first labels.

```python
from collections import defaultdict

def group_labels(labels):
    groups = defaultdict(list)
    for label in labels:
        key = "".join(sorted(label))
        groups[key].append(label)
    return list(groups.values())
```

# Idiomatic
time: O(n · k)
space: O(n · k)
Count the 26 letters instead of sorting them. The tuple of counts is a key too. For labels of up to 30 letters this is not faster in Python. It pays off for very long words.

```python
def group_labels(labels):
    groups = {}
    for label in labels:
        counts = [0] * 26
        for ch in label:
            counts[ord(ch) - ord("a")] += 1
        groups.setdefault(tuple(counts), []).append(label)
    return list(groups.values())
```

# Correctness
Two labels are reorderings of each other exactly when every letter occurs equally often in both. Sorting writes the letters in one fixed order, so equal counts give equal sorted forms, and equal sorted forms have equal counts. So two labels share a key if and only if they belong together. Each label is added to exactly one group. A key is created when the first label of its group arrives, which gives the required order.

# Wrong turns
- A set of letters as the key: "aab" and "abb" end up together.
- Adding up letter numbers: "ad" and "bc" have the same sum.
- `itertools.groupby` on the unsorted list. It groups only direct neighbours.

# Interview
- What if the labels may contain any character of any language? => The sorted form still works. The array of 26 counters does not, but a sorted tuple of the items of a Counter does.
- How would you return only the largest group? => Keep the dictionary and take `max(groups.values(), key=len)`. On ties, it returns the group whose key was added first.
- What if the labels do not fit into memory? => Write pairs of key and label to files, chosen by a hash of the key. All members of a group land in the same file, and each file is small enough to process.

# Edge cases
- No labels: an empty list.
- All labels belong together, or none do.
- The same label twice: both copies are listed.
- Labels of different length can never match.

# Bug
tag: wrong-key
The key is the set of letters. It ignores how often a letter occurs, so "aab" and "abb" land in one group. A good key keeps everything that matters and nothing else.

```python
def group_labels(labels):
    groups = {}
    for label in labels:
        key = frozenset(label)
        if key not in groups:
            groups[key] = []
        groups[key].append(label)
    return list(groups.values())
```

# Tests
```tests
entry = "group_labels"
examples = [
    ((["mace", "dill", "acme", "came"],), [["mace", "acme", "came"], ["dill"]], "three orders of a, c, e, m"),
    ((["aab", "abb", "aba"],), [["aab", "aba"], ["abb"]], "the number of each letter matters"),
]
edges = [(([],), "empty"), ((["a"],), "single"), ((["ab", "ab"],), "duplicates"), ((["ad", "bc"],), "same-sum"), ((["a", "aa", "aaa"],), "lengths")]
def gen(rng):
    return (["".join(rng.choice("abc") for _ in range(rng.randint(1, 4))) for _ in range(rng.randint(0, 8))],)
def big(rng, n):
    return (["".join(rng.choice("abcdefghijklmnopqrstuvwxyz") for _ in range(12)) for _ in range(n)],)
sizes = [600, 1800, 5400]
```
