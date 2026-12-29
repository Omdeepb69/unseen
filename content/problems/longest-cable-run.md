---
id: longest-cable-run
title: The longest cable run
level: 3
concepts: [tree-traversals, recursion]
lookalikes: [dp-lis, dijkstra, two-pointers]
tier: interview
minutes: 30
signature: def longest_run(root: TreeNode | None) -> int:
tell: The longest way between any two nodes of a tree has one highest point, where two downward ways join.
transfer: false
related: [cave-depth, nearest-common-boss]
---
# Statement
Lamps in a building are wired as a tree. From each lamp, at most two cables lead on to further lamps, one to the left and one to the right.

An electrician wants to test the longest run: the largest number of cables you pass when you go from one lamp to another without using a cable twice. The run does not have to pass the first lamp.

Return that number. With no lamps or a single one, it is 0. The examples list the tree level by level, with `None` for a missing lamp.

# Constraints
- 0 ≤ number of lamps ≤ 100,000
- No lamp is more than 500 cables away from the first one
- 0 ≤ lamp number ≤ 1,000,000,000

# Hints
1. Draw any run in a tree. It goes up for a while and then down. How many times can it turn?
2. Look at its highest lamp. What are the two parts of the run below that lamp?
3. If you know the depth of the left and the right part of every lamp, how long is the best run that turns there?
4. A single function can return the depth and update a record of the best run at the same time.

# Coach
## Which lamps can be the highest point of the longest run?
- ( ) Only the first lamp, because everything hangs from it :: One side may be a single short cable while the other holds two very long branches. Then the best run stays inside that side.
- (x) Any lamp :: So every lamp must be tried as the turning point. The question is how to do that without repeating work.
- ( ) Only the leaves, because long runs end there :: The *ends* are leaves, or the first lamp. The highest point is where the run turns.

## For the best run that turns at a given lamp, what do you need?
- (x) The depths of its left and its right part :: Going down as far as possible on both sides gives the longest run through this lamp. With depths counted in lamps, the run has left + right cables.
- ( ) The longest runs inside its left and right part :: Those cannot be extended through this lamp, as they have already turned lower down.
- ( ) The number of lamps in both parts :: A bushy part has many lamps and only short ways.

## What must the recursive function *return* to its caller?
- ( ) The longest run found so far :: The caller cannot build a run through itself from that number.
- ( ) left + right, the run that turns here :: A run that has turned uses both sides. The parent can only continue a way that goes straight down.
- (x) The depth, and record the run separately :: The parent needs a straight way down. The best run is a second result, kept outside.

# Brute
time: O(n · h)
space: O(h)
Try every lamp as the turning point and measure the depth of both sides from scratch. A lamp is measured again for each lamp above it.

```python
def longest_run(root):
    def depth(node):
        if node is None:
            return 0
        return 1 + max(depth(node.left), depth(node.right))

    best, stack = 0, [root]
    while stack:
        node = stack.pop()
        if node:
            best = max(best, depth(node.left) + depth(node.right))
            stack.append(node.left)
            stack.append(node.right)
    return best
```

# Optimal
time: O(n)
space: O(h)
Measure the depth once, from the bottom up. At each lamp both side depths are known at that moment, so the run that turns here costs one addition. Return the depth, remember the best run.

```python
def longest_run(root):
    best = 0

    def depth(node):
        nonlocal best
        if node is None:
            return 0
        left = depth(node.left)
        right = depth(node.right)
        best = max(best, left + right)   # turns here
        return 1 + max(left, right)      # goes on upwards

    depth(root)
    return best
```

# Idiomatic
time: O(n)
space: O(h)
Return both results as a pair, so the function needs no outer variable. That makes it easier to test, and it is the form that carries over to dynamic programming on trees.

```python
def longest_run(root):
    def measure(node):               # (depth, best run inside)
        if node is None:
            return 0, 0
        ld, lb = measure(node.left)
        rd, rb = measure(node.right)
        return 1 + max(ld, rd), max(lb, rb, ld + rd)

    return measure(root)[1]
```

# Correctness
Every run between two lamps has exactly one highest lamp, because going down and then up again would use the same cable twice. At this lamp the run splits into two ways straight down, one on each side. One of them may be empty.

The longest such pair takes the deepest way on each side, and has `left + right` cables if depth counts lamps. The loop takes the maximum over all lamps as highest point, so it covers every run.

`depth` returns correct depths by induction: 0 for an empty part, otherwise one more than the deeper side.

# Wrong turns
- Looking only at the run through the first lamp. In `[1, 2, None, 3, 4, 5, None, None, 6]` that run has 3 cables, but 5, 3, 2, 4, 6 has 4.
- Returning `left + right` to the parent. The parent then extends a way that has already turned, and counts cables that no single run can use.
- Counting lamps instead of cables. A run through 4 lamps has 3 cables.

# Interview
- How do you return the run itself? => Record the highest lamp whenever the best value improves. Afterwards walk from it down the deeper child on both sides.
- What if cables have lengths? => Return the longest *distance* down instead of the number of lamps, and add the length of the cable to each child.
- What if lamps are connected in any way, but without rings? => Do two searches. The lamp farthest from any start is one end of a longest run. The farthest from that one is the other end.

# Edge cases
- No lamps or one lamp: 0.
- A chain: number of lamps minus 1.
- The best run lies completely in one branch.
- The first lamp is itself an end of the run.

# Bug
tag: overcounting
The parent receives the length of a run that has already turned. It adds its own cable, and the total describes a branching figure, not a way from one lamp to another.

```python
def longest_run(root):
    best = 0

    def depth(node):
        nonlocal best
        if node is None:
            return 0
        left = depth(node.left)
        right = depth(node.right)
        best = max(best, left + right)
        return 1 + left + right

    depth(root)
    return best
```

# Tests
```tests
entry = "longest_run"
takes = ["tree"]
examples = [
    (([1, 2, 3, 4, 5],), 3, "4, 2, 1, 3 passes three cables"),
    (([1, 2, None, 3, 4, 5, None, None, 6],), 4, "5, 3, 2, 4, 6 stays inside the left part"),
    (([9],), 0, "a single lamp has no cable"),
]
edges = [(([],), "empty"), (([1, 2],), "one-cable"), (([1, None, 2, None, 3, None, 4],), "chain"), (([1, 2, 3, 4, 5, 6, 7],), "full"), (([0, 0, 0, 0, None, None, 0],), "all-equal")]
def gen(rng):
    root = None
    for _ in range(rng.randint(0, 10)):
        new = TreeNode(rng.randint(0, 9))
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
    return (from_tree(root),)
def big(rng, n):
    out = [0]                       # a chain of 400, then a bushy part
    for i in range(400):
        out += [i, None]
    return (out + list(range(n)),)
sizes = [2000, 8000, 32000]
```
