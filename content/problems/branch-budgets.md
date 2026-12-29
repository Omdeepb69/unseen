---
id: branch-budgets
title: Branch budgets
level: 4
concepts: [euler-tour, fenwick, segment-trees]
lookalikes: [dp-tree, union-find, prefix-sums]
tier: contest
minutes: 35
signature: def branch_totals(boss: list[int], budget: list[int], events: list[tuple]) -> list[int]:
tell: Sums over whole subtrees, mixed with changes of single nodes.
transfer: false
related: [trail-steps, bridge-load]
---
# Statement
In a company, person 0 is at the top and `boss[v]` is the direct boss of `v` (`boss[0] = -1`). Person `v` has a budget of `budget[v]`.

During the year, `events` happen one after another:

- `("set", v, amount)`: the budget of `v` becomes `amount`
- `("total", v)`: how much do `v` and **all people below** `v`, at any distance, have together at this moment?

Return the answers to all `"total"` events in order.

# Constraints
- 1 ≤ len(boss) = len(budget) ≤ 100,000
- 0 ≤ boss[v] < len(boss) for v > 0. The numbers follow no order.
- −1,000,000 ≤ budgets ≤ 1,000,000
- 0 ≤ len(events) ≤ 100,000
- The tree may be one long chain.

# Hints
1. If budgets never changed, you could compute all totals once, from the bottom up. What does a single change destroy?
2. For a list, there are tools that change one value and add up a range in O(log n) each. Can you put people in a line so that each branch is one range?
3. Number the people in the order in which a depth-first walk enters them. When does the walk enter the people below v?
4. The branch of v starts at v's number and is as long as v's branch has people. Put the budgets in this order into a Fenwick tree.

# Coach
## You store the total of every branch. One budget changes. What does it cost to repair the totals?
- ( ) O(1), only the person's own total changes :: All branches that contain the person are affected, so all bosses above.
- (x) One correction for each boss above the person, up to n in a chain :: With 100,000 changes in a chain this is up to 10,000,000,000 steps.
- ( ) O(log n), a tree has log n levels :: Only balanced trees do. Nothing here keeps the tree balanced.

## In which order do the people of each branch stand next to each other?
- ( ) Level by level from the top :: Then a branch is spread over several levels, mixed with others.
- ( ) Sorted by staff number :: The numbers follow no order.
- (x) In the order a depth-first walk enters them :: The walk finishes the whole branch of v before it leaves v.

## The branch of v has s people and v has number i. Which numbers does the branch take?
- (x) i to i + s − 1 :: v itself is entered first, then the other s − 1 without interruption.
- ( ) i + 1 to i + s :: That leaves out v and takes in one stranger.
- ( ) i − s + 1 to i :: That would be right if v were numbered when the walk leaves it.

# Brute
time: O(n) per question
space: O(n)
Walk through the branch for every question, using lists of direct reports. Changes cost O(1).

```python
def branch_totals(boss, budget, events):
    reports = [[] for _ in boss]
    for v in range(1, len(boss)):
        reports[boss[v]].append(v)
    budget = budget[:]
    out = []
    for kind, v, *rest in events:
        if kind == "set":
            budget[v] = rest[0]
        else:
            total, stack = 0, [v]
            while stack:
                u = stack.pop()
                total += budget[u]
                stack.extend(reports[u])
            out.append(total)
    return out
```

# Optimal
time: O(n + q log n)
space: O(n)
Number the people in depth-first order and store the size of each branch. A Fenwick tree over this order handles "change one value" and "sum of the first i values". A branch total is the difference of two such sums.

```python
def branch_totals(boss, budget, events):
    n = len(boss)
    reports = [[] for _ in range(n)]
    for v in range(1, n):
        reports[boss[v]].append(v)
    order, stack = [], [0]
    while stack:
        u = stack.pop()
        order.append(u)
        stack.extend(reports[u])
    first, size = [0] * n, [1] * n
    for i in range(n - 1, -1, -1):       # bottom up
        u = order[i]
        first[u] = i
        if u:
            size[boss[u]] += size[u]

    tree = [0] + [budget[u] for u in order]
    for i in range(1, n + 1):            # build in O(n)
        j = i + (i & -i)
        if j <= n:
            tree[j] += tree[i]

    def prefix(i):
        total = 0
        while i:
            total += tree[i]
            i &= i - 1
        return total

    now, out = budget[:], []
    for kind, v, *rest in events:
        if kind == "set":
            change, now[v] = rest[0] - now[v], rest[0]
            i = first[v] + 1
            while i <= n:
                tree[i] += change
                i += i & -i
        else:
            i = first[v]
            out.append(prefix(i + size[v]) - prefix(i))
    return out
```

# Idiomatic
time: O(n + q · √n)
space: O(n)
The same numbering with blocks instead of a tree. `sum` over slices runs in C, so in Python this is competitive up to 100,000 people, and there is less to get wrong.

```python
def branch_totals(boss, budget, events):
    n = len(boss)
    reports = [[] for _ in range(n)]
    for v in range(1, n):
        reports[boss[v]].append(v)
    order, stack = [], [0]
    while stack:
        u = stack.pop()
        order.append(u)
        stack.extend(reports[u])
    first, size = [0] * n, [1] * n
    for i in reversed(range(n)):
        u = order[i]
        first[u] = i
        if u:
            size[boss[u]] += size[u]

    B = int(n ** 0.5) + 1
    line = [budget[u] for u in order]
    block = [sum(line[i:i + B]) for i in range(0, n, B)]

    def prefix(i):
        b = i // B
        return sum(block[:b]) + sum(line[b * B:i])

    out = []
    for kind, v, *rest in events:
        i = first[v]
        if kind == "set":
            block[i // B] += rest[0] - line[i]
            line[i] = rest[0]
        else:
            out.append(prefix(i + size[v]) - prefix(i))
    return out
```

# Correctness
**Contiguity.** The stack version takes v out, then puts v's direct reports on top. Everything that was below them on the stack waits until all people under v have been taken out. So after v, exactly the other people of v's branch follow. The branch takes `size[v]` places from `first[v]`.

**Sizes.** In `order`, each person stands after their boss. Going backwards, a person has received the sizes of all reports before passing on their own.

**Events.** The Fenwick tree always holds the current budgets in this order, since each change is added as a difference. A total is the sum of one range, so prefix(end) − prefix(start).

# Wrong turns
- Computing the sizes in the order of staff numbers. Bosses may have larger numbers than their people.
- Adding the new amount instead of the difference to the Fenwick tree. After the second change of the same person the sum is wrong.
- Walking up from the changed person and correcting stored totals. In a chain that costs O(n) per change.
- Recursion for the walk: a chain of 100,000 people exceeds the limit.

# Interview
- What if there are no changes? => One pass from the bottom up gives all totals in O(n). No numbering is needed.
- What if a boss hands out a raise to everyone below? => A range update on the same numbering. Use two Fenwick trees or a lazy segment tree.
- What if someone changes to another department? => The numbering breaks. Then you need a structure that can cut and join sequences, such as a treap over the order.

# Edge cases
- One person: the total is their own budget.
- A question about someone without reports.
- A question about person 0: everybody.
- Setting the same person twice, and negative budgets.

# Bug
tag: stale-state
The Fenwick tree receives the difference to the **original** budget each time. The first change is right. After a second change of the same person, the earlier difference is still in the tree.

```python
def branch_totals(boss, budget, events):
    n = len(boss)
    reports = [[] for _ in range(n)]
    for v in range(1, n):
        reports[boss[v]].append(v)
    order, stack = [], [0]
    while stack:
        u = stack.pop()
        order.append(u)
        stack.extend(reports[u])
    first, size = [0] * n, [1] * n
    for i in range(n - 1, -1, -1):
        u = order[i]
        first[u] = i
        if u:
            size[boss[u]] += size[u]
    tree = [0] * (n + 1)
    def add(i, change):
        i += 1
        while i <= n:
            tree[i] += change
            i += i & -i
    def prefix(i):
        total = 0
        while i:
            total += tree[i]
            i &= i - 1
        return total
    for v in range(n):
        add(first[v], budget[v])
    out = []
    for kind, v, *rest in events:
        if kind == "set":
            add(first[v], rest[0] - budget[v])
        else:
            i = first[v]
            out.append(prefix(i + size[v]) - prefix(i))
    return out
```

# Tests
```tests
entry = "branch_totals"
examples = [
    (([-1, 0, 0, 1, 1], [10, 5, 7, 1, 2], [("total", 1), ("set", 4, 20), ("total", 1), ("total", 0)]), [8, 26, 43], "1 leads 3 and 4: 5 + 1 + 2, later 5 + 1 + 20"),
    (([-1, 2, 0], [1, 2, 3], [("total", 2), ("total", 1)]), [5, 2], "person 1 reports to person 2"),
]
edges = [(([-1], [4], [("total", 0), ("set", 0, -4), ("total", 0)]), "single"), (([-1, 0], [1, 1], []), "empty"), (([-1, 0, 1], [1, 1, 1], [("set", 2, 5), ("set", 2, 9), ("total", 0)]), "set twice"), (([-1, 0, 0], [0, 0, 0], [("total", 1), ("total", 0)]), "zeros")]
def gen(rng):
    n = rng.randint(1, 8)
    names = [0] + rng.sample(range(1, n), n - 1)
    boss = [-1] * n
    for i in range(1, n):
        boss[names[i]] = names[rng.randrange(i)]
    events = [("total", rng.randrange(n)) if rng.random() < 0.5 else ("set", rng.randrange(n), rng.randint(-9, 9)) for _ in range(rng.randint(0, 8))]
    return (boss, [rng.randint(-9, 9) for _ in range(n)], events)
def big(rng, n):
    boss = [-1] + list(range(n - 1))
    events = [("total", rng.randrange(n // 2)) if i % 2 else ("set", rng.randrange(n), rng.randint(-99, 99)) for i in range(n)]
    return (boss, [rng.randint(0, 99) for _ in range(n)], events)
sizes = [1000, 4000, 12000]
```
