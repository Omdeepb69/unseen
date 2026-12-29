---
id: honest-index
title: The honest index
level: 3
concepts: [bst, tree-traversals]
lookalikes: [heaps, balanced-trees, two-pointers]
tier: interview
minutes: 25
signature: def is_honest(root: TreeNode | None) -> bool:
tell: The rule compares a node with everything below it, not only with its children.
transfer: false
related: [kth-ticket, nearest-common-boss]
---
# Statement
An archive keeps its files in a tree of numbered cabinets. A searcher standing at cabinet `v` goes left for every number smaller than `v`, and right for every number larger than `v`.

The index is **honest** if a searcher starting at the top cabinet finds every number that is stored. Someone has moved cabinets around, and you must check.

Return `True` if the index is honest. A number that appears twice makes the index dishonest, because one of the two cabinets can never be reached. An empty index is honest.

The examples list the tree level by level, with `None` for a missing cabinet.

# Constraints
- 0 ≤ number of cabinets ≤ 100,000
- The tree may be a single chain
- −1,000,000,000 ≤ number ≤ 1,000,000,000

# Hints
1. Draw 5 on top, 3 to its left, and 8 to the right of 3. Where does a searcher look for the 8?
2. Comparing neighbours is not enough. What do all numbers in the left part have in common?
3. In an honest index, what do you get when you write down the left part, then the cabinet, then the right part?
4. Walk inorder and remember one number, the previous one. Each number must be larger than it. With up to 100,000 levels, keep your own stack.

# Coach
## Every cabinet is larger than its left child and smaller than its right child. Is the index honest?
- (x) Not always, a deeper cabinet may lie on the wrong side :: In `[5, 3, 9, 1, 8]` each link is fine, but 8 is in the left part of 5.
- ( ) Yes, the condition passes from level to level by itself :: It does not. 8 > 3 says nothing about 8 and 5.
- ( ) Yes, provided that no number appears twice :: All numbers in `[5, 3, 9, 1, 8]` are different, and still the 8 cannot be found.

## You check each cabinet by scanning its whole left and right part. What does that cost in a chain?
- ( ) O(n), each cabinet has only one child :: The scan does not stop at the child. It runs to the bottom of the chain.
- ( ) O(n log n), as a tree has log n levels :: Only a bushy tree has. A chain has n levels.
- (x) O(n²), about n² / 2 cabinets are read :: The top cabinet scans n − 1 others, the next one n − 2, and so on.

## During an inorder walk, how much do you have to remember to test the order?
- ( ) All numbers seen so far :: That works, and costs a list of n numbers that nobody needs.
- (x) Only the previous number :: If each number exceeds the one before it, the whole sequence rises.
- ( ) The smallest and the largest number so far :: In a rising sequence the largest is the previous one anyway. The smallest never matters.

# Brute
time: O(n · h)
space: O(h)
Apply the definition directly. For every cabinet, walk through its complete left part and require smaller numbers, then through its right part and require larger ones. A cabinet at depth 50 is read again for each of its 50 ancestors.

```python
def is_honest(root):
    def nodes(top):
        stack = [top] if top else []
        while stack:
            node = stack.pop()
            yield node
            if node.left:
                stack.append(node.left)
            if node.right:
                stack.append(node.right)

    for node in nodes(root):
        for below in nodes(node.left):
            if below.val >= node.val:
                return False
        for below in nodes(node.right):
            if below.val <= node.val:
                return False
    return True
```

# Optimal
time: O(n)
space: O(h)
Walk inorder with your own stack. In an honest index the numbers come out strictly rising, so one comparison with the previous number is enough. The first violation ends the walk.

```python
def is_honest(root):
    stack, node = [], root
    previous = None
    while stack or node:
        while node:                  # as far left as possible
            stack.append(node)
            node = node.left
        node = stack.pop()
        if previous is not None and node.val <= previous:
            return False
        previous = node.val
        node = node.right
    return True
```

# Idiomatic
time: O(n)
space: O(h)
Send limits down instead of comparing neighbours in the sorted order. Every cabinet carries the open interval in which its number must lie. Going left lowers the upper limit, going right raises the lower one. Many people find this version easier to explain.

```python
def is_honest(root):
    stack = [(root, float("-inf"), float("inf"))]
    while stack:
        node, low, high = stack.pop()
        if node is None:
            continue
        if not low < node.val < high:
            return False
        stack.append((node.left, low, node.val))
        stack.append((node.right, node.val, high))
    return True
```

# Correctness
Claim: a tree is honest exactly when its inorder sequence is strictly rising.

If it is honest, then at every node all numbers on the left are smaller and all on the right are larger. Inorder writes left, node, right, so by induction the sequence rises.

If the sequence rises, take any node. Everything in its left part is written before it and is therefore smaller. Everything in its right part is written after it and is larger. A searcher is then sent the right way at every node.

A sequence rises strictly exactly when each number exceeds its predecessor, and that is what the loop tests.

# Wrong turns
- Checking only parent and child. `[5, 3, 9, 1, 8]` passes that test and is dishonest.
- Using `<` where `<=` is needed. `[2, 2]` has a number twice and must be rejected.
- Starting with `previous = 0` or `-1`. Numbers can be negative, so `[-5]` would fail.

# Interview
- How would you handle duplicates if they were allowed on the right? => Allowing `node.val == previous` in the inorder walk is not enough, since it also accepts duplicates on the left. Use the limits version with `low <= val < high`.
- Two cabinets were swapped by mistake. How do you find them? => Walk inorder and look for drops. The first number of the first drop and the second number of the last drop are the swapped pair.
- Can you check while the tree is still being read? => If it arrives in inorder, yes, with one variable. In preorder it works with a stack of open upper limits.

# Edge cases
- Empty index and single cabinet: `True`.
- A chain in either direction.
- Equal numbers.
- The only mistake sits far below the node it violates.

# Bug
tag: stale-state
The limits are updated for one side only. When the search goes left, the lower limit collected from the ancestors is thrown away. A number that is too small then passes, hidden to the left of a right child.

```python
def is_honest(root):
    stack = [(root, float("-inf"), float("inf"))]
    while stack:
        node, low, high = stack.pop()
        if node is None:
            continue
        if not low < node.val < high:
            return False
        stack.append((node.left, float("-inf"), node.val))
        stack.append((node.right, node.val, high))
    return True
```

# Tests
```tests
entry = "is_honest"
takes = ["tree"]
examples = [
    (([5, 3, 9, 1, 4],), True, "inorder reads 1, 3, 4, 5, 9"),
    (([5, 3, 9, 1, 8],), False, "8 lies left of 5, so a searcher for 8 goes right and misses it"),
    (([2, 2],), False, "the second 2 can never be reached"),
]
edges = [(([],), "empty"), (([-5],), "single"), (([5, 3, 9, None, None, 4],), "too-small-on-right"), (([3, 2, None, 1],), "chain"), (([1, None, 1],), "duplicates"), (([-1, -3, 0],), "negatives")]
def gen(rng):
    values = rng.sample(range(-9, 10), rng.randint(0, 8))
    root = None
    for v in values:
        new = TreeNode(v)
        if root is None:
            root = new
            continue
        node = root
        while True:
            side = "left" if v < node.val else "right"
            if getattr(node, side) is None:
                setattr(node, side, new)
                break
            node = getattr(node, side)
    out = from_tree(root)
    if out and rng.random() < 0.5:
        i = rng.randrange(len(out))
        if out[i] is not None:
            out[i] = rng.randint(-9, 9)
    return (out,)
def big(rng, n):
    return ([0] + [v for i in range(1, n) for v in (None, i)],)
sizes = [500, 2000, 8000]
```
