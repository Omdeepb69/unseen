---
id: second-visit
title: Back at the bakery
level: 1
concepts: [dicts-sets, functions]
lookalikes: [grids, sort-keys, recursion]
tier: core
minutes: 12
signature: def first_returner(visitors: list[str]) -> str | None:
tell: "Comes back" asks whether a name was seen before, which is one question to a set per name.
transfer: false
related: [scrambled-labels]
---
# Statement
A bakery gives a free roll to the first customer who comes back. `visitors` lists the names in the order in which people came in. Equal names mean the same person.

Return the name of the first person who comes in for a **second** time. If nobody does, return `None`.

# Constraints
- 0 ≤ len(visitors) ≤ 100,000
- Names are between 1 and 20 characters long

# Hints
1. You stand at the door with a notebook. What do you write down, and what do you check when somebody enters?
2. "First to come back" is about the moment of the second visit. For Ann, Bo, Bo, Ann, who gets the roll?
3. The notebook has to answer "is this name in here?" quickly, however many names it holds.

# Coach
## The list is Ann, Bo, Bo, Ann. What is the answer?
- ( ) Ann, because her first visit was earlier :: The roll is given at the moment somebody returns, and at that moment Bo is standing there.
- (x) Bo, because his second visit comes first :: Go through the visits in time order and stop at the first name you already know.
- ( ) Both :: The answer is a single name.

## What does the notebook need to store?
- (x) Only which names have been seen :: The question for each visitor has a yes or no answer. That is what a set is for.
- ( ) A count for every name :: It works, but the count is never needed. The first time it would become 2, you are done.
- ( ) The position of each visit :: The order is already given by the order in which you read the list.

## With 100,000 different names, what is the cost of keeping them in a list and asking `name in seen_list`?
- (x) Up to about 5,000,000,000 comparisons in total :: The search looks at every stored name: 0, then 1, then 2, up to 99,999. The sum is about n²/2.
- ( ) 100,000 comparisons in total :: That would be one per visitor. A list cannot know where a name would be.
- ( ) The same as for a set :: A set works out the place from the name and does not search.

# Brute
time: O(n²)
space: O(1)
For each visitor, look through all earlier visitors for the same name. The first one with a match is the answer. For the last of 100,000 visitors this means reading nearly the whole list again.

```python
def first_returner(visitors):
    for i in range(len(visitors)):
        for j in range(i):
            if visitors[j] == visitors[i]:
                return visitors[i]
    return None
```

# Optimal
time: O(n)
space: O(n)
Remember the names in a set. For each visitor ask first, then add. The first name that is already there is the answer, and the loop ends at once.

```python
def first_returner(visitors):
    seen = set()
    for name in visitors:
        if name in seen:
            return name
        seen.add(name)
    return None
```

# Correctness
Before each round, `seen` contains exactly the names of the earlier visitors. So the test is true exactly when the current visit is not the person's first. Visits are read in time order, so the first true test belongs to the earliest return. If the test is never true, no name occurs twice and `None` is right.

# Wrong turns
- Adding the name before asking: everybody finds themselves, and the first visitor wins.
- Counting everything first and returning the first name in the list with a count above 1. For Ann, Bo, Bo, Ann this gives Ann.
- Comparing only with the previous visitor. Returns do not have to be directly one after the other.

# Interview
- What if you want the first person who never comes back? => That needs the whole list: count all names, then go through the list again and return the first with count 1.
- What if the person must return within the next k visitors? => Store the position of the latest visit in a dictionary and compare the distance with k.
- What if memory for all names is not available? => Sort the visits by name together with their positions, so equal names become neighbours, and take the smallest second position. It is slower but can work on files.

# Edge cases
- No visitors: `None`.
- One visitor: `None`.
- The same person twice in a row.
- Everybody different: the whole list is read.

# Bug
tag: wrong-order
The name is added before the question is asked. Every visitor is then already in the set, so the very first one wins although nobody has come back.

```python
def first_returner(visitors):
    seen = set()
    for name in visitors:
        seen.add(name)
        if name in seen:
            return name
    return None
```

# Tests
```tests
entry = "first_returner"
examples = [
    ((["Ann", "Bo", "Bo", "Ann"],), "Bo", "Bo returns on the third visit, Ann on the fourth"),
    ((["Ann", "Bo", "Cem"],), None, "nobody comes back"),
]
edges = [(([],), "empty"), ((["Ann"],), "single"), ((["Ann", "Ann"],), "duplicates"), ((["a", "b", "c", "a"],), "last")]
def gen(rng):
    return ([rng.choice("abcdefgh") for _ in range(rng.randint(0, 9))],)
def big(rng, n):
    return (["p%d" % i for i in range(n)],)
sizes = [3000, 9000, 27000]
```
