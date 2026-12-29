---
id: kth-ticket
title: The k-th cheapest ticket
level: 3
concepts: [bst, tree-traversals]
lookalikes: [heap-patterns, search-answer, balanced-trees]
tier: interview
minutes: 25
signature: def kth_cheapest(root: TreeNode | None, k: int) -> int:
tell: The k-th smallest value is wanted, and the data already sits in a search tree that knows its order.
transfer: false
related: [honest-index, bar-to-clear]
brute_ok: true
---
# Statement
A box office keeps the prices of its remaining tickets in a binary search tree. At every node, all prices in the left subtree are lower and all prices in the right subtree are higher. No two prices are equal.

Return the k-th cheapest price, where `k = 1` means the cheapest ticket.

The examples list the tree level by level, with `None` for a missing node.

# Constraints
- 1 ≤ k ≤ number of tickets ≤ 100,000
- The tree may be a single chain
- 1 ≤ price ≤ 1,000,000,000

# Hints
1. If the prices were in a sorted list, the answer would be one lookup. In which order must you visit the tree to see the prices sorted?
2. If k is 3, do you need to visit the whole tree?
3. Count while you walk inorder, and stop at the k-th price.
4. Recursion is awkward to stop from deep inside. With your own stack, you return from the loop.

# Coach
## What does the search tree give you that an ordinary tree would not?
- ( ) The cheapest price is at the top :: That is a heap. In a search tree, the cheapest is as far left as possible.
- (x) Sorted order through an inorder walk :: Left part, node, right part: each piece is sorted and they join in order.
- ( ) The k-th price can be found by position in O(1) :: Nodes do not know how many others lie to their left, unless you store that in addition.

## Copying all prices into a list and taking position k − 1 gives the right answer. What is wasted?
- ( ) Nothing, every price must be compared with the answer :: The structure has already compared them. Prices to the right of the k-th need no visit.
- ( ) Sorting the list after copying :: Inorder already delivers the list sorted, so nobody has to sort. Something else is wasted.
- (x) All prices after the k-th are read for nothing :: For k = 3 among 100,000 tickets, about 100,000 visits are superfluous.

## What is on the stack while you walk inorder?
- (x) Nodes still to be counted :: Their left parts are being visited or are finished. The top one is always the next cheapest price. That is why popping k times gives the answer.
- ( ) All prices seen so far :: Those have been popped and are forgotten.
- ( ) The k cheapest prices :: The stack is limited by the height, not by k. It holds nodes that come *later* in the order.

# Brute
time: O(n log n)
space: O(n)
Ignore the structure: collect all prices in any order, sort them, pick the k-th. This is right for every tree and repeats the ordering work that the tree has already done.

```python
def kth_cheapest(root, k):
    prices, stack = [], [root]
    while stack:
        node = stack.pop()
        if node:
            prices.append(node.val)
            stack.append(node.left)
            stack.append(node.right)
    prices.sort()
    return prices[k - 1]
```

# Optimal
time: O(h + k)
space: O(h)
Go left as far as possible, pushing every node. The top of the stack is the cheapest one not yet counted. Pop it, count it, continue in its right subtree. After k pops you are done.

```python
def kth_cheapest(root, k):
    stack, node = [], root
    while True:
        while node:
            stack.append(node)
            node = node.left
        node = stack.pop()       # next cheapest
        k -= 1
        if k == 0:
            return node.val
        node = node.right
```

# Idiomatic
time: O(h + k)
space: O(h)
Put the walk into a generator that yields prices in order, and let `islice` take the k-th. The generator stops where it is, so nothing beyond the k-th is visited. The walk can be reused for other questions.

```python
from itertools import islice

def kth_cheapest(root, k):
    def prices(node):
        stack = []
        while stack or node:
            while node:
                stack.append(node)
                node = node.left
            node = stack.pop()
            yield node.val
            node = node.right

    return next(islice(prices(root), k - 1, None))
```

# Correctness
**Invariant.** When the inner loop ends, the top of the stack is the node with the lowest price among all nodes not yet popped.

A node is pushed before its left subtree is entered, and it is popped only when that subtree is finished. So everything cheaper in its subtree is already popped. The nodes below it on the stack are ancestors reached by going left, so they are more expensive. After popping, the next cheaper prices are in the right subtree, and that is where the walk continues.

So the prices are popped in rising order, and the k-th pop is the answer.

# Wrong turns
- Walking level by level and taking the k-th value. In `[5, 2, 8]` that returns 5 for k = 1, but the cheapest is 2.
- Treating k as counted from 0. For k = 1 the answer is the leftmost node.
- Counting in a recursive function with an ordinary integer parameter. The callee's change does not reach the caller, so the count is wrong after the first left subtree.

# Interview
- The question is asked thousands of times while prices are added and removed. What do you change? => Store in each node the size of its left subtree. Then compare k with that size and go one way: O(h) per question. The tree must also stay balanced.
- And for the k-th most expensive? => The same walk with left and right exchanged.
- What would you use if the prices were in an unsorted list? => A heap of size k, O(n log k), or a full sort.

# Edge cases
- k = 1 and k = number of tickets.
- One ticket.
- A chain to the left: h is n, so even k = 1 needs the full way down.
- The answer is the root, or lies in the right subtree.

# Bug
tag: off-by-one
The counter is compared before it is reduced. The function returns the price after the wanted one, and for the most expensive ticket it runs out of nodes.

```python
def kth_cheapest(root, k):
    stack, node = [], root
    while True:
        while node:
            stack.append(node)
            node = node.left
        node = stack.pop()
        if k == 0:
            return node.val
        k -= 1
        node = node.right
```

# Tests
```tests
entry = "kth_cheapest"
takes = ["tree", None]
examples = [
    (([50, 30, 70, 20, 40], 3), 40, "sorted: 20, 30, 40, 50, 70"),
    (([50, 30, 70, 20, 40], 1), 20, "the cheapest"),
    (([10, None, 15, 12], 2), 12, "sorted: 10, 12, 15"),
]
edges = [(([7], 1), "single"), (([5, 4, None, 3, None, 2], 4), "last"), (([1, None, 2, None, 3], 3), "chain"), (([5, 2, 8], 2), "root"), (([5, 2, 8, None, None, 6], 3), "right-subtree")]
def gen(rng):
    values = rng.sample(range(1, 40), rng.randint(1, 9))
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
    return (from_tree(root), rng.randint(1, len(values)))
```
