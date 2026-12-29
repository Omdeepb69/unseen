---
id: quarrel-too-many
title: One quarrel too many
level: 4
concepts: [bipartite, search-answer, union-find]
lookalikes: [greedy, topological, backtracking]
tier: interview
minutes: 35
signature: def breaking_quarrel(n: int, quarrels: list[list[int]]) -> int:
tell: Exactly two groups and pairs that must be separated: two-colouring, and once it fails it stays failed.
transfer: false
related: [consistent-witnesses, volunteer-shifts]
---
# Statement
A wedding party has n guests, numbered 0 to n − 1, and two long tables. Guests who have quarrelled must not sit at the same table. Quarrels are reported one after another: `quarrels[i] = [a, b]` means that a and b have fallen out.

Return the index of the first quarrel after which the guests can no longer be split between the two tables. If the split is possible to the very end, return `-1`.

# Constraints
- 2 ≤ n ≤ 20,000
- 0 ≤ len(quarrels) ≤ 40,000
- a ≠ b, and the same quarrel may be reported more than once

# Hints
1. Forget the order for a moment. How do you decide for a fixed set of quarrels whether two tables are enough?
2. Put one guest at the left table. What follows for everyone they have quarrelled with, and for *their* opponents?
3. Suppose the split is impossible after quarrel 10. Can it become possible again after quarrel 11?
4. It cannot. So "impossible after the first k quarrels" is first false and then true, which you can search by halving. Each check is one walk that gives alternating sides.

# Coach
## Guest 0 sits at the left table. How many choices remain within his group of connected quarrels?
- (x) None, everything else is forced :: Opponents go right, their opponents left, and so on. That is why no trial and error is needed.
- ( ) Two per guest :: That would be right if guests were independent. A quarrel links their places.
- ( ) One choice for each quarrel :: A quarrel removes a choice, it does not add one.

## Which arrangement of quarrels makes two tables impossible?
- ( ) A guest with many opponents :: All of them can sit together at the other table.
- ( ) Any circle of quarrels :: A circle of four works: sit alternately.
- (x) A circle with an odd number of guests :: Going round, the sides alternate, and an odd number of changes ends on the wrong side.

## Checking after every quarrel costs O(q × (n + q)). What makes fewer checks possible?
- ( ) The quarrels can be sorted by guest :: Their order is part of the question.
- (x) More quarrels never repair a split :: If the first k quarrels are too many, so are the first k + 1. Such a one-way property allows binary search.
- ( ) Most quarrels do not matter :: That may be true, but it does not tell you which ones.

# Brute
time: O(q × (n + q)) for q quarrels
space: O(n + q)
After every quarrel, build the graph again and colour it from the beginning. Report the first quarrel for which the colouring fails.

```python
def breaking_quarrel(n, quarrels):
    graph = [[] for _ in range(n)]

    def possible():
        side = [-1] * n
        for s in range(n):
            if side[s] != -1:
                continue
            side[s] = 0
            stack = [s]
            while stack:
                v = stack.pop()
                for w in graph[v]:
                    if side[w] == -1:
                        side[w] = 1 - side[v]
                        stack.append(w)
                    elif side[w] == side[v]:
                        return False
        return True

    for i, (a, b) in enumerate(quarrels):
        graph[a].append(b)
        graph[b].append(a)
        if not possible():
            return i
    return -1
```

# Optimal
time: O((n + q) log q)
space: O(n + q)
Binary search over the number of quarrels. `possible(k)` colours the graph of the first k quarrels. If k works, all smaller numbers work. So search for the first k that fails. The breaking quarrel then has the index k − 1.

```python
def breaking_quarrel(n, quarrels):
    def possible(k):
        graph = [[] for _ in range(n)]
        for a, b in quarrels[:k]:
            graph[a].append(b)
            graph[b].append(a)
        side = [-1] * n
        for s in range(n):
            if side[s] != -1:
                continue
            side[s] = 0
            stack = [s]
            while stack:
                v = stack.pop()
                for w in graph[v]:
                    if side[w] == -1:
                        side[w] = 1 - side[v]
                        stack.append(w)
                    elif side[w] == side[v]:
                        return False
        return True

    if possible(len(quarrels)):
        return -1
    lo, hi = 0, len(quarrels)        # lo works, hi fails
    while hi - lo > 1:
        mid = (lo + hi) // 2
        if possible(mid):
            lo = mid
        else:
            hi = mid
    return hi - 1
```

# Idiomatic
time: O(n + q), nearly
space: O(n)
Union find with two entries per guest: `v` stands for "v sits left" and `v + n` for "v sits right". A quarrel says: a left means b right, and a right means b left. So merge `a` with `b + n`, and `a + n` with `b`. If a and b are already in one group, both must sit at the same table, and the new quarrel breaks the split.

```python
def breaking_quarrel(n, quarrels):
    parent = list(range(2 * n))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    for i, (a, b) in enumerate(quarrels):
        if find(a) == find(b):
            return i
        parent[find(a)] = find(b + n)
        parent[find(a + n)] = find(b)
    return -1
```

# Correctness
**The check.** In each connected group, the place of the first guest decides all others, and swapping the tables gives the only other arrangement. If two opponents get the same side, this remains so in the swapped arrangement, so no arrangement exists. If no clash occurs, the sides form a valid split.

**The search.** An arrangement for the first k + 1 quarrels is also one for the first k. So possibility can only change from true to false, and only once. The loop keeps the invariant that `lo` quarrels are possible and `hi` are not. When they are neighbours, quarrel number `hi`, with index `hi − 1`, is the one that broke the split.

# Wrong turns
- Seating the guests in the order of the quarrels: "a left, b right if both are still free". With the quarrels 0-1, 2-3, 1-3 the guests 1 and 3 would both be on the right, although a split exists.
- Reporting the first quarrel that closes a circle. A circle of even length does no harm.
- Colouring only the group of guest 0.

# Interview
- What if there are three tables? => Then placements are no longer forced, and no fast method is known in general.
- Name the guests that make it impossible. => Store who placed whom. The two routes back from the clashing pair to their common ancestor, plus the quarrel itself, form an odd circle.
- What if quarrels can be settled again? => The property is no longer one-way, so binary search does not apply. With all changes known in advance, use union find with undo over a segment tree of time.

# Edge cases
- No quarrels: -1.
- The same quarrel reported twice: harmless.
- Three guests who all quarrel: the third quarrel breaks the split.
- Several groups, with the clash not in the group of guest 0.

# Bug
tag: overcounting
Ordinary union find reports every quarrel that closes a circle. A circle of four guests is reported although they can sit alternately. The groups have to remember on which side a guest sits.

```python
def breaking_quarrel(n, quarrels):
    parent = list(range(n))

    def find(v):
        while parent[v] != v:
            parent[v] = parent[parent[v]]
            v = parent[v]
        return v

    for i, (a, b) in enumerate(quarrels):
        if find(a) == find(b):
            return i
        parent[find(a)] = find(b)
    return -1
```

# Tests
```tests
entry = "breaking_quarrel"
examples = [
    ((4, [[0, 1], [1, 2], [2, 0], [2, 3]]), 2, "0, 1 and 2 all avoid each other"),
    ((4, [[0, 1], [1, 2], [2, 3], [3, 0]]), -1, "0 and 2 left, 1 and 3 right"),
    ((5, [[0, 1], [2, 3], [3, 4], [1, 0], [4, 2]]), 4, "the clash is in the second group"),
]
edges = [((2, []), "no-quarrels"), ((2, [[0, 1], [1, 0], [0, 1]]), "duplicates"), ((5, [[0, 1], [1, 2], [2, 3], [3, 4], [4, 0]]), "odd-circle"), ((4, [[0, 1], [2, 3], [1, 3]]), "groups-merge"), ((6, [[0, 1], [0, 2], [0, 3], [0, 4], [0, 5], [5, 4], [1, 2]]), "star")]
def gen(rng):
    n = rng.randint(2, 7)
    return (n, [rng.sample(range(n), 2) for _ in range(rng.randint(0, 9))])
def big(rng, n):
    return (n, [[v, v + 1] for v in range(n - 1)] + [[0, n - 1 - (n % 2)]] )
sizes = [600, 1800, 5000]
```
