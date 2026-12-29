---
id: running-orders
title: Running orders for the evening
level: 3
concepts: [subsets-permutations, backtracking]
lookalikes: [topological, greedy, intervals]
tier: interview
minutes: 30
signature: def running_orders(acts: list[str], clashes: list[tuple[str, str]]) -> list[list[str]]:
tell: List all orders of a few items, with a rule about neighbours that can be checked while building.
transfer: false
related: [bouquets, silent-towers]
---
# Statement
A small theatre plans an evening with the acts in `acts`. Each act performs exactly once, and all names are different.

Some acts share equipment and cannot perform directly after one another. Each pair in `clashes` names two such acts, and the pair counts in both directions.

Return every possible running order in which no two clashing acts are neighbours. The orders may be listed in any sequence.

# Constraints
- 0 ≤ len(acts) ≤ 10
- 0 ≤ len(clashes) ≤ 45
- There are at most 5,000 valid orders

# Hints
1. How many orders are there without any clashes? For 10 acts, can you afford to look at all of them?
2. Build the order from the first act to the last. When do you notice that a clash is broken?
3. Before you place an act, compare it with the act placed last. If they clash, the whole rest of that branch is gone.
4. Keep a set of acts that are not yet used and a set of clashing pairs, stored in both directions, so that both tests take O(1).

# Coach
## Ten acts have 3,628,800 orders. Acts 1 and 2 clash. How many orders are dismissed by one test when the evening begins with 1, 2?
- ( ) 1 :: One test, but it covers everything that begins this way.
- ( ) 10 :: The remaining 8 acts can still be arranged in many ways.
- (x) 40,320 :: The other 8 acts have 8! orders. All of them begin with the same clash.

## Which state does the search need at each step?
- (x) The order so far and which acts are left :: The last act decides who may follow, and the unused acts are the options.
- ( ) Only the number of acts placed :: Two different beginnings of the same length allow different continuations.
- ( ) All valid orders found so far :: They are the output. The next step does not depend on them.

## Why not use a start index as for combinations?
- ( ) It would be slower :: Speed is not the issue. Results would be missing.
- (x) A start index allows each group in one order only :: Here every order is a separate answer, so earlier acts must stay available.
- ( ) The acts are strings, not numbers :: Positions work for any kind of item.

# Brute
time: O(n · n!)
space: O(n) besides the result
Create every order with `itertools.permutations` and check all neighbours afterwards. Orders with the same bad beginning are rejected one by one.

```python
from itertools import permutations

def running_orders(acts, clashes):
    bad = set(clashes) | {(b, a) for a, b in clashes}
    found = []
    for order in permutations(acts):
        if all(pair not in bad for pair in zip(order, order[1:])):
            found.append(list(order))
    return found
```

# Optimal
time: O(n · n!) at worst, far less with clashes
space: O(n) besides the result
Build the order act by act. An act is placed only if it is unused and does not clash with the last one. A bad pair cuts off all orders that begin with it.

```python
def running_orders(acts, clashes):
    bad = {a: set() for a in acts}
    for a, b in clashes:
        bad[a].add(b)
        bad[b].add(a)
    found, order, used = [], [], set()

    def go():
        if len(order) == len(acts):
            found.append(order[:])
            return
        blocked = bad[order[-1]] if order else ()
        for act in acts:
            if act in used or act in blocked:
                continue
            used.add(act)
            order.append(act)
            go()
            order.pop()
            used.remove(act)

    go()
    return found
```

# Correctness
**Only valid orders are stored.** Each act is placed only if it is unused and does not clash with the act before it. So a full order uses each act once and has no clashing neighbours.

**Every valid order is stored once.** Follow a valid order from the left. Its first act is offered in the first loop. If its first k acts are placed, the next one is unused and does not clash, so the loop offers it too. By induction the full order is reached, and only by this one path, since each place in the path fixes the act.

**State.** After the recursive call, `order` and `used` are restored, so the next option starts from the same situation.

# Wrong turns
- Storing the clashes in one direction only. With the pair (a, b) the order b, a would slip through.
- Checking the new act against all earlier acts. The rule is about neighbours, so valid orders would be lost.
- Ordering by a rule such as "acts with most clashes first". That gives one order, and the task asks for all.

# Interview
- What if you only need to know whether one order exists? => Return True at the first full order. For larger n, use DP over (set of used acts, last act): O(n² · 2ⁿ) instead of n!.
- This is a known graph problem. Which one? => Acts are nodes, and an edge joins two acts that may follow each other. Each running order is a path that visits every node once, a Hamiltonian path.
- How could you prune more? => If some unused act clashes with everybody who is still unused, it must come last or next. Such tests pay off only for larger inputs.

# Edge cases
- No acts: one order, the empty one
- One act
- No clashes: all n! orders
- Every pair clashes: no order for two or more acts

# Bug
tag: missing-undo
The act is removed from the order but stays in `used`. After the first full order nothing is free any more, and the search ends with a single result. Every change before the call needs its reversal after it.

```python
def running_orders(acts, clashes):
    bad = set(clashes) | {(b, a) for a, b in clashes}
    found, order, used = [], [], set()

    def go():
        if len(order) == len(acts):
            found.append(order[:])
            return
        for act in acts:
            if act in used:
                continue
            if order and (order[-1], act) in bad:
                continue
            used.add(act)
            order.append(act)
            go()
            order.pop()

    go()
    return found
```

# Tests
```tests
entry = "running_orders"
compare = "unordered"
examples = [
    ((["band", "magic", "poem"], [("band", "magic")]), [["band", "poem", "magic"], ["magic", "poem", "band"]], "The poem has to separate the other two."),
    ((["a", "b"], [("b", "a")]), [], "Two acts that clash cannot fill an evening."),
]
edges = [(([], []), "empty"), ((["solo"], []), "single"), ((["a", "b", "c"], []), "no-clashes"), ((["a", "b", "c"], [("a", "b"), ("b", "c"), ("a", "c")]), "all-clash"), ((["a", "b", "c", "d"], [("a", "b"), ("c", "d")]), "two-pairs")]
def gen(rng):
    acts = list("abcde"[:rng.randint(0, 5)])
    pairs = [(a, b) for i, a in enumerate(acts) for b in acts[i + 1:] if rng.random() < 0.4]
    return (acts, pairs)
def big(rng, n):
    acts = ["act%d" % i for i in range(n)]
    pairs = [(acts[i], acts[j]) for i in range(n) for j in range(i + 1, n) if j - i > 1]
    return (acts, pairs)
sizes = [6, 8, 10]
```
