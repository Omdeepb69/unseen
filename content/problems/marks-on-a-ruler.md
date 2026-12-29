---
id: marks-on-a-ruler
title: Marks on a ruler
level: 5
concepts: [bellman-ford, graph-modelling]
lookalikes: [topological, intervals, search-answer]
tier: contest
minutes: 50
signature: def place_marks(n: int, rules: list[list[int]]) -> list[int]:
tell: Conditions of the form "b is at most c beyond a" look like the condition that shortest distances always satisfy.
transfer: true
related: [break-even-loop, siren-relay]
---
# Statement
An engraver has to put n marks, numbered 0 to n − 1, on a long ruler. The ruler extends in both directions, and several marks may share a position. A rule `[a, b, c]` demands

position[b] − position[a] ≤ c

`c` may be negative. `[2, 5, -3]` says that mark 5 must stand at least 3 to the left of mark 2.

Return a list of whole-number positions that obeys all rules. Any such list is accepted. If there is none, return an empty list.

# Constraints
- 1 ≤ n ≤ 500
- 0 ≤ len(rules) ≤ 2,000
- −10,000 ≤ c ≤ 10,000

# Hints
1. Write a rule as position[b] ≤ position[a] + c. Where have you seen a formula like this?
2. In a graph with an edge from a to b of cost c, the shortest distances satisfy dist[b] ≤ dist[a] + c for every edge. What does that give you?
3. So the shortest distances themselves are a solution. From which start do you compute them, if not every mark can be reached from every other?
4. Start all marks at 0, as if an extra start led to each of them for free. Costs may be negative, so use Bellman-Ford. What does a negative cycle say about the rules?

# Coach
## The rules are x₁ − x₀ ≤ 2, x₂ − x₁ ≤ −5 and x₀ − x₂ ≤ 1. Can they be satisfied?
- ( ) Yes, for example with 0, 2, −3 :: Then x₀ − x₂ = 3, which breaks the third rule.
- (x) No, their sum says 0 ≤ −2 :: Adding up the left sides cancels every position. A circle of rules with a negative total contradicts itself.
- ( ) Yes, if the marks are moved far enough apart :: Moving all of them changes no difference. The contradiction remains.

## Why is a topological order not enough here?
- ( ) The rules have no direction :: They do: a and b play different roles.
- ( ) Topological orders exist only for trees :: They exist for all graphs without directed cycles.
- (x) Rules may form circles that can be satisfied :: x₁ − x₀ ≤ 4 and x₀ − x₁ ≤ −2 say that the distance lies between 2 and 4. That is a circle, and it is fine.

## Why do all values start at 0 and not at infinity?
- (x) So that every mark gets a finite position :: It acts like an extra vertex with an edge of cost 0 to each mark. No mark depends on being reachable from mark 0.
- ( ) Because infinity cannot be compared in Python :: `float("inf")` can be compared and added to.
- ( ) Because positions may not be positive :: They may. The solution found here has no positive values, but it can be shifted as you like.

# Brute
time: O((n × C)ⁿ) with C the largest |c|
space: O(n)
If there is a solution at all, there is one between 0 and n × C: larger gaps can be closed without breaking a rule. So try all combinations of these positions.

```python
from itertools import product

def place_marks(n, rules):
    reach = n * max((abs(c) for _, _, c in rules), default=0)
    for spots in product(range(reach + 1), repeat=n):
        if all(spots[b] - spots[a] <= c for a, b, c in rules):
            return list(spots)
    return []
```

# Optimal
time: O(n × m) for m rules
space: O(n)
Each rule is an edge from a to b with cost c. Bellman-Ford starts with 0 everywhere and lowers a position whenever a rule is broken. If a whole round lowers nothing, all rules are satisfied. If round n + 1 still lowers something, there is a negative cycle, and the rules contradict each other.

```python
def place_marks(n, rules):
    position = [0] * n
    for _ in range(n + 1):
        changed = False
        for a, b, c in rules:
            if position[a] + c < position[b]:
                position[b] = position[a] + c
                changed = True
        if not changed:
            return position
    return []
```

# Idiomatic
time: O(n × m) in the worst case, usually far less
space: O(n + m)
Instead of all rules, check only those that start at a mark that has moved. A queue holds these marks. If the shortest way to a mark has n or more edges, it contains a cycle, which must be negative.

```python
from collections import deque

def place_marks(n, rules):
    graph = [[] for _ in range(n)]
    for a, b, c in rules:
        graph[a].append((b, c))
    position = [0] * n
    edges = [0] * n                  # length of the way to v
    queue = deque(range(n))
    waiting = [True] * n
    while queue:
        a = queue.popleft()
        waiting[a] = False
        for b, c in graph[a]:
            if position[a] + c < position[b]:
                position[b] = position[a] + c
                edges[b] = edges[a] + 1
                if edges[b] >= n:
                    return []
                if not waiting[b]:
                    waiting[b] = True
                    queue.append(b)
    return position
```

# Correctness
**A returned list is a solution.** The last round looked at every rule and lowered nothing. So position[b] ≤ position[a] + c holds for each of them.

**An empty list is right.** Think of an extra start with edges of cost 0 to all marks. If there were no negative cycle, some shortest route to each mark would have no repeated vertex. It would use one edge from the start and at most n − 1 rules, so n − 1 rounds would settle everything and the next round would lower nothing. So continued lowering proves a negative cycle. Adding up the rules on it cancels all positions, and 0 ≤ (negative number) remains. No list can satisfy these rules.

# Wrong turns
- Treating a negative `c` as a sorting rule and ignoring its size. Then the distances are wrong.
- Computing distances from mark 0 only. Marks that cannot be reached from it would keep the position infinity.
- Swapping a and b. The result satisfies the mirrored rules.

# Interview
- What if a rule demands an exact distance? => Use two rules: at most c, and at least c, written as x_a − x_b ≤ −c.
- What if you want the marks as close together as possible? => The shortest distances from the extra start give the largest possible positions that are all at most 0. For the smallest total length, more is needed, for example a flow with costs.
- What if all c are 0 or positive? => Then all marks at position 0 satisfy everything.

# Edge cases
- No rules: all marks at 0.
- A rule from a mark to itself with a negative `c`: impossible.
- Two rules that fix a distance exactly.
- Groups of marks without rules between them.

# Bug
tag: wrong-init
Only mark 0 starts at 0, the others at infinity. Marks that no chain of rules joins to mark 0 never get a finite position, and contradictions among them go unnoticed.

```python
def place_marks(n, rules):
    position = [float("inf")] * n
    position[0] = 0
    for _ in range(n + 1):
        changed = False
        for a, b, c in rules:
            if position[a] + c < position[b]:
                position[b] = position[a] + c
                changed = True
        if not changed:
            return position
    return []
```

# Tests
```tests
entry = "place_marks"
examples = [
    ((3, [[0, 1, -2], [1, 2, -1], [2, 0, 5]]), [0, -2, -3], "mark 1 at least 2 left of mark 0, mark 2 at least 1 further, at most 5 in all"),
    ((2, [[0, 1, 3], [1, 0, -5]]), [], "the distance would have to be at most 3 and at least 5"),
    ((2, []), [0, 0], "no rules, so any positions are fine"),
]
edges = [((1, [[0, 0, 0]]), "single"), ((1, [[0, 0, -1]]), "self-contradiction"), ((3, [[2, 1, -4]]), "away-from-0"), ((3, [[1, 2, -1], [2, 1, 0]]), "contradiction-away-from-0"), ((2, [[0, 1, 4], [1, 0, -4]]), "exact"), ((2, [[0, 1, 5], [0, 1, 2], [1, 0, -2]]), "repeated")]
def check(args, got, want):
    n, rules = args
    if not want:
        return got == []
    return (len(got) == n and all(isinstance(x, int) for x in got)
            and all(got[b] - got[a] <= c for a, b, c in rules))
def gen(rng):
    n = rng.randint(1, 4)
    return (n, [[rng.randrange(n), rng.randrange(n), rng.choice([-2, -1, 0, 1, 2])] for _ in range(rng.randint(0, 5))])
def big(rng, n):
    spot = [rng.randint(0, 9000) for _ in range(n)]
    rules = []
    for _ in range(4 * n):
        a, b = rng.sample(range(n), 2)
        rules.append([a, b, spot[b] - spot[a] + rng.randint(0, 50)])
    return (n, rules)
sizes = [10, 100, 400]
```
