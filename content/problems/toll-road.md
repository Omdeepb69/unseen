---
id: toll-road
title: The exact toll
level: 2
concepts: [tree-traversals, recursion]
lookalikes: [prefix-sums, sliding-window, dp-knapsack]
tier: interview
minutes: 20
signature: def exact_toll(root: TreeNode | None, budget: int) -> bool:
tell: A condition on complete ways from the root to a leaf, where the only thing that matters is the running total.
transfer: false
related: [cave-depth, longest-cable-run]
brute_ok: true
---
# Statement
A road starts at a gate and splits into at most two roads at every gate. Roads never join again. Each gate charges a toll. A few gates pay a bonus instead, so a toll can be negative. A gate from which no road continues is a **destination**.

You want to spend your budget to the last coin. Return `True` if some way from the first gate to a destination has tolls that add up to exactly `budget`.

If there are no gates, the answer is `False`. The examples list the tree level by level, with `None` for a missing road.

# Constraints
- 0 ≤ number of gates ≤ 50,000
- No way passes more than 500 gates
- −1,000 ≤ toll ≤ 1,000
- −1,000,000 ≤ budget ≤ 1,000,000

# Hints
1. You are at some gate in the middle. What do you need to remember about the gates behind you: all of them, or one number?
2. Turn the question round. After paying this gate, how much must the rest of the way cost?
3. A way may only be judged at a destination. How do you recognise one?
4. At a destination, compare the remaining budget with this gate's toll. Elsewhere, subtract the toll and ask both roads.

# Coach
## What information about the way so far does the rest of the walk need?
- ( ) The list of tolls paid :: It works, but carrying and copying it costs up to 500 steps per gate, and nobody reads it.
- (x) The budget that is left :: Two ways to the same gate cannot exist, and the future depends only on this number.
- ( ) The number of gates passed :: The statement does not limit the count. It restricts only the total.

## The remaining budget falls below zero in the middle of a way. May you stop there?
- ( ) Yes, further gates only cost more :: They need not. A gate with a bonus can lift the budget back up.
- ( ) Yes, unless the gate is a destination :: Same problem: a later gate may have a negative toll.
- (x) No, a later toll may be negative :: Read the constraints before cutting off a search. With only positive tolls, stopping would be safe.

## A gate has a left road but no right road. What about the missing one?
- (x) It is not a way at all and must be ignored :: The gate is not a destination, because a road continues. Only a gate without any road ends a way.
- ( ) It ends a way there, so compare the total :: Then `[1, 2]` with budget 1 would be accepted, though the only destination costs 3.
- ( ) It counts as a gate with toll 0 :: A way ending there would be compared with the budget too, with the same wrong result.

# Brute
time: O(n · h)
space: O(n · h)
Collect every complete way as a list of tolls, then add each one up. The lists of two ways that share their first 100 gates repeat all 100 tolls.

```python
def exact_toll(root, budget):
    ways = []

    def walk(node, way):
        if node is None:
            return
        way = way + [node.val]
        if node.left is None and node.right is None:
            ways.append(way)
        walk(node.left, way)
        walk(node.right, way)

    walk(root, [])
    return any(sum(w) == budget for w in ways)
```

# Optimal
time: O(n)
space: O(h)
Pass the remaining budget down. At a destination it must equal the toll exactly. `or` stops the search as soon as one way fits.

```python
def exact_toll(root, budget):
    if root is None:
        return False
    if root.left is None and root.right is None:
        return root.val == budget
    left = budget - root.val
    return exact_toll(root.left, left) or exact_toll(root.right, left)
```

# Idiomatic
time: O(n)
space: O(h)
An explicit stack of (gate, total so far). No recursion limit, and it is easy to extend, for instance to return the cheapest way.

```python
def exact_toll(root, budget):
    stack = [(root, 0)] if root else []
    while stack:
        node, paid = stack.pop()
        paid += node.val
        if node.left is None and node.right is None:
            if paid == budget:
                return True
        if node.left:
            stack.append((node.left, paid))
        if node.right:
            stack.append((node.right, paid))
    return False
```

# Correctness
Claim: `exact_toll(node, b)` is true exactly when some way from `node` to a destination costs `b`. By induction on the height.

No node, no way: `False`. At a destination the only way is the gate itself, so the toll must equal `b`. Otherwise every way consists of this gate followed by a way that starts at one of its children. It costs `b` exactly when the rest costs `b` minus this toll. By assumption the calls answer that for both children, and no other ways exist.

# Wrong turns
- Accepting when the budget is used up at any gate. `[5, 3]` with budget 5 must be `False`, because gate 5 is not a destination.
- Testing `budget == 0` in the base case for a missing node. It treats a missing road as a destination: `[5, 3]` with budget 5 becomes `True`.
- Stopping when the total passes the budget. `[10, -7]` with budget 3 is `True`.

# Interview
- How do you return the tolls of all matching ways? => Keep one list, append on the way in and pop on the way out. Copy the list only when a way matches.
- What if a way may begin and end at any gate, going downwards? => Keep the running totals of the current way in a dictionary and look up `total − budget`. That is the prefix sum idea applied to a path, in O(n).
- When could you cut branches early? => When all tolls are at least 0: stop as soon as the total passes the budget.

# Edge cases
- No gates, even with budget 0: `False`.
- One gate: compare it directly.
- Negative tolls and a negative budget.
- The budget is reached at an inner gate, but not at a destination.

# Bug
tag: boundary
The base case sits one step too deep, at the missing road. An inner gate with a single road then offers a false end: its missing child sees budget 0 and answers yes.

```python
def exact_toll(root, budget):
    if root is None:
        return budget == 0
    left = budget - root.val
    return exact_toll(root.left, left) or exact_toll(root.right, left)
```

# Tests
```tests
entry = "exact_toll"
takes = ["tree", None]
examples = [
    (([5, 4, 8, 11, None, 1], 14), True, "5 + 8 + 1. The gate with toll 1 is a destination."),
    (([5, 3], 5), False, "the budget is used up at a gate that is not a destination"),
    (([10, -7], 3), True, "a bonus of 7 brings the total back to 3"),
]
edges = [(([], 0), "empty"), (([4], 4), "single"), (([4], 0), "single-miss"), (([-2, None, -3], -5), "negatives"), (([1, 2, 3, 4, 5], 7), "deep-left"), (([0, 0, 0], 0), "zeros")]
def gen(rng):
    root = None
    for _ in range(rng.randint(0, 8)):
        new = TreeNode(rng.randint(-3, 4))
        if root is None:
            root = new
            continue
        node = root
        while True:
            side = rng.choice(["left", "right"])
            if getattr(node, side) is None:
                setattr(node, side, new)
                break
            node = getattr(node, side)
    return (from_tree(root), rng.randint(-4, 8))
```
