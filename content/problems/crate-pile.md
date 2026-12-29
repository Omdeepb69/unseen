---
id: crate-pile
title: The lightest crate
level: 2
concepts: [stacks]
lookalikes: [heaps, sort-patterns, sliding-window]
tier: interview
minutes: 20
signature: class CratePile:\n    def __init__(self):\n        pass\n\n    def put(self, weight: int) -> None:\n        pass\n\n    def take(self) -> int:\n        pass\n\n    def top(self) -> int:\n        pass\n\n    def lightest(self) -> int:\n        pass
tell: A stack that must also answer a question about everything it contains, without looking through it.
transfer: false
related: [tray-queue]
---
# Statement
A crane stacks crates in a single pile. It can put a crate on top and take the top crate away. The operator also wants to know, at any moment, how much the lightest crate in the pile weighs.

Design the class `CratePile`:

- `put(weight)` puts a crate on top.
- `take()` removes the top crate and returns its weight.
- `top()` returns the weight of the top crate without removing it.
- `lightest()` returns the smallest weight in the pile.

Every operation must take O(1) time.

# Constraints
- 1 ≤ weight ≤ 1,000,000,000
- At most 100,000 calls
- `take`, `top` and `lightest` are only called when the pile is not empty

# Hints
1. Keeping the minimum in one variable is easy while crates are only added. When does that variable become wrong?
2. After the lightest crate is taken, which weight is the lightest now? When did you last know the answer?
3. Below a given crate, the pile does not change as long as that crate lies there. So the minimum up to that height does not change either.
4. Store with every crate the lightest weight from the bottom up to and including that crate.

# Coach
## One variable for the smallest weight: what breaks it?
- (x) Taking the lightest crate :: The variable says what the minimum was, not what the next one is. You would have to look through the pile.
- ( ) Adding a crate that is heavier :: Nothing changes, the minimum stays.
- ( ) Adding a crate of equal weight :: The minimum stays the same. Equal weights matter only when you take one of them away.

## What stays true for a crate as long as it lies in the pile?
- ( ) It is the heaviest so far :: Weights come in any order.
- ( ) Everything above it is lighter :: Nothing prevents a heavy crate from being on top.
- (x) Everything below it stays unchanged :: Only the top can be removed. So facts about the part below, such as its minimum, can be stored once and never repaired.

## Why is a heap not the right tool here?
- ( ) A heap cannot find a minimum :: That is the one thing it does best.
- (x) The crate to remove is the newest one, not the lightest one :: Removing an arbitrary entry from a heap is awkward, and pushing costs O(log n). O(1) is required.
- ( ) A heap needs sorted input :: It does not.

# Brute
time: O(n) per call of lightest, the rest O(1)
space: O(n)
Keep the crates in a list and look through all of them when asked for the lightest.

```python
class CratePile:
    def __init__(self):
        self.pile = []

    def put(self, weight):
        self.pile.append(weight)

    def take(self):
        return self.pile.pop()

    def top(self):
        return self.pile[-1]

    def lightest(self):
        return min(self.pile)
```

# Optimal
time: O(1) per call
space: O(n)
Store pairs: the weight and the lightest weight up to this height. The new pair needs only the pair below it. When the top is taken, its pair goes with it, and the pair below still holds the right answer for the smaller pile.

```python
class CratePile:
    def __init__(self):
        self.pile = []            # (weight, lightest up to here)

    def put(self, weight):
        if self.pile:
            low = min(weight, self.pile[-1][1])
        else:
            low = weight
        self.pile.append((weight, low))

    def take(self):
        return self.pile.pop()[0]

    def top(self):
        return self.pile[-1][0]

    def lightest(self):
        return self.pile[-1][1]
```

# Idiomatic
time: O(1) per call
space: O(n), often less for the second stack
Two stacks: one with all crates, one with only those that were the lightest (or equal) when they arrived. If crates get heavier upwards, the second stack holds a single entry.

```python
class CratePile:
    def __init__(self):
        self.pile, self.lows = [], []

    def put(self, weight):
        self.pile.append(weight)
        if not self.lows or weight <= self.lows[-1]:
            self.lows.append(weight)

    def take(self):
        weight = self.pile.pop()
        if weight == self.lows[-1]:
            self.lows.pop()
        return weight

    def top(self):
        return self.pile[-1]

    def lightest(self):
        return self.lows[-1]
```

# Correctness
**Invariant.** In each pair, the second value is the minimum of all weights from the bottom up to that crate.

`put` keeps it: the minimum of the pile with the new crate is the smaller of the new weight and the old minimum, which the pair below holds. `take` keeps it, because the pairs below describe parts of the pile that have not changed since they were written. So the top pair always holds the minimum of the entire pile.

# Wrong turns
- One variable `low`, recomputed with `min` after each `take`. In the worst case every second call costs O(n).
- In the version with two stacks, using `<` instead of `<=` when storing. After putting 5 and 5 and taking one, the 5 is gone from the second stack too early.
- Keeping the pile sorted. Then `take` no longer knows which crate is on top.

# Interview
- Can you save the second value? => Store only the difference from the current minimum. It is possible but harder to read, and in Python it saves little.
- What if you also need the heaviest? => Store a third value in the same way. It works for anything that can be updated from the previous value, such as a sum or a gcd.
- What if crates are taken from the bottom instead? => That is a queue. Use two such stacks, or a monotonic queue.

# Edge cases
- Equal weights, of which one is taken
- The lightest crate is on top, and is taken
- The pile becomes empty and is filled again
- Weights that only fall or only rise

# Bug
tag: stale-state
Only strictly lighter crates are stored in the second stack. If two crates share the smallest weight, the first one that is taken removes the entry for both.

```python
class CratePile:
    def __init__(self):
        self.pile, self.lows = [], []

    def put(self, weight):
        self.pile.append(weight)
        if not self.lows or weight < self.lows[-1]:
            self.lows.append(weight)

    def take(self):
        weight = self.pile.pop()
        if weight == self.lows[-1]:
            self.lows.pop()
        return weight

    def top(self):
        return self.pile[-1]

    def lightest(self):
        return self.lows[-1]
```

# Tests
```tests
entry = "CratePile"
kind = "class"
examples = [
    ((["CratePile", "put", "put", "lightest", "take", "lightest"], [[], [30], [12], [], [], []]),
     [None, None, None, 12, 12, 30], "After the 12 is taken, 30 is the lightest again."),
    ((["CratePile", "put", "put", "put", "lightest", "top"], [[], [5], [9], [7], [], []]),
     [None, None, None, None, 5, 7], "The lightest lies at the bottom."),
]
edges = [
    ((["CratePile", "put", "put", "take", "lightest"], [[], [5], [5], [], []]), "duplicates"),
    ((["CratePile", "put", "take", "put", "lightest"], [[], [1], [], [8], []]), "empty in between"),
    ((["CratePile", "put", "lightest", "top"], [[], [4], [], []]), "single"),
]
def gen(rng):
    ops, params, size = ["CratePile"], [[]], 0
    for _ in range(rng.randint(1, 14)):
        op = rng.choice(["put", "put", "take", "top", "lightest"]) if size else "put"
        size += {"put": 1, "take": -1}.get(op, 0)
        ops.append(op)
        params.append([rng.randint(1, 6)] if op == "put" else [])
    return (ops, params)
def big(rng, n):
    ops, params = ["CratePile"], [[]]
    for i in range(n):
        ops += ["put", "lightest"]
        params += [[10**9 - i], []]
    return (ops, params)
sizes = [3000, 12000, 36000]
```
