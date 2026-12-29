---
id: view-from-the-east
title: Lights seen from the east
level: 3
concepts: [tree-traversals, queues]
lookalikes: [monotonic-stack, bst, two-pointers]
tier: interview
minutes: 20
signature: def seen_from_east(root: TreeNode | None) -> list[int]:
tell: One value per level is wanted, the last one from left to right.
transfer: false
related: [floor-by-floor, cave-depth]
---
# Statement
A mobile of coloured lights hangs in a window. The top light holds at most two others, one to the west (left) and one to the east (right), and so do all the lights below it.

You stand far to the east and look at the mobile from the side. On each level you see only the light that hangs farthest to the east, because it hides all others on that level.

Return the numbers of the lights you see, from top to bottom. The examples list the tree level by level, with `None` for a missing light.

# Constraints
- 0 ≤ number of lights ≤ 100,000
- The tree may be a single chain
- −1,000 ≤ light number ≤ 1,000

# Hints
1. How many lights do you see in total? It depends on one property of the tree.
2. Can a light on a west branch be visible? Draw a tree whose west side is longer.
3. If you had each level as a list from left to right, which entry would you want?
4. Go level by level with a queue and keep the last light of each level.

# Coach
## Is it enough to start at the top and always follow the east link?
- ( ) Yes, the lights farthest to the east form exactly that chain :: Only while the chain lasts. In `[1, 2, 3, 4]` the light 4 hangs on the west side and is visible, because nothing else is on its level.
- (x) No, a longer west branch shows below it :: Each level counts for itself. What is farthest east on a level can hang anywhere.
- ( ) No, because the west link must be followed first :: There is no single chain that works, whatever link you begin with.

## How many numbers does the answer contain?
- ( ) One per leaf :: Two leaves on the same level hide each other, and inner lights are visible too.
- ( ) As many as there are east links, plus one :: West links lead to visible lights as well.
- (x) One per level :: Each level has exactly one light farthest to the east.

## You walk depth-first and always visit the east side first. When is a light visible?
- (x) If it is the first one you reach on its level :: East first means that the first light on each level is the farthest east. Compare the depth with the number of answers so far.
- ( ) If it is the last one you reach on its level :: That gives the view from the west.
- ( ) If it has no east child :: This says something about the light's own children, not about its neighbours on the level.

# Brute
time: O(n · h)
space: O(h)
For each level, walk the tree again from the top, east side first, until the first light at that depth appears. The upper levels are walked again for each level below.

```python
def seen_from_east(root):
    out = []
    while True:
        target, hit = len(out), None
        stack = [(root, 0)] if root else []
        while stack and hit is None:
            node, depth = stack.pop()
            if depth == target:
                hit = node
                continue
            if node.left:
                stack.append((node.left, depth + 1))
            if node.right:
                stack.append((node.right, depth + 1))
        if hit is None:
            return out
        out.append(hit.val)
```

# Optimal
time: O(n)
space: O(width)
One pass, level by level. The queue holds a level from west to east. Its last entry is visible. Then replace the level by its children.

```python
from collections import deque

def seen_from_east(root):
    out = []
    queue = deque([root] if root else [])
    while queue:
        out.append(queue[-1].val)        # farthest east
        for _ in range(len(queue)):
            node = queue.popleft()
            if node.left:
                queue.append(node.left)
            if node.right:
                queue.append(node.right)
    return out
```

# Idiomatic
time: O(n)
space: O(h)
Depth-first, east side first. The first light met at a new depth is the visible one, and `depth == len(out)` recognises a new depth without any extra variable.

```python
def seen_from_east(root):
    out = []
    stack = [(root, 0)]
    while stack:
        node, depth = stack.pop()
        if node is None:
            continue
        if depth == len(out):
            out.append(node.val)
        stack.append((node.left, depth + 1))
        stack.append((node.right, depth + 1))
    return out
```

# Correctness
**Invariant.** At the start of each outer pass the queue holds exactly the lights of one level, from west to east.

It holds for the top light. During the pass all lights of the level are removed, and their children are added in the same order, west child before east child. So the children stand from west to east as well, and they are the complete next level.

The last entry is therefore the light farthest to the east on its level, which is the visible one. Each level is handled once, from top to bottom.

# Wrong turns
- Following only the east links. `[1, 2, 3, 4]` then gives `[1, 3]` and misses the 4.
- Taking the largest number per level. The numbers are names, not positions.
- Recursing without thinking about the height. A chain of 100,000 lights exceeds Python's recursion limit.

# Interview
- How do you get the view from the west? => Keep the first entry of each level instead of the last.
- And the view from above? => Give each light a column: west is −1, east is +1. Keep the first light per column in a level-order walk.
- Which version needs less memory? => The queue holds a level, up to n / 2 lights. The depth-first stack holds about h entries. For a bushy tree the stack is smaller, for a chain the queue is.

# Edge cases
- No lights: an empty list.
- A chain to the west: every light is visible.
- The west side is deeper than the east side.
- Levels with one light.

# Bug
tag: wrong-order
The stack visits the west side first, because the side pushed last comes out first. The first light on each level is then the one farthest to the west.

```python
def seen_from_east(root):
    out = []
    stack = [(root, 0)]
    while stack:
        node, depth = stack.pop()
        if node is None:
            continue
        if depth == len(out):
            out.append(node.val)
        stack.append((node.right, depth + 1))
        stack.append((node.left, depth + 1))
    return out
```

# Tests
```tests
entry = "seen_from_east"
takes = ["tree"]
examples = [
    (([1, 2, 3, 4],), [1, 3, 4], "4 hangs in the west, but nothing hides it"),
    (([1, 2, 3, None, 5, None, 6],), [1, 3, 6], "6 hides 5"),
    (([],), [], "no lights"),
]
edges = [(([7],), "single"), (([1, 2, None, 3],), "west-chain"), (([1, None, 2, None, 3],), "east-chain"), (([1, 2, 3, 4, None, None, None, 5],), "west-deeper"), (([5, 5, 5, 5],), "all-equal")]
def gen(rng):
    root = None
    for _ in range(rng.randint(0, 9)):
        new = TreeNode(rng.randint(-9, 9))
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
    return ([1] + [v for i in range(n) for v in (i % 1000, None)],)
sizes = [500, 2000, 8000]
```
