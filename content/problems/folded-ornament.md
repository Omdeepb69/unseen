---
id: folded-ornament
title: The folded ornament
level: 2
concepts: [trees, recursion]
lookalikes: [two-pointers, dp-strings, bst]
tier: interview
minutes: 20
signature: def is_symmetric(root: TreeNode | None) -> bool:
tell: The left half must be the mirror image of the right half, so two subtrees have to be compared in step.
transfer: false
related: [cave-depth, floor-by-floor]
brute_ok: true
---
# Statement
A paper ornament hangs from a single bead. Under every bead hang at most two others, one on the left and one on the right. Each bead has a colour number.

You fold the ornament along the vertical line through the top bead. Return `True` if the two halves match exactly: beads lie on beads of the same colour, and gaps lie on gaps.

An ornament without beads counts as matching. The examples list the tree level by level, with `None` for a gap.

# Constraints
- 0 ≤ number of beads ≤ 50,000
- The ornament is at most 500 beads tall
- −100 ≤ colour ≤ 100

# Hints
1. Can you decide it by looking at one bead at a time, or do you always need two?
2. When you fold, which bead lands on the *left* child of the left bead?
3. Write a helper that takes two subtrees and answers whether they are mirror images of each other.
4. Two subtrees are mirror images if their roots match, the outer children mirror each other, and the inner children mirror each other.

# Coach
## Is it enough that every bead's two children have equal colours?
- ( ) Yes, then each level looks the same from both sides :: In `[1, 2, 2, 3, 3, 4, 4]` every pair of children matches. After folding, 3 lies on 4.
- (x) No, matching partners often have different parents :: On level three, the far left bead must match the far right one. They are cousins, not siblings.
- ( ) Yes, if the ornament has the same number of beads on both sides :: Equal counts say nothing about places or colours.

## A helper compares subtrees `a` and `b`. Which pairs must it compare next?
- (x) a.left with b.right, and a.right with b.left :: Folding brings the outer beads together and the inner beads together.
- ( ) a.left with b.left, and a.right with b.right :: That tests whether the subtrees are *identical*, not mirrored.
- ( ) a.left with a.right, and b.left with b.right :: That asks whether each half is symmetric in itself, which is a different property.

## Both `a` and `b` are missing. What should the helper return?
- ( ) False, because there is nothing to compare :: Then no ornament would ever match, since every branch ends in gaps.
- ( ) It cannot happen if the tree is not empty :: It happens below every leaf.
- (x) True, a gap on a gap fits :: If only one of them is missing, the answer is False.

# Brute
time: O(n)
space: O(n)
Build a mirrored copy of the whole ornament, then test whether the copy is identical to the original. It has the right order of growth but needs a second tree and always walks everything, even if the top already differs.

```python
def is_symmetric(root):
    def mirrored(node):
        if node is None:
            return None
        return TreeNode(node.val, mirrored(node.right),
                        mirrored(node.left))

    def same(a, b):
        if a is None or b is None:
            return a is b
        return (a.val == b.val and same(a.left, b.left)
                and same(a.right, b.right))

    return same(root, mirrored(root))
```

# Optimal
time: O(n)
space: O(h)
Compare two subtrees at a time, one read from the left and one from the right. Outer children are compared with outer children, inner with inner. It stops at the first difference and builds nothing.

```python
def is_symmetric(root):
    def mirror(a, b):
        if a is None or b is None:
            return a is b
        return (a.val == b.val
                and mirror(a.left, b.right)
                and mirror(a.right, b.left))

    return root is None or mirror(root.left, root.right)
```

# Idiomatic
time: O(n)
space: O(n)
The same comparison without recursion. A stack holds pairs that must still match, so the height no longer matters.

```python
def is_symmetric(root):
    pairs = [(root.left, root.right)] if root else []
    while pairs:
        a, b = pairs.pop()
        if a is None and b is None:
            continue
        if a is None or b is None or a.val != b.val:
            return False
        pairs.append((a.left, b.right))
        pairs.append((a.right, b.left))
    return True
```

# Correctness
Claim: `mirror(a, b)` is true exactly when folding places subtree `a` on subtree `b` without a mismatch. By induction on the height.

If one is missing, they fit only if both are. Otherwise the roots land on each other and must have equal colours. Folding swaps left and right, so the left subtree of `a` lands on the right subtree of `b`, and the other way round. By assumption the two recursive calls decide those pairs. The whole ornament fits exactly when the two subtrees of the top bead do.

# Wrong turns
- Comparing `a.left` with `b.left`. That accepts identical halves such as `[1, 2, 2, None, 3, None, 3]`, which do not fold onto each other.
- Reading each level and testing whether the colours form a palindrome, but leaving out the gaps. In `[1, 2, 2, None, 3, None, 3]` the last level reads 3, 3, and that looks fine.
- Testing whether the inorder sequence is a palindrome. `[1, 2, 2, 2, None, 2]` gives 2, 2, 1, 2, 2, but a bead lies on a gap.

# Interview
- Can you do it level by level? => Yes, if gaps are kept as entries. Each level, gaps included, must read the same in both directions.
- What if a bead can have any number of children? => Compare the child lists of a and b in opposite order, and require equal lengths.
- How would you turn any ornament into its mirror image? => Swap the two children at every node. The order in which nodes are visited does not matter.

# Edge cases
- No beads, or a single bead: `True`.
- The halves have equal shape but different colours.
- The halves have equal colours but different shape.
- The mismatch is on the deepest level only.

# Bug
tag: wrong-order
Both recursive calls go straight down on the same side. The function tests whether the halves are equal, not whether they mirror each other. A symmetric ornament with different outer and inner beads fails.

```python
def is_symmetric(root):
    def mirror(a, b):
        if a is None or b is None:
            return a is b
        return (a.val == b.val
                and mirror(a.left, b.left)
                and mirror(a.right, b.right))

    return root is None or mirror(root.left, root.right)
```

# Tests
```tests
entry = "is_symmetric"
takes = ["tree"]
examples = [
    (([1, 2, 2, 3, 4, 4, 3],), True, "3 lies on 3, 4 lies on 4"),
    (([1, 2, 2, None, 3, None, 3],), False, "each 3 lies on a gap"),
    (([1, 2, 3],), False, "the colours 2 and 3 meet"),
]
edges = [(([],), "empty"), (([5],), "single"), (([1, 2],), "one-sided"), (([1, 2, 2, 2, None, 2],), "all-equal"), (([1, 2, 2, 3, None, None, 3, 4, None, None, 5],), "deepest-differs"), (([0, -1, -1, None, 0, 0],), "negatives")]
def gen(rng):
    def grow(depth):
        if depth == 0 or rng.random() < 0.3:
            return None
        return TreeNode(rng.randint(1, 2), grow(depth - 1), grow(depth - 1))
    def flip(n):
        return None if n is None else TreeNode(n.val, flip(n.right), flip(n.left))
    half = grow(3)
    other = flip(half) if rng.random() < 0.6 else grow(3)
    return (from_tree(TreeNode(1, half, other)),)
```
