---
id: consistent-witnesses
title: Consistent witnesses
level: 3
concepts: [components, union-find]
lookalikes: [bipartite, backtracking, sort-patterns]
tier: interview
minutes: 25
signature: def consistent(n: int, notes: list[str]) -> bool:
tell: "Same as" passes on from one to the next, so equal things form groups, and "different" is a check between groups.
transfer: true
related: [quarrel-too-many, tidy-the-label]
---
# Statement
A detective numbers n parked cars 0 to n − 1 and collects notes from witnesses. Each note is a text of one of two forms:

- `"3 same 5"`: cars 3 and 5 had the same colour
- `"5 differs 7"`: cars 5 and 7 had different colours

Cars come in any number of colours. Return `True` if all notes can be true at once, and `False` if they contradict each other.

# Constraints
- 1 ≤ n ≤ 50,000
- 0 ≤ len(notes) ≤ 50,000
- The numbers in a note lie between 0 and n − 1 and may be equal

# Hints
1. If 1 is the same as 2 and 2 the same as 3, what do you know about 1 and 3?
2. Can a contradiction arise from "same" notes only? And from "differs" notes only, between different cars?
3. Use all "same" notes first, in whatever order they came. They divide the cars into groups. What do the "differs" notes require of these groups?
4. A "differs" note is violated exactly when both cars are in the same group. If none is, give each group its own colour.

# Coach
## Is this the question of two colours, where "differs" switches sides?
- ( ) Yes, treat "differs" as an edge that switches the colour :: That needs exactly two colours. Three cars that all differ would then count as a contradiction.
- (x) No, there can be any number of colours :: "1 differs 2" and "2 differs 3" say nothing about 1 and 3.
- ( ) Yes, if the "same" notes are removed first :: The number of colours is still not limited to two.

## Does "differs" pass on from one car to the next?
- (x) No, only "same" does :: From 1 ≠ 2 and 2 ≠ 3 nothing follows for 1 and 3. So only equality builds groups.
- ( ) Yes, in the same way as "same" :: 1 ≠ 2 and 2 ≠ 1 would then give 1 ≠ 1.
- ( ) Only for an even number of steps :: That is the rule for two colours.

## Why are all "same" notes processed before the first "differs" note?
- ( ) "same" notes are more reliable :: All notes have equal weight here.
- ( ) Otherwise union find gets slower :: The speed is not affected.
- (x) A later "same" can join checked cars :: At the time of the check they were in different groups. The contradiction would go unnoticed.

# Brute
time: O(nⁿ × q) for q notes
space: O(n)
Try every way of giving each car one of n colours, and check all notes. More than n colours are never needed.

```python
from itertools import product

def consistent(n, notes):
    facts = []
    for note in notes:
        a, word, b = note.split()
        facts.append((int(a), word == "same", int(b)))
    return any(all((colour[a] == colour[b]) == same
                   for a, same, b in facts)
               for colour in product(range(n), repeat=n))
```

# Optimal
time: O(n + q), nearly
space: O(n)
Union find in two passes. The first one merges the cars of all "same" notes. The second checks that no "differs" note joins two cars of one group.

```python
def consistent(n, notes):
    parent = list(range(n))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    different = []
    for note in notes:
        a, word, b = note.split()
        if word == "same":
            parent[find(int(a))] = find(int(b))
        else:
            different.append((int(a), int(b)))
    return all(find(a) != find(b) for a, b in different)
```

# Idiomatic
time: O(n + q)
space: O(n + q)
The groups are connected components, so a walk finds them too. `group` gets a number for every car. All notes are known from the start, so union find has no advantage here.

```python
def consistent(n, notes):
    facts = [note.split() for note in notes]
    same = [[] for _ in range(n)]
    for a, word, b in facts:
        if word == "same":
            same[int(a)].append(int(b))
            same[int(b)].append(int(a))
    group = [None] * n
    for start in range(n):
        if group[start] is None:
            group[start] = start
            stack = [start]
            while stack:
                for w in same[stack.pop()]:
                    if group[w] is None:
                        group[w] = start
                        stack.append(w)
    return all(group[int(a)] != group[int(b)]
               for a, word, b in facts if word == "differs")
```

# Correctness
**If the method says no**, there is a note "a differs b" with both cars in one group. A chain of "same" notes leads from a to b, so both must have the same colour. The notes contradict each other.

**If it says yes**, give each group its own colour. Every "same" note is satisfied, since its cars are in one group. Every "differs" note is satisfied, since its cars are in different groups and different groups have different colours. So a colouring exists, and the notes are consistent.

# Wrong turns
- Checking the notes in the order in which they arrive. `"0 differs 1"` followed by `"0 same 1"` would pass.
- Colouring with two colours. `"0 differs 1"`, `"1 differs 2"`, `"0 differs 2"` is consistent with three colours.
- Keeping only direct pairs in a set. `"0 same 1"`, `"1 same 2"`, `"0 differs 2"` is a contradiction over a detour.

# Interview
- What if cars exist in two colours only? => Then "differs" switches the side, and every note becomes an edge with 0 or 1 switches. Walk and compare, or use union find with two entries per car.
- What if you need the first note that causes a contradiction? => Go through the notes in order. Keep for each group the set of groups it differs from, and merge the smaller set into the larger one.
- What if there are at most 3 colours? => Then it is the three-colour problem on the groups, for which no fast method is known.

# Edge cases
- No notes: consistent.
- `"4 differs 4"`: a contradiction in itself.
- `"4 same 4"`: always true.
- A "differs" note before the "same" note that contradicts it.

# Bug
tag: wrong-order
Every note is processed at once, in the order given. If a "differs" note comes before the "same" notes that join its cars, the two are still in separate groups at the time of the check. The contradiction is missed.

```python
def consistent(n, notes):
    parent = list(range(n))

    def find(v):
        while parent[v] != v:
            v = parent[v]
        return v

    for note in notes:
        a, word, b = note.split()
        a, b = find(int(a)), find(int(b))
        if word == "same":
            parent[a] = b
        elif a == b:
            return False
    return True
```

# Tests
```tests
entry = "consistent"
examples = [
    ((4, ["0 same 1", "2 differs 0", "1 same 3"]), True, "0, 1, 3 red and 2 blue"),
    ((3, ["0 differs 2", "0 same 1", "1 same 2"]), False, "0, 1 and 2 must be equal"),
    ((3, ["0 differs 1", "1 differs 2", "0 differs 2"]), True, "three different colours"),
]
edges = [((1, []), "empty"), ((1, ["0 differs 0"]), "self-contradiction"), ((2, ["0 same 0", "0 differs 1"]), "self-same"), ((2, ["0 differs 1", "1 same 0"]), "late-same"), ((5, ["0 same 1", "2 same 3", "1 same 2", "4 differs 3", "0 differs 4"]), "groups-merge")]
def gen(rng):
    n = rng.randint(1, 4)
    return (n, ["%d %s %d" % (rng.randrange(n), rng.choice(["same", "differs"]), rng.randrange(n)) for _ in range(rng.randint(0, 6))])
def big(rng, n):
    colour = [rng.randrange(n // 3) for _ in range(n)]
    notes = []
    for _ in range(2 * n):
        a, b = rng.randrange(n), rng.randrange(n)
        notes.append("%d %s %d" % (a, "same" if colour[a] == colour[b] else "differs", b))
    return (n, notes)
sizes = [12, 3000, 15000]
```
