---
id: kitchen-order
title: An order for the kitchen
level: 3
concepts: [topological, cycles]
lookalikes: [sort-patterns, greedy, union-find]
tier: interview
minutes: 25
signature: def cooking_order(n: int, needs: list[list[int]]) -> list[int]:
tell: "a needs b first" for many pairs, and a complete order is wanted.
transfer: false
related: [deadlocked-forms, lost-alphabet, longest-descent]
---
# Statement
A menu consists of n steps, numbered 0 to n − 1. Each pair `[a, b]` in `needs` says: step `a` can start only when step `b` is done. One cook does one step at a time.

Return an order in which all steps can be done. If there are several, any of them is accepted. If there is none, return an empty list.

# Constraints
- 1 ≤ n ≤ 20,000
- 0 ≤ len(needs) ≤ 50,000
- 0 ≤ a, b < n

# Hints
1. Which steps could the cook begin with? How do you recognise them in the list of pairs?
2. After one step is done, which others might have become possible? Do you have to look at all of them?
3. Count for each step how many steps it still waits for. When a step is done, lower the count of those that wait for it.
4. Keep all steps with count 0 in a queue. If the order is shorter than n in the end, some steps wait for each other in a circle.

# Coach
## The pair `[a, b]` says a needs b. Which way does the arrow go if an arrow means "comes before"?
- ( ) From a to b, as written :: Then a would come before b, the opposite of what the pair says.
- (x) From b to a :: b is done first and releases a. So `b` stores `a` in its list, and the count of `a` goes up.
- ( ) Both ways :: Then every pair would be a circle and no order could exist.

## After finishing a step, where can newly possible steps be?
- ( ) Anywhere, so all n counts must be checked :: That works but costs n checks per step, up to 400,000,000 in total.
- (x) Only among those that waited for it :: No other count has changed.
- ( ) Only at the next number :: The numbers of the steps say nothing about their order.

## The queue is empty, but only 7 of 10 steps are in the order. Why?
- (x) Some steps wait for each other in a circle :: Each remaining step waits for another remaining one. Follow these backwards and you must come round to one you have seen.
- ( ) The remaining steps have no pairs :: Such steps have count 0 and stand in the queue from the beginning.
- ( ) The queue should have been a heap :: The choice among possible steps changes the order, not the number of steps.

# Brute
time: O(n × (n + p)) for p pairs
space: O(n + p)
For every place in the order, search all steps for one that is not done and has all its needs done. After each step the search begins again from the first number.

```python
def cooking_order(n, needs):
    before = [[] for _ in range(n)]
    for a, b in needs:
        before[a].append(b)
    done = [False] * n
    order = []
    while len(order) < n:
        for step in range(n):
            if not done[step] and all(done[b] for b in before[step]):
                done[step] = True
                order.append(step)
                break
        else:
            return []
    return order
```

# Optimal
time: O(n + p)
space: O(n + p)
Kahn's algorithm. `waiting[a]` is the number of needs of `a` that are not done. Steps with 0 are on the frontier. Finishing a step lowers the counts of its successors, and each pair is used once.

```python
from collections import deque

def cooking_order(n, needs):
    releases = [[] for _ in range(n)]
    waiting = [0] * n
    for a, b in needs:
        releases[b].append(a)
        waiting[a] += 1
    ready = deque(v for v in range(n) if waiting[v] == 0)
    order = []
    while ready:
        step = ready.popleft()
        order.append(step)
        for v in releases[step]:
            waiting[v] -= 1
            if waiting[v] == 0:
                ready.append(v)
    return order if len(order) == n else []
```

# Idiomatic
time: O(n + p)
space: O(n + p)
The standard library contains exactly this. `TopologicalSorter` takes the needs of each step and raises `CycleError` if they form a circle. In an interview, mention it, then write the version by hand.

```python
from graphlib import CycleError, TopologicalSorter

def cooking_order(n, needs):
    sorter = TopologicalSorter({v: () for v in range(n)})
    for a, b in needs:
        sorter.add(a, b)
    try:
        return list(sorter.static_order())
    except CycleError:
        return []
```

# Correctness
**Every order returned is valid.** A step enters the queue only when its count is 0, which means that each of its needs has been appended to the order.

**A missing order is never a mistake.** Suppose the queue is empty and some steps remain. Each of them has a count above 0, so it needs another remaining step. Go from a remaining step to one of its needs, again and again. There are finitely many, so one is repeated: a circle of needs. No order can satisfy it.

# Wrong turns
- Reversing the arrow. The result is then a perfect order backwards.
- Sorting the steps by their number of needs. A step with one need may depend on a step with five.
- Forgetting the comparison with n, and returning an incomplete order when there is a circle.

# Interview
- What if you want the smallest order in terms of the numbers? => Replace the queue by a heap: O(p + n log n).
- What if there are unlimited cooks and every step takes one hour? => Process the queue layer by layer. The number of layers is the answer.
- How do you name the steps that cause the problem? => Run a DFS on the remaining steps. An edge to a vertex on the current path gives the circle.

# Edge cases
- No pairs: every order is valid.
- A step that needs itself: impossible.
- The same pair twice: the count is raised twice and lowered twice.
- Several independent groups of steps.

# Bug
tag: missing-cycle-check
The order is returned even if it is incomplete. With a circle of needs, the steps in the circle and all behind them are missing, and the cook would not notice until dinner.

```python
from collections import deque

def cooking_order(n, needs):
    releases = [[] for _ in range(n)]
    waiting = [0] * n
    for a, b in needs:
        releases[b].append(a)
        waiting[a] += 1
    ready = deque(v for v in range(n) if waiting[v] == 0)
    order = []
    while ready:
        step = ready.popleft()
        order.append(step)
        for v in releases[step]:
            waiting[v] -= 1
            if waiting[v] == 0:
                ready.append(v)
    return order
```

# Tests
```tests
entry = "cooking_order"
examples = [
    ((4, [[1, 0], [2, 0], [3, 1], [3, 2]]), [0, 1, 2, 3], "0, 2, 1, 3 is accepted too"),
    ((2, [[0, 1], [1, 0]]), [], "each step waits for the other"),
    ((3, [[0, 2]]), [1, 2, 0], "2 before 0, and 1 anywhere"),
]
edges = [((1, []), "single"), ((1, [[0, 0]]), "own-need"), ((3, []), "no-pairs"), ((3, [[1, 0], [1, 0], [2, 1]]), "duplicates"), ((4, [[1, 0], [2, 1], [1, 2], [3, 2]]), "behind-a-circle"), ((4, [[0, 1], [1, 2], [2, 3]]), "backwards")]
def check(args, got, want):
    n, needs = args
    if not want:
        return got == []
    at = {v: i for i, v in enumerate(got)}
    return sorted(got) == list(range(n)) and all(at[b] < at[a] for a, b in needs)
def gen(rng):
    n = rng.randint(1, 6)
    return (n, [[rng.randrange(n), rng.randrange(n)] if rng.random() < 0.15 else sorted(rng.sample(range(n), 2), reverse=rng.random() < 0.9) for _ in range(rng.randint(0, 7)) if n > 1])
def big(rng, n):
    return (n, [[v, v + 1] for v in range(n - 1)])
sizes = [1000, 3000, 9000]
```
