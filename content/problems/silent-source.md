---
id: silent-source
title: The silent source
level: 2
concepts: [graph-basics]
lookalikes: [sort-keys, linked-lists, bst]
tier: interview
minutes: 20
signature: def silent_source(n: int, tells: list[tuple[int, int]]) -> int:
tell: Each statement links two people in one direction. The question is only how many links arrive and leave.
related: [locked-rooms]
---
# Statement
In a newsroom with `n` people, numbered from 0 to n − 1, rumours come from one person. An entry `(a, b)` in `tells` means: person `a` admits to having heard something from person `b`.

The **silent source** is somebody whom all the others have heard from, and who has heard from nobody. Return their number, or −1 if there is no such person.

No pair occurs twice, and nobody names themselves.

# Constraints
- 1 ≤ n ≤ 100,000
- 0 ≤ len(tells) ≤ 200,000
- 0 ≤ a, b < n and a ≠ b

# Hints
1. Draw the people as points and every entry as an arrow. What does the drawing look like around the person you are looking for?
2. How many arrows have to arrive there? How many may leave?
3. Do you need to know who the neighbours are, or is it enough to count?

# Coach
## What does an entry `(a, b)` mean in the drawing?
- (x) An arrow from a to b :: It has a direction: a has heard from b, which says nothing about the other way round.
- ( ) A line between a and b :: Then the source could no longer be told apart from the listeners.
- ( ) An arrow from a to every friend of b :: The entry is about two people only.

## How many arrows arrive at the source, and how many leave it?
- ( ) n arrive, 0 leave :: Nobody names themselves, so there are only n − 1 others.
- (x) n − 1 arrive, 0 leave :: Both conditions are needed. Together they say precisely what the statement says.
- ( ) At least one arrives, 0 leave :: "All the others" is stronger than "somebody".

## Can there be two silent sources?
- (x) No :: Each would have to have heard from the other. But then neither is silent.
- ( ) Yes, then the smaller number is returned :: Try to draw it with two people.
- ( ) Yes, if n is large enough :: Size does not matter. The contradiction arises between just the two of them.

# Brute
time: O(n · m)
space: O(1)
For each person, go through all m entries and count those that arrive and leave. The same list is read n times.

```python
def silent_source(n, tells):
    for person in range(n):
        heard_from = 0
        silent = True
        for a, b in tells:
            if b == person:
                heard_from += 1
            if a == person:
                silent = False
        if silent and heard_from == n - 1:
            return person
    return -1
```

# Optimal
time: O(n + m)
space: O(n)
One pass over the entries is enough to count for everybody at once: how many arrows arrive (in-degree) and how many leave (out-degree). A second pass looks for the one with n − 1 and 0.

```python
def silent_source(n, tells):
    arriving = [0] * n
    leaving = [0] * n
    for a, b in tells:
        leaving[a] += 1
        arriving[b] += 1
    for person in range(n):
        if arriving[person] == n - 1 and leaving[person] == 0:
            return person
    return -1
```

# Idiomatic
time: O(n + m)
space: O(n)
One number per person will do: +1 for each arrow that arrives, −1 for each that leaves. Only n − 1 arrivals with no departure can reach n − 1, because no more than n − 1 arrows can arrive.

```python
def silent_source(n, tells):
    score = [0] * n
    for a, b in tells:
        score[a] -= 1
        score[b] += 1
    return next((p for p, s in enumerate(score) if s == n - 1), -1)
```

# Correctness
No pair occurs twice, so the number of arrows that arrive at a person equals the number of *different* people who heard from them. n − 1 of them means everybody else. No arrow that leaves means that the person has heard from nobody. These are exactly the two conditions of the statement, and at most one person can meet both.

# Wrong turns
- Checking only that no arrow leaves. Somebody who takes no part in anything also has none.
- Checking only for n − 1 arrivals. The person may have heard something themselves.
- Reading the direction the wrong way round. Say one entry aloud before you start counting.

# Interview
- Suppose you may only ask "has a heard from b?", and each question costs something. How many do you need? => n − 1 questions leave one candidate: if a has heard from b, a is out, otherwise b is. Checking the candidate takes at most 2(n − 1) more.
- When would you store the neighbours as well? => As soon as you have to walk along the arrows, for example to find out who can be reached. For counting, the degrees are enough.

# Edge cases
- One person and no entries: they are the source, because there is nobody else.
- Two people who have heard from each other.
- No entries, but several people.

# Bug
tag: missing-check
Only the arriving arrows are counted. If the person everybody has heard from has also heard something, they are not silent, but are returned all the same.

```python
def silent_source(n, tells):
    arriving = [0] * n
    for a, b in tells:
        arriving[b] += 1
    for person in range(n):
        if arriving[person] == n - 1:
            return person
    return -1
```

# Tests
```tests
entry = "silent_source"
examples = [
    ((3, [(0, 2), (1, 2)]), 2, "0 and 1 have heard from 2, and 2 from nobody"),
    ((3, [(0, 2), (1, 2), (2, 0)]), -1, "2 has heard from 0"),
]
edges = [((1, []), "single"), ((2, []), "empty"), ((2, [(0, 1), (1, 0)]), "both ways"), ((4, [(0, 1), (2, 1)]), "one missing")]
def gen(rng):
    n = rng.randint(1, 5)
    s = rng.randrange(n)
    pairs = {(a, s) for a in range(n) if a != s and rng.random() < 0.95}
    for _ in range(rng.randint(0, 4)):
        a, b = rng.randrange(n), rng.randrange(n)
        if a != b and (a != s or rng.random() < 0.25):
            pairs.add((a, b))
    return (n, sorted(pairs))
def big(rng, n):
    return (n, [(a, n - 1) for a in range(n - 1)])
sizes = [1000, 3000, 9000]
```
