---
id: lantern-tree
title: The lantern tree
level: 3
concepts: [dp-tree, dp-state]
lookalikes: [bfs, greedy, heaps]
tier: interview
minutes: 30
signature: def lantern_tree(root: TreeNode | None) -> int:
tell: Take or leave every node of a tree, where a choice restricts only the direct neighbours.
transfer: false
related: [night-market]
---
# Statement
Lanterns hang in an old tree. Every fork is a node of a binary tree and has a lantern that gives `node.val` units of light.

The wiring is weak. If a lantern is on, the lanterns **directly above and directly below** it must stay off. Return the greatest total amount of light.

# Constraints
- 0 ≤ number of nodes ≤ 50,000
- 0 ≤ node.val ≤ 10,000
- The depth of the tree is at most 300

# Hints
1. Decide about the root. On: what does that mean for its children? Off: are the children then forced to be on?
2. A parent has to know two things about each child's subtree. Which two?
3. Let each node report a pair: most light below if it is on, and most light below if it is off.
4. On: own value plus the "off" values of the children. Off: for each child, the larger of its two values.

# Coach
## What must a subtree report to its parent?
- ( ) The most light it can give in total, one number :: That is not enough. The parent wants to be on and must know what the subtree gives if its top lantern is off.
- (x) Its best total with the top lantern on, and with it off :: Only the top lantern touches the parent. Everything deeper has no direct influence.
- ( ) The list of lanterns that are on :: Too much. Only the top one matters to the parent, and only the best totals are needed.

## The lantern of a node is off. What about its children?
- ( ) They must be on :: Nothing requires that. Two unlit lanterns in a row are allowed and sometimes best.
- (x) Each child may be on or off, whichever is better :: And the children decide independently of each other, since they are not neighbours.
- ( ) Exactly one of the two children may be on :: Siblings are not connected directly.

## Is it enough to compare the even levels with the odd levels?
- (x) No, different branches can choose different levels :: In a chain with the values 4, 1, 2, 5 the levels give 6 each, but 4 + 5 = 9 is possible.
- ( ) Yes, because neighbours always lie on different levels :: That makes both patterns allowed. It does not make one of them the best.
- ( ) Yes, if all values are positive :: The chain in the first option is all positive.

# Brute
time: exponential in the depth
space: O(depth)
For each node: either take it and continue with the four grandchildren, or leave it and continue with the two children. Every grandchild is solved for its parent and again for its grandparent, and this multiplies on every level.

```python
def lantern_tree(root):
    if root is None:
        return 0
    taken = root.val
    for child in (root.left, root.right):
        if child:
            taken += lantern_tree(child.left)
            taken += lantern_tree(child.right)
    left_out = lantern_tree(root.left) + lantern_tree(root.right)
    return max(taken, left_out)
```

# Optimal
time: O(n)
space: O(depth)
Each node returns the pair (on, off). The parent combines the pairs of its children and never looks deeper. Each node is visited once.

```python
def lantern_tree(root):
    def report(node):
        if node is None:
            return 0, 0
        left_on, left_off = report(node.left)
        right_on, right_off = report(node.right)
        on = node.val + left_off + right_off
        off = max(left_on, left_off) + max(right_on, right_off)
        return on, off
    return max(report(root))
```

# Idiomatic
time: O(n)
space: O(n)
Without recursion, for trees of any depth: write the nodes down so that parents come first, then go through the list backwards. The pairs are stored in a dictionary.

```python
def lantern_tree(root):
    order = [root] if root else []
    for node in order:                 # grows while we read it
        order += [c for c in (node.left, node.right) if c]
    pair = {None: (0, 0)}
    for node in reversed(order):
        l, r = pair[node.left], pair[node.right]
        pair[node] = (node.val + l[1] + r[1], max(l) + max(r))
    return max(pair[root])
```

# Correctness
Induction from the leaves upwards. An empty tree gives (0, 0). For a node, any allowed choice either has its lantern on, and then both children are off, or off, and then the children are free.

The choices in the left and the right subtree do not restrict each other, because no edge connects them. So the total for each case is the sum of the best values of the two sides, and by induction these are reported correctly. The best choice for the whole tree has the root either on or off, so it is the larger of the two values.

# Wrong turns
- Returning only the best total of each subtree. The parent cannot see whether it may be on.
- Forcing the children on when the node is off.
- Comparing the sums of even and odd levels.

# Interview
- Which lanterns are on? => Store the pairs, then walk down from the root: choose the larger value at a node that is free, and "off" below a node that is on.
- What if nodes may have any number of children? => Add up over all children. The two formulas stay the same.
- What if the tree has 50,000 levels? => Recursion would hit Python's limit. Use the version with the list in reverse order.

# Edge cases
- An empty tree gives 0.
- A single lantern is on.
- A chain behaves like a row.
- One very bright node between dark ones.

# Bug
tag: greedy
The light of the even levels is compared with that of the odd levels. As soon as it is worth leaving out two levels in a row in some branch, neither of the two sums reaches the best result.

```python
def lantern_tree(root):
    sums, level, k = [0, 0], [root] if root else [], 0
    while level:
        sums[k % 2] += sum(node.val for node in level)
        level = [c for node in level
                 for c in (node.left, node.right) if c]
        k += 1
    return max(sums)
```

# Tests
```tests
entry = "lantern_tree"
takes = ["tree"]
examples = [
    (([3, 2, 3, None, 3, None, 1],), 7, "The root and the two lowest lanterns: 3 + 3 + 1"),
    (([4, 1, None, 2, None, 5],), 9, "A chain 4, 1, 2, 5. Two unlit lanterns in a row are fine."),
    (([1, 5, 6],), 11, "Both children"),
]
edges = [(([],), "empty"), (([8],), "single"), (([2, 2, 2, 2, 2],), "all-equal"), (([0, 0, 0],), "zeros"), (([9, 1, 1, 1, 1],), "bright-root")]
def gen(rng):
    n = rng.randint(1, 9)
    level = [rng.randint(0, 9)]
    for _ in range(n - 1):
        level.append(rng.randint(0, 9) if rng.random() < 0.75 else None)
    return (level,)
def big(rng, n):
    return ([rng.randint(0, 10000) for _ in range(n)],)
sizes = [500, 5000, 50000]
```
