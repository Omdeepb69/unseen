---
id: cave-depth
title: How deep is the cave?
level: 2
concepts: [trees, recursion]
lookalikes: [heaps, binary-search, dp-1d]
tier: core
minutes: 15
signature: def cave_depth(root: TreeNode | None) -> int:
tell: A question about a whole tree whose answer follows from the same question on its two subtrees.
transfer: false
related: [longest-cable-run, floor-by-floor]
brute_ok: true
---
# Statement
A cave is explored from its entrance chamber. From every chamber, at most two passages lead further down, one to the left and one to the right. No two passages meet again, so the chambers form a binary tree. Each node stores the chamber's number.

Return the number of chambers on the longest way down from the entrance, counting both the entrance and the last chamber. An unexplored cave has no chambers and depth 0.

The examples list the tree level by level, with `None` for a missing chamber.

# Constraints
- 0 ≤ number of chambers ≤ 100,000
- No way down passes more than 500 chambers
- 0 ≤ chamber number ≤ 1,000,000,000

# Hints
1. Stand in the entrance. Suppose somebody tells you how deep the left part is and how deep the right part is. What is your answer?
2. The left part and the right part are caves themselves. Who can measure them?
3. Every question that repeats needs a place where it stops. Which cave has an obvious depth?
4. An empty cave has depth 0. Any other has 1 plus the larger of its two parts.

# Coach
## What does a node need to know to compute its own depth value?
- ( ) How far it is from the entrance :: You can also solve it that way, carrying a counter down. But the answer for the part *below* a chamber does not depend on what lies above it.
- (x) Only the depths of its two subtrees :: They summarise everything below. That is why one short function is enough.
- ( ) The list of all chambers below it :: That is far more than needed, and copying such lists costs O(n) per chamber.

## Which value should an empty tree return?
- ( ) 1, because the call itself counts :: Then a single chamber would have depth 2: itself plus an empty child that counts as 1.
- ( ) −1, because there is nothing to measure :: That is right if you count passages instead of chambers. This statement counts chambers.
- (x) 0, no chambers at all :: A single chamber then gives 1 + max(0, 0) = 1, as it should.

## The cave has 100,000 chambers. Is recursion safe in Python?
- (x) Yes, as no way down exceeds 500 chambers :: Open calls equal the current depth. Python's default limit is about 1,000.
- ( ) No, since 100,000 calls exceed the recursion limit :: The limit counts calls that are open *at the same time*, not all calls made.
- ( ) Yes, Python removes finished tail calls :: Python does no tail call optimisation, and these calls are not tail calls anyway.

# Brute
time: O(n · h)
space: O(n · h)
Write down every way from the entrance to a dead end, then take the longest. This is correct, but it copies the whole way at each step, although only its length matters.

```python
def cave_depth(root):
    ways = []

    def walk(node, way):
        if node is None:
            ways.append(way)
            return
        walk(node.left, way + [node.val])
        walk(node.right, way + [node.val])

    walk(root, [])
    return max(len(w) for w in ways)
```

# Optimal
time: O(n)
space: O(h)
Ask both subtrees for their depth, keep the larger one, and add the current chamber. Every node is visited once. The memory is the call stack, one entry per chamber on the current way down.

```python
def cave_depth(root):
    if root is None:
        return 0
    return 1 + max(cave_depth(root.left), cave_depth(root.right))
```

# Idiomatic
time: O(n)
space: O(width)
Level by level, without recursion. Replace the current level by all children until nothing is left, and count the rounds. This also works for a cave that is one passage of 100,000 chambers.

```python
def cave_depth(root):
    level, depth = [root] if root else [], 0
    while level:
        depth += 1
        level = [c for n in level for c in (n.left, n.right) if c]
    return depth
```

# Correctness
By induction on the number of chambers. An empty tree has no chambers, and the function returns 0.

Otherwise the longest way down starts at the root and continues entirely in the left or entirely in the right subtree, because there is no passage between them. By assumption the recursive calls return the longest way in each. The longest way overall is the better of the two, extended by the root.

# Wrong turns
- Returning `1 + left + right`. That counts chambers, not a way. For root 1 with children 2 and 3 it gives 3 instead of 2.
- Stopping at the first dead end. In `[1, 2, 3, None, None, 4]` the left side ends at depth 2, but the right side reaches 3.
- Assuming the height is log₂ n. That holds only if every level is full.

# Interview
- What if the cave can be a chain of 100,000 chambers? => Recursion would exceed Python's limit. Use the level-by-level version, or a stack of (node, depth) pairs.
- How would you find the nearest dead end instead? => Go level by level and stop at the first leaf. With recursion, a missing child must not count as a dead end if the other child exists.
- Can this run in O(1) extra space? => Morris traversal does it by temporarily reusing empty right links. It changes the tree while running, so ask first.

# Edge cases
- An empty tree: 0.
- One chamber: 1.
- Every chamber has one child: the depth equals the number of chambers.
- The deepest chamber is not on the leftmost or rightmost way.

# Bug
tag: wrong-init
The author stops at leaves and forgets that an inner chamber may have one missing child. The call for the missing child then reads `.left` of `None`. Let the base case be the empty tree, not the leaf, and both situations are covered.

```python
def cave_depth(root):
    if root.left is None and root.right is None:
        return 1
    return 1 + max(cave_depth(root.left), cave_depth(root.right))
```

# Tests
```tests
entry = "cave_depth"
takes = ["tree"]
examples = [
    (([7, 3, 9, None, 4],), 3, "7, 3, 4 is the longest way down"),
    (([1, 2],), 2, "one passage"),
    (([],), 0, "nothing explored yet"),
]
edges = [(([5],), "single"), (([1, 2, None, 3, None, 4],), "chain"), (([1, 2, 3, None, None, 4],), "deepest-right"), (([1, 2, 3, 4, 5, 6, 7],), "full"), (([0, 0, 0, None, 0],), "all-equal")]
def gen(rng):
    root = None
    for _ in range(rng.randint(0, 9)):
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
```
