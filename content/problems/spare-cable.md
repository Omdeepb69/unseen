---
id: spare-cable
title: The cable nobody needed
level: 3
concepts: [union-find]
lookalikes: [intervals, topological, frequency]
tier: interview
minutes: 25
signature: def first_spare(n: int, cables: list[tuple[int, int]]) -> int:
tell: Connections are added one after another, and before each one you ask whether its ends are already connected.
transfer: false
related: [loyalty-cards]
---
# Statement
`n` huts, numbered 0 to n − 1, are to be connected to each other. The crew lays cables in a fixed order. `cables[i] = (a, b)` connects the huts `a` and `b`. Electricity flows through a cable in both directions and through any number of huts.

A cable is **spare** if its two huts were already connected at the moment it was laid, possibly by way of other huts.

Return the index of the first spare cable, or −1 if there is none.

# Constraints
- 1 ≤ n ≤ 100,000
- 0 ≤ len(cables) ≤ 100,000
- 0 ≤ a, b < n
- A cable may start and end at the same hut

# Hints
1. What must you know about two huts to decide whether a cable between them is spare? Does the route matter?
2. Searching for a route before every cable works. How much of the network do you walk through again and again?
3. The huts form groups, and a cable that is not spare joins two groups. Which structure merges groups and compares them quickly?
4. Find the representatives of both huts. If they are the same, you have the answer. If not, merge the groups.

# Coach
## Which question do you ask before each cable?
- ( ) Is there already a direct cable between these two huts? :: That misses connections over several huts. After (0, 1) and (1, 2), the cable (0, 2) is spare, though it is the first between 0 and 2.
- (x) Do both huts belong to the same group? :: The route is irrelevant. Only membership counts.
- ( ) Has each of the huts been connected to anything before? :: Both can be, but in two different groups. Then the cable is needed.

## A search through the network before each cable costs O(n). What is the total for 100,000 cables?
- ( ) About 200,000 steps, one search in total :: One search does not suffice, because the network changes after every cable.
- ( ) About 1,700,000 steps :: That would be n log n. Each search can walk through the entire network laid so far.
- (x) Up to about 5,000,000,000 steps :: Searches over 1, 2, 3, ... huts add up to n² / 2. In Python that takes many minutes.

## The groups of `a` and `b` are different. How do you merge them?
- (x) Let one representative point to the other :: All members of both groups then lead to the same representative.
- ( ) Let `a` point to `b` :: That tears `a` out of its old group. Its former neighbours lose the connection.
- ( ) Rewrite the group number of all members of one group :: This is correct, but may cost O(n) per cable.

# Brute
time: O(m · (n + m))
space: O(n + m)
Keep the network as neighbour lists. Before each cable, start at one hut, walk through everything that can be reached, and see whether the other hut is among it. Each search rediscovers the same groups.

```python
def first_spare(n, cables):
    near = [[] for _ in range(n)]
    for i, (a, b) in enumerate(cables):
        seen, stack = {a}, [a]
        while stack:
            hut = stack.pop()
            if hut == b:
                return i
            for other in near[hut]:
                if other not in seen:
                    seen.add(other)
                    stack.append(other)
        near[a].append(b)
        near[b].append(a)
    return -1
```

# Optimal
time: O(n + m · α(n)), where α(n) is below 5 in practice
space: O(n)
Use union find. Each hut points towards the representative of its group. If both ends of a cable lead to the same one, the cable is spare. Otherwise hang the smaller group under the larger one. Path halving shortens the ways during each search.

```python
def first_spare(n, cables):
    parent, size = list(range(n)), [1] * n

    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    for i, (a, b) in enumerate(cables):
        a, b = find(a), find(b)
        if a == b:
            return i
        if size[a] > size[b]:
            a, b = b, a
        parent[a] = b                # smaller under larger
        size[b] += size[a]
    return -1
```

# Idiomatic
time: O(m · log n), averaged over all cables
space: O(huts used)
A dictionary as parent table creates huts when they first appear. That suits huts with names instead of numbers. Path halving alone keeps it quick, so the sizes are left out.

```python
def first_spare(n, cables):
    parent = {}

    def find(x):
        parent.setdefault(x, x)
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x

    for i, (a, b) in enumerate(cables):
        a, b = find(a), find(b)
        if a == b:
            return i
        parent[a] = b
    return -1
```

# Correctness
**Invariant.** Before cable `i` is examined, two huts have the same representative exactly when the cables 0 to i − 1 connect them.

At the start no cable exists, and every hut represents itself. If the ends of cable `i` have different representatives, they are not connected yet, so the cable is not spare. It joins precisely their two groups, and linking the representatives does the same in the structure. If the representatives are equal, the huts were connected before, so the cable is spare. All earlier cables have been examined and were not, so it is the first.

# Wrong turns
- Counting cables: with n huts, the n-th cable must be spare. True, but the first spare one can come much earlier.
- Remembering which huts have been seen, and reporting a cable whose two huts are both known. After (0, 1) and (2, 3), both huts of the cable (1, 2) are known, yet it joins two groups.
- Comparing `parent[a]` and `parent[b]` instead of the representatives. Two members of one group can have different direct parents.

# Interview
- Can you report how many groups remain? => Start at n and subtract 1 for each cable that merges two groups.
- What if cables can also be cut? => Union find cannot undo a merge. If all events are known, process them backwards, so that cuts become new cables.
- Each cable has a price, and you may leave some out. Which ones do you keep? => Sort by price and keep every cable that is not spare in this order. That gives the cheapest full network, see [[mst]].

# Edge cases
- No cables: −1.
- A cable from a hut to itself: spare at once.
- The same cable twice: the second one is spare.
- The network is still in several groups at the end.

# Bug
tag: wrong-init
The direct parents are compared instead of the representatives. As long as groups have two members this works. In a longer chain, connected huts have different direct parents, and the spare cable is missed.

```python
def first_spare(n, cables):
    parent = list(range(n))

    def find(x):
        while parent[x] != x:
            x = parent[x]
        return x

    for i, (a, b) in enumerate(cables):
        if parent[a] == parent[b]:
            return i
        parent[find(a)] = find(b)
    return -1
```

# Tests
```tests
entry = "first_spare"
examples = [
    ((4, [(0, 1), (1, 2), (0, 2), (2, 3)]), 2, "0 and 2 are already connected by way of 1"),
    ((4, [(0, 1), (2, 3), (1, 2)]), -1, "every cable joins two groups"),
    ((3, [(0, 1), (1, 0)]), 1, "the same two huts again"),
]
edges = [((1, []), "no-cables"), ((2, [(1, 1)]), "self-loop"), ((5, [(0, 1), (1, 2), (2, 3), (3, 4), (4, 0)]), "ring-closes-last"), ((6, [(0, 1), (2, 3), (4, 5), (1, 3), (0, 2)]), "merged-groups"), ((3, [(0, 1)]), "unconnected-hut")]
def gen(rng):
    n = rng.randint(1, 7)
    return (n, [(rng.randrange(n), rng.randrange(n)) for _ in range(rng.randint(0, 6))])
def big(rng, n):
    order = list(range(n))
    rng.shuffle(order)
    return (n, [(order[i], order[i + 1]) for i in range(n - 1)])
sizes = [500, 2000, 8000]
```
